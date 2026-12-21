package frc.robot.subsystems.vision;

import static frc.robot.subsystems.vision.VisionConstants.*;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Transform2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.wpilibj.RobotController;
import frc.robot.subsystems.vision.TrackedFuel.Fuel;
import frc.robot.subsystems.vision.VisionIO.TFLiteResult;
import java.util.ArrayList;

public class TargetManager {

  private static Pose2d curRobotPose = new Pose2d();
  // public List<Pose2d> nonAmbiguousFuelPoses = new ArrayList<>();
  // public List<Pose2d> lastNonAmbiguousFuelPoses = new ArrayList<>();
  public TrackedFuel trackedFuel;

  // public static Pose2d exampleNAPose = null;

  public TargetManager() {
    trackedFuel = new TrackedFuel(new ArrayList<>());
  }

  public void updateWithResults(
      // TFLiteResult[] results0,
      TFLiteResult[] results1
      // TFLiteResult[] results2
      ) {
    // Rotation2d robotRot = curRobotPose.getRotation();

    // update tracked poses with each camera's results
    trackedFuel.clearOutdatedFuel();
    updateTrackedPosesWithCameraResults(results1, 1);

    // if (!nonAmbiguousFuelPoses.isEmpty()) {
    //   lastNonAmbiguousFuelPoses = new ArrayList<>(nonAmbiguousFuelPoses);
    // }
  }

  public void updateTrackedPosesWithCameraResults(TFLiteResult[] results, int cameraIndex) {
    for (TFLiteResult result : results) {
      if (result.ambiguity() < maxAmbiguity) {
        Translation2d cameraToFuel =
            new Translation2d(result.cameraToFuelX(), result.cameraToFuelY());
        // .rotateBy(robotRot);

        Translation2d robotToFuel =
            cameraToFuel.minus(
                VisionConstants.robotToCameras[cameraIndex].getTranslation().toTranslation2d());

        // empty rotation 2d for now bc fuel orientation doesn't matter bc they're spheres
        Pose2d fuelPose2d =
            curRobotPose.plus((new Transform2d(robotToFuel, new Rotation2d())).inverse());

        // ensuring list is always 15 objects long--if it's at max capacity, it just overwrites
        // index 14 (#15)
        // is this a good way to do it?
        // checks if the fuel pose is outside the field perimeters
        // and makes sure no part of pose is NaN
        // add checking if its a negative too?
        boolean isValid =
            !Double.isNaN(fuelPose2d.getX())
                && !Double.isNaN(fuelPose2d.getY())
                && !Double.isNaN(fuelPose2d.getRotation().getRadians());
        // && fuelPose2d.getX() >= 0
        // && fuelPose2d.getY() >= 0
        // && fuelPose2d.getX() <= VisionConstants.aprilTagLayout.getFieldLength()
        // && fuelPose2d.getY() <= VisionConstants.aprilTagLayout.getFieldWidth();

        if (isValid) {
          trackedFuel.updateOneFuelPositionWithTime(fuelPose2d, RobotController.getFPGATime());
          // if (nonAmbiguousFuelPoses.size() < 15) {
          //   nonAmbiguousFuelPoses.add(fuelPose2d);
          // } else {
          //   nonAmbiguousFuelPoses.set(14, fuelPose2d);
          // }
        }
      }
    }
  }

  // public void clearPoseList() {
  //   nonAmbiguousFuelPoses.clear();
  // }

  // public List<Pose2d> getNonAmbiguousFuelPoses() {
  //   return nonAmbiguousFuelPoses;
  // }
  // use for scenarios where you can't have an empty list
  public TrackedFuel getTrackedFuel() {
    return trackedFuel;
  }

  // also may want to add one that returns the closest accounting for rotation time?
  // because that will be important for autoalign
  public Pose2d getClosestNonAmbiguousFuelPose() {
    // Logger.recordOutput("TargetManager/getClosestNonAmbiguousFuelPoseCounter", Math.random());
    var allFuel = trackedFuel.getFuel();
    if (allFuel.size() > 0) {
      Pose2d closest = allFuel.get(0).lastSeenPose;
      for (Fuel fuel : trackedFuel.getFuel()) {
        // if pose is closer to robot than current closest, set closest to that pose
        Pose2d pose = fuel.lastSeenPose;
        if (closest == null
            || (closest.getTranslation().getDistance(curRobotPose.getTranslation())
                > pose.getTranslation().getDistance(curRobotPose.getTranslation()))) {
          if (pose != null) {
            closest = pose;
          }
        }
      }
      // Logger.recordOutput("TargetManager/getClosestNonAmbiguousFuelPose", closest);
      return closest;
    } else {
      // Logger.recordOutput("TargetManager/getClosestNonAmbiguousFuelPose", new Pose2d());
      return null;
    }
  }

  // public static Pose2d getExampleNAPose() {
  //   return exampleNAPose;
  // }
  public static Pose2d getStoredRobotPose() {
    return curRobotPose;
  }

  public void updateTargetManagerRobotPose(Pose2d robotPose) {
    curRobotPose = robotPose;
  }
}

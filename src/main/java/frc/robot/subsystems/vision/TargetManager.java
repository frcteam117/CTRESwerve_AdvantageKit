package frc.robot.subsystems.vision;

import static frc.robot.subsystems.vision.VisionConstants.*;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Transform2d;
import edu.wpi.first.math.geometry.Translation2d;
import frc.robot.subsystems.vision.VisionIO.TFLiteResult;
import java.util.ArrayList;
import java.util.List;

public class TargetManager {

  private Pose2d curRobotPose = new Pose2d();
  public static List<Pose2d> nonAmbiguousFuelPoses = new ArrayList<>();

  public TargetManager() {}

  public void updateWithResults(TFLiteResult[] results, int cameraIndex) {
    Rotation2d robotRot = curRobotPose.getRotation();
    for (TFLiteResult result : results) {
      if (result.ambiguity() < maxAmbiguity) {
        Translation2d cameraToFuelRotated =
            new Translation2d(result.cameraToFuelXUnrotated(), result.cameraToFuelYUnrotated())
                .rotateBy(robotRot);

        Translation2d robotToFuelRotated =
            cameraToFuelRotated.plus(
                VisionConstants.robotToCameras[cameraIndex].getTranslation().toTranslation2d());

        // empty rotation 2d for now bc fuel orientation doesn't matter bc they're spheres
        Pose2d fuelPose2d =
            curRobotPose.plus(new Transform2d(robotToFuelRotated, new Rotation2d()));

        // ensuring list is always 15 objects long--if it's at max capacity, it just overwrites
        // index 14 (#15)
        // is this a good way to do it?
        if (nonAmbiguousFuelPoses.size() < 15) {
          nonAmbiguousFuelPoses.add(fuelPose2d);
        } else {
          nonAmbiguousFuelPoses.set(14, fuelPose2d);
        }
      }
    }
  }

  public void clearPoseList() {
    nonAmbiguousFuelPoses.clear();
  }

  public static List<Pose2d> getNonAmbiguousFuelPoses() {
    return nonAmbiguousFuelPoses;
  }

  public void updateTargetManagerRobotPose(Pose2d robotPose) {
    curRobotPose = robotPose;
  }
}

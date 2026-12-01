package frc.robot.subsystems.vision;

import static frc.robot.subsystems.vision.VisionConstants.robotToCamera0;
import static frc.robot.subsystems.vision.VisionConstants.robotToCamera1;
import static frc.robot.subsystems.vision.VisionConstants.robotToCamera2;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Transform2d;
import edu.wpi.first.math.geometry.Translation2d;
import frc.robot.subsystems.vision.VisionIO.TFLiteResult;
import java.util.ArrayList;
import java.util.List;
import org.littletonrobotics.junction.Logger;

public class TargetManager {

  private Pose2d curRobotPose = new Pose2d();
  private List<TFLiteResult> jessie0curResults = new ArrayList<>();
  private List<TFLiteResult> jessie1curResults = new ArrayList<>();
  private List<TFLiteResult> jessie2curResults = new ArrayList<>();

  private List<List<Double>> fieldFuelPoses = new ArrayList<>();

  public TargetManager() {}

  public void periodic() {
    // !!!bc of sheer volume, we may wanna limit the lists to just the least ambiguous results!!!
    fieldFuelPoses = new ArrayList<>();

    Rotation2d robotRot = curRobotPose.getRotation();
    for (TFLiteResult result : jessie0curResults) {
      Translation2d cameraToFuelRotated =
          new Translation2d(result.cameraToFuelXUnrotated(), result.cameraToFuelYUnrotated())
              .rotateBy(robotRot);

      Translation2d robotToFuelRotated =
          cameraToFuelRotated.plus(robotToCamera0.getTranslation().toTranslation2d());

      Pose2d fuelPose2d = curRobotPose.plus(new Transform2d(robotToFuelRotated, new Rotation2d()));
      // empty rotation 2d for now bc fuel orientation doesn't matter bc they're spheres
      List<Double> xylist = new ArrayList<>();
      xylist.add(fuelPose2d.getX());
      xylist.add(fuelPose2d.getY());
      fieldFuelPoses.add(xylist);
    }
    for (TFLiteResult result : jessie1curResults) {
      Translation2d cameraToFuelRotated =
          new Translation2d(result.cameraToFuelXUnrotated(), result.cameraToFuelYUnrotated())
              .rotateBy(robotRot);

      Translation2d robotToFuelRotated =
          cameraToFuelRotated.plus(robotToCamera1.getTranslation().toTranslation2d());

      Pose2d fuelPose2d = curRobotPose.plus(new Transform2d(robotToFuelRotated, new Rotation2d()));
      // empty rotation 2d for now bc fuel orientation doesn't matter bc they're spheres
      List<Double> xylist = new ArrayList<>();
      xylist.add(fuelPose2d.getX());
      xylist.add(fuelPose2d.getY());
      fieldFuelPoses.add(xylist);
    }
    for (TFLiteResult result : jessie2curResults) {
      Translation2d cameraToFuelRotated =
          new Translation2d(result.cameraToFuelXUnrotated(), result.cameraToFuelYUnrotated())
              .rotateBy(robotRot);

      Translation2d robotToFuelRotated =
          cameraToFuelRotated.plus(robotToCamera2.getTranslation().toTranslation2d());

      Pose2d fuelPose2d = curRobotPose.plus(new Transform2d(robotToFuelRotated, new Rotation2d()));
      // empty rotation 2d for now bc fuel orientation doesn't matter bc they're spheres
      List<Double> xylist = new ArrayList<>();
      xylist.add(fuelPose2d.getX());
      xylist.add(fuelPose2d.getY());
      fieldFuelPoses.add(xylist);
    }

    // this here is terrible and painful but the alternative is to put a consumer
    // or actually maybe just a getter method? idk so that vision can process these as
    // part of the regular inputs. depends how annoying this format is to read thru ig
    var num = 0;
    for (List<Double> xy : fieldFuelPoses) {
      Logger.recordOutput("Vision/DetectedFuelPoses_" + num + "/x", xy.get(0));
      Logger.recordOutput("Vision/DetectedFuelPoses_" + num + "/y", xy.get(1));
      num += 1;
    }
  }

  public void updateTargetManagerRobotPose(Pose2d robotPose) {
    curRobotPose = robotPose;
  }

  public void updateTargetManagerTFLiteResults(int cameraIndex, TFLiteResult[] results) {
    for (TFLiteResult result : results) {
      if (cameraIndex == 0) {
        jessie0curResults.add(result);
      } else if (cameraIndex == 1) {
        jessie1curResults.add(result);
      } else if (cameraIndex == 2) {
        jessie2curResults.add(result);
      } else {

      }
    }
  }
}

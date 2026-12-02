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

public class TargetManager {

  private Pose2d curRobotPose = new Pose2d();
  private List<TFLiteResult> jessie0curResults = new ArrayList<>();
  private List<TFLiteResult> jessie1curResults = new ArrayList<>();
  private List<TFLiteResult> jessie2curResults = new ArrayList<>();

  // public static List<List<Double>> fieldFuelPoses = new ArrayList<>();
  public static List<Pose2d> fieldFuelPoses = new ArrayList<>();
  // public static List<Double> fieldFuelPosesAmbiguity = new ArrayList<>();

  // // vvv least to most ambiguity
  // public static List<Pose2d> posesOrderedByAmbiguity = new ArrayList<>();
  // public static List<Double> orderedAmbiguities = new ArrayList<>();

  public TargetManager() {}

  public void periodic() {
    // !!!bc of sheer volume, we may wanna limit the lists to just the least ambiguous results!!!
    fieldFuelPoses.clear();

    Rotation2d robotRot = curRobotPose.getRotation();
    for (TFLiteResult result : jessie0curResults) {
      Translation2d cameraToFuelRotated =
          new Translation2d(result.cameraToFuelXUnrotated(), result.cameraToFuelYUnrotated())
              .rotateBy(robotRot);

      Translation2d robotToFuelRotated =
          cameraToFuelRotated.plus(robotToCamera0.getTranslation().toTranslation2d());

      Pose2d fuelPose2d = curRobotPose.plus(new Transform2d(robotToFuelRotated, new Rotation2d()));
      // empty rotation 2d for now bc fuel orientation doesn't matter bc they're spheres
      fieldFuelPoses.add(fuelPose2d);
      // fieldFuelPosesAmbiguity.add(result.ambiguity());
    }
    for (TFLiteResult result : jessie1curResults) {
      Translation2d cameraToFuelRotated =
          new Translation2d(result.cameraToFuelXUnrotated(), result.cameraToFuelYUnrotated())
              .rotateBy(robotRot);

      Translation2d robotToFuelRotated =
          cameraToFuelRotated.plus(robotToCamera1.getTranslation().toTranslation2d());

      Pose2d fuelPose2d = curRobotPose.plus(new Transform2d(robotToFuelRotated, new Rotation2d()));
      // empty rotation 2d for now bc fuel orientation doesn't matter bc they're spheres
      fieldFuelPoses.add(fuelPose2d);
      // fieldFuelPosesAmbiguity.add(result.ambiguity());
    }
    for (TFLiteResult result : jessie2curResults) {
      Translation2d cameraToFuelRotated =
          new Translation2d(result.cameraToFuelXUnrotated(), result.cameraToFuelYUnrotated())
              .rotateBy(robotRot);

      Translation2d robotToFuelRotated =
          cameraToFuelRotated.plus(robotToCamera2.getTranslation().toTranslation2d());

      Pose2d fuelPose2d = curRobotPose.plus(new Transform2d(robotToFuelRotated, new Rotation2d()));
      // empty rotation 2d for now bc fuel orientation doesn't matter bc they're spheres
      fieldFuelPoses.add(fuelPose2d);
      // fieldFuelPosesAmbiguity.add(result.ambiguity());
      //   List<Double> xylist = new ArrayList<>();
      //   xylist.add(fuelPose2d.getX());
      //   xylist.add(fuelPose2d.getY());
      //   fieldFuelPoses.add(xylist);

    }

    // ambiguity:
    // lists are least to most ambiguity
    // posesOrderedByAmbiguity = new ArrayList<>();
    // orderedAmbiguities = new ArrayList<>();
    // int a = 0; // tracks position in fieldFuel lists
    // for (Pose2d pose2d : fieldFuelPoses) {
    //   if (orderedAmbiguities.size() > 0) {
    //     int b = 0; // tracks position in orderedAmbiguity lists
    //     for (double amb : orderedAmbiguities) {
    //       if (fieldFuelPosesAmbiguity.get(a) < amb) {
    //         //
    //         orderedAmbiguities.add(b, fieldFuelPosesAmbiguity.get(a));
    //         posesOrderedByAmbiguity.add(b, fieldFuelPoses.get(a));
    //         //
    //         break; // ends looping thru ambiguities as soon and it finds one that its less than
    //         // ie. breaks loop as soon as the ambiguity is correctly placed
    //       }
    //       b += 1;
    //     }

    //   } else {
    //     int b = 0; // tracks position in orderedAmbiguity lists
    //     // adds the first automatically if list is empty
    //     orderedAmbiguities.add(b, fieldFuelPosesAmbiguity.get(a));
    //     posesOrderedByAmbiguity.add(b, fieldFuelPoses.get(a));
    //   }
    //   a += 1;
    // }

    // this here is terrible and painful but the alternative is to put a consumer
    // or actually maybe just a getter method? idk so that vision can process these as
    // part of the regular inputs. depends how annoying this format is to read thru ig
    // var num = 0;
    // for (List<Double> xy : fieldFuelPoses) {
    //   Logger.recordOutput("Vision/DetectedFuelPoses_" + num + "/x", xy.get(0));
    //   Logger.recordOutput("Vision/DetectedFuelPoses_" + num + "/y", xy.get(1));
    //   num += 1;
    // }
    jessie0curResults.clear();
    jessie1curResults.clear();
    jessie2curResults.clear();
  }

  public static List<Pose2d> getAllFieldFuelPoses() {
    return fieldFuelPoses;
  }

  // public static List<Pose2d> getLeastAmbiguousFuelPoses() {
  //   // top 5 least ambiguous
  //   List<Pose2d> top5 = new ArrayList<>();
  //   int len = 0;
  //   if (posesOrderedByAmbiguity.size() < 5) {
  //     len = posesOrderedByAmbiguity.size();
  //   } else {
  //     len = 5;
  //   }
  //   for (int i = 0; i < len; i++) {
  //     top5.add(posesOrderedByAmbiguity.get(i));
  //   }

  //   return top5;
  // }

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

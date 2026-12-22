package frc.robot.commands;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.util.Units;
import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.vision.Vision;

public class PoseFactory {
  public static SimpleDriveToPose drivetoPose1;

  public PoseFactory(Drive drive, Vision vision) {
    Translation2d alignPose2dtrans1 = new Translation2d(2.598, 7.560);
    Rotation2d alignPose2drotat1 = new Rotation2d(Units.degreesToRadians(-90));
    Pose2d alignPose2d1 = new Pose2d(alignPose2dtrans1, alignPose2drotat1);

    drivetoPose1 = new SimpleDriveToPose(drive, alignPose2d1, true, vision, true);
  }

  public Command poseAlign1() {
    return drivetoPose1;
  }
}

// Copyright (c) 2021-2026 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD
// license that can be found in the LICENSE file
// at the root directory of this project.

package frc.robot.commands;

import static frc.robot.subsystems.vision.VisionConstants.fuelDiameter;

import com.pathplanner.lib.path.PathConstraints;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.controller.ProfiledPIDController;
import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Transform2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.trajectory.TrapezoidProfile;
import edu.wpi.first.math.util.Units;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.ConditionalCommand;
import frc.robot.subsystems.drive.Drive;
import frc.robot.subsystems.vision.TargetManager;
import frc.robot.util.TunableDouble;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.LinkedList;
import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public class DriveCommands {
  private static final double DEADBAND = 0.1;
  private static final DoubleSupplier ANGLE_KP = new TunableDouble("Tuning/ANGLE_KP", 5.0);
  private static final DoubleSupplier ANGLE_KD = new TunableDouble("Tuning/ANGLE_KD", 0.4);
  private static final DoubleSupplier ANGLE_MAX_VELOCITY =
      new TunableDouble("Tuning/ANGLE_MAX_VELOCITY", 8.0);
  private static final DoubleSupplier ANGLE_MAX_ACCELERATION =
      new TunableDouble("Tuning/ANGLE_MAX_ACCELERATION", 20.0);
  private static final double FF_START_DELAY = 2.0; // Secs
  private static final double FF_RAMP_RATE = 0.1; // Volts/Sec
  private static final double WHEEL_RADIUS_MAX_VELOCITY = 0.25; // Rad/Sec
  private static final double WHEEL_RADIUS_RAMP_RATE = 0.05; // Rad/Sec^2

  private DriveCommands() {}

  private static Translation2d getLinearVelocityFromJoysticks(double x, double y) {
    // Apply deadband
    double linearMagnitude = MathUtil.applyDeadband(Math.hypot(x, y), DEADBAND);
    Rotation2d linearDirection = new Rotation2d(Math.atan2(y, x));

    // Square magnitude for more precise control
    linearMagnitude = linearMagnitude * linearMagnitude;

    // Return new linear velocity
    return new Pose2d(Translation2d.kZero, linearDirection)
        .transformBy(new Transform2d(linearMagnitude, 0.0, Rotation2d.kZero))
        .getTranslation();
  }

  /**
   * Field relative drive command using two joysticks (controlling linear and angular velocities).
   */
  public static Command joystickDrive(
      Drive drive,
      DoubleSupplier xSupplier,
      DoubleSupplier ySupplier,
      DoubleSupplier omegaSupplier) {
    return Commands.run(
        () -> {
          // Get linear velocity
          Translation2d linearVelocity =
              getLinearVelocityFromJoysticks(xSupplier.getAsDouble(), ySupplier.getAsDouble());

          // Apply rotation deadband
          double omega = MathUtil.applyDeadband(omegaSupplier.getAsDouble(), DEADBAND);

          // Square rotation value for more precise control
          omega = Math.copySign(omega * omega, omega);

          // Convert to field relative speeds & send command
          ChassisSpeeds speeds =
              new ChassisSpeeds(
                  linearVelocity.getX() * drive.getMaxLinearSpeedMetersPerSec(),
                  linearVelocity.getY() * drive.getMaxLinearSpeedMetersPerSec(),
                  omega * drive.getMaxAngularSpeedRadPerSec());
          boolean isFlipped =
              DriverStation.getAlliance().isPresent()
                  && DriverStation.getAlliance().get() == Alliance.Red;
          drive.runVelocity(
              ChassisSpeeds.fromFieldRelativeSpeeds(
                  speeds,
                  isFlipped
                      ? drive.getRotation().plus(new Rotation2d(Math.PI))
                      : drive.getRotation()));
        },
        drive);
  }

  private static Rotation2d rotTarget = Rotation2d.kZero;

  /**
   * Field relative drive command using joystick for linear control and PID for angular control.
   * Possible use cases include snapping to an angle, aiming at a vision target, or controlling
   * absolute rotation with a joystick.
   */
  public static Command joystickDriveAtAngle(
      Drive drive,
      DoubleSupplier xSupplier,
      DoubleSupplier ySupplier,
      DoubleSupplier rotxSupplier,
      DoubleSupplier rotySupplier) {

    // Create PID controller
    ProfiledPIDController angleController =
        new ProfiledPIDController(
            ANGLE_KP.getAsDouble(),
            0.0,
            ANGLE_KD.getAsDouble(),
            new TrapezoidProfile.Constraints(
                ANGLE_MAX_VELOCITY.getAsDouble(), ANGLE_MAX_ACCELERATION.getAsDouble()));
    angleController.enableContinuousInput(-Math.PI, Math.PI);
    rotTarget =
        new Translation2d(rotxSupplier.getAsDouble(), rotySupplier.getAsDouble()).getAngle();

    // Construct command
    return Commands.run(
            () -> {
              angleController.setP(ANGLE_KP.getAsDouble());
              angleController.setD(ANGLE_KD.getAsDouble());
              angleController.setConstraints(
                  new TrapezoidProfile.Constraints(
                      ANGLE_MAX_VELOCITY.getAsDouble(), ANGLE_MAX_ACCELERATION.getAsDouble()));

              // Get linear velocity
              Translation2d linearVelocity =
                  getLinearVelocityFromJoysticks(xSupplier.getAsDouble(), ySupplier.getAsDouble());

              Translation2d rotTargetVec =
                  new Translation2d(rotxSupplier.getAsDouble(), rotySupplier.getAsDouble());
              if (rotTargetVec.getNorm() > .15) {
                rotTarget = rotTargetVec.getAngle();
              }

              // Calculate angular speed
              double omega =
                  angleController.calculate(
                      drive.getRotation().getRadians(), rotTarget.getRadians());

              // Convert to field relative speeds & send command
              ChassisSpeeds speeds =
                  new ChassisSpeeds(
                      linearVelocity.getX() * drive.getMaxLinearSpeedMetersPerSec(),
                      linearVelocity.getY() * drive.getMaxLinearSpeedMetersPerSec(),
                      omega);
              boolean isFlipped =
                  DriverStation.getAlliance().isPresent()
                      && DriverStation.getAlliance().get() == Alliance.Red;
              drive.runVelocity(
                  ChassisSpeeds.fromFieldRelativeSpeeds(
                      speeds,
                      isFlipped
                          ? drive.getRotation().plus(new Rotation2d(Math.PI))
                          : drive.getRotation()));
            },
            drive)

        // Reset PID controller when command starts
        .beforeStarting(() -> angleController.reset(drive.getRotation().getRadians()));
  }

  /**
   * Measures the velocity feedforward constants for the drive motors.
   *
   * <p>This command should only be used in voltage control mode.
   */
  public static Command feedforwardCharacterization(Drive drive) {
    List<Double> velocitySamples = new LinkedList<>();
    List<Double> voltageSamples = new LinkedList<>();
    Timer timer = new Timer();

    return Commands.sequence(
        // Reset data
        Commands.runOnce(
            () -> {
              velocitySamples.clear();
              voltageSamples.clear();
            }),

        // Allow modules to orient
        Commands.run(
                () -> {
                  drive.runCharacterization(0.0);
                },
                drive)
            .withTimeout(FF_START_DELAY),

        // Start timer
        Commands.runOnce(timer::restart),

        // Accelerate and gather data
        Commands.run(
                () -> {
                  double voltage = timer.get() * FF_RAMP_RATE;
                  drive.runCharacterization(voltage);
                  velocitySamples.add(drive.getFFCharacterizationVelocity());
                  voltageSamples.add(voltage);
                },
                drive)

            // When cancelled, calculate and print results
            .finallyDo(
                () -> {
                  int n = velocitySamples.size();
                  double sumX = 0.0;
                  double sumY = 0.0;
                  double sumXY = 0.0;
                  double sumX2 = 0.0;
                  for (int i = 0; i < n; i++) {
                    sumX += velocitySamples.get(i);
                    sumY += voltageSamples.get(i);
                    sumXY += velocitySamples.get(i) * voltageSamples.get(i);
                    sumX2 += velocitySamples.get(i) * velocitySamples.get(i);
                  }
                  double kS = (sumY * sumX2 - sumX * sumXY) / (n * sumX2 - sumX * sumX);
                  double kV = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);

                  NumberFormat formatter = new DecimalFormat("#0.00000");
                  System.out.println("********** Drive FF Characterization Results **********");
                  System.out.println("\tkS: " + formatter.format(kS));
                  System.out.println("\tkV: " + formatter.format(kV));
                }));
  }

  /** Measures the robot's wheel radius by spinning in a circle. */
  public static Command wheelRadiusCharacterization(Drive drive) {
    SlewRateLimiter limiter = new SlewRateLimiter(WHEEL_RADIUS_RAMP_RATE);
    WheelRadiusCharacterizationState state = new WheelRadiusCharacterizationState();

    return Commands.parallel(
        // Drive control sequence
        Commands.sequence(
            // Reset acceleration limiter
            Commands.runOnce(
                () -> {
                  limiter.reset(0.0);
                }),

            // Turn in place, accelerating up to full speed
            Commands.run(
                () -> {
                  double speed = limiter.calculate(WHEEL_RADIUS_MAX_VELOCITY);
                  drive.runVelocity(new ChassisSpeeds(0.0, 0.0, speed));
                },
                drive)),

        // Measurement sequence
        Commands.sequence(
            // Wait for modules to fully orient before starting measurement
            Commands.waitSeconds(1.0),

            // Record starting measurement
            Commands.runOnce(
                () -> {
                  state.positions = drive.getWheelRadiusCharacterizationPositions();
                  state.lastAngle = drive.getRotation();
                  state.gyroDelta = 0.0;
                }),

            // Update gyro delta
            Commands.run(
                    () -> {
                      var rotation = drive.getRotation();
                      state.gyroDelta += Math.abs(rotation.minus(state.lastAngle).getRadians());
                      state.lastAngle = rotation;
                    })

                // When cancelled, calculate and print results
                .finallyDo(
                    () -> {
                      double[] positions = drive.getWheelRadiusCharacterizationPositions();
                      double wheelDelta = 0.0;
                      for (int i = 0; i < 4; i++) {
                        wheelDelta += Math.abs(positions[i] - state.positions[i]) / 4.0;
                      }
                      double wheelRadius = (state.gyroDelta * Drive.DRIVE_BASE_RADIUS) / wheelDelta;

                      NumberFormat formatter = new DecimalFormat("#0.000");
                      System.out.println(
                          "********** Wheel Radius Characterization Results **********");
                      System.out.println(
                          "\tWheel Delta: " + formatter.format(wheelDelta) + " radians");
                      System.out.println(
                          "\tGyro Delta: " + formatter.format(state.gyroDelta) + " radians");
                      System.out.println(
                          "\tWheel Radius: "
                              + formatter.format(wheelRadius)
                              + " meters, "
                              + formatter.format(Units.metersToInches(wheelRadius))
                              + " inches");
                    })));
  }

  private static class WheelRadiusCharacterizationState {
    double[] positions = new double[4];
    Rotation2d lastAngle = Rotation2d.kZero;
    double gyroDelta = 0.0;
  }

  public static Command setCoastMode(Drive drive, boolean coast) {
    return Commands.runOnce(() -> drive.setCoast(coast), drive);
  }

  // Since we are using a holonomic drivetrain, the rotation component of this pose
  // represents the goal holonomic rotation
  static Pose2d targetPose = new Pose2d(14, 3.2, Rotation2d.fromDegrees(180));
  // static Pose2d targetPoseBlue = new Pose2d(16.54 - 3, 8.07 - 5, Rotation2d.fromDegrees(180));

  // Create the constraints to use while pathfinding
  static PathConstraints constraints =
      new PathConstraints(2, 2.0, Units.degreesToRadians(540), Units.degreesToRadians(720));

  // Since AutoBuilder is configured, we can use it to build pathfinding commands
  /*
  public static Command pathfindingCommandRed =
      AutoBuilder.pathfindToPose(
          targetPoseRed, constraints, 0.0 // Goal end velocity in meters/sec
          );
  */
  /*
  public static Command pathfindingCommand =
      AutoBuilder.pathfindToPose(
          targetPose, constraints, 0.0 // Goal end velocity in meters/sec
          );

  public static Command pathFind(Drive drive) {
    return pathfindingCommand;
  }

  public static Command cancelPath(Drive drive) {
    return Commands.runOnce(drive::stop, drive);
  }
    */
  // Drive to target:
  // distBuffer for aligning but leaving space between robot and target
  // will need another command if the alignedRot is a fixed value, like parallel to a wall
  public static Command driveAndAlignToTarget(
      Drive drive, Supplier<Pose2d> poseSupplier, double distBuffer) {
    // returns SimpleDriveToPose with the pose target adjusted for align angle & distance buffer
    // and returns empty command if the posesupplier is null
    return new ConditionalCommand(
        Commands.none(),
        new SimpleDriveToPose(
            drive,
            () -> {
              Pose2d pose = poseSupplier.get();
              // gets angle from robot to object
              double alignedRot =
                  Math.atan2(
                      TargetManager.getStoredRobotPose().getY() - pose.getY(),
                      TargetManager.getStoredRobotPose().getX() - pose.getX());
              // gets translation components adjusted for distance buffer
              double distToTarget =
                  pose.getTranslation()
                      .getDistance(TargetManager.getStoredRobotPose().getTranslation());
              double lengthRatio = (distToTarget - distBuffer) / distToTarget;

              // adjusts for distance buffer by multiplying side lengths of robot to fuel by
              // hypotenuse
              // length ratio
              Translation2d adjustedTranslation =
                  (TargetManager.getStoredRobotPose().getTranslation().minus(pose.getTranslation()))
                      .times(lengthRatio);
              // === // there may be a slightly better way to format this math but I think it's
              // correct
              return new Pose2d(
                  TargetManager.getStoredRobotPose().getTranslation().minus(adjustedTranslation),
                  new Rotation2d(alignedRot));
              // ===
            }),
        () -> poseSupplier.get() == null);
  }

  public static Command driveToClosestFuel(Drive drive, Supplier<Pose2d> poseSupplier) {
    return driveAndAlignToTarget(drive, poseSupplier, fuelDiameter * 4);
  }
}

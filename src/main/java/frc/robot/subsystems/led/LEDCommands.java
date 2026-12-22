package frc.robot.subsystems.led;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.led.LEDConstants.LEDState;

public class LEDCommands {
  public static Command showSchoolSpirit(LEDSubsystem led) {
    return led.runOnce(
            () -> {
              led.setLEDState(LEDState.ALLDERDICE);
            })
        .ignoringDisable(true);
  }

  public static Command haveAnEpisode(LEDSubsystem led) {
    return led.run(
            () -> {
              led.setLEDState(LEDState.SEIZURE);
            })
        .ignoringDisable(true);
  }

  public static Command comeOutToParents(LEDSubsystem led) {
    return led.run(
            () -> {
              led.setLEDState(LEDState.GAY);
            })
        .ignoringDisable(true);
  }

  public static Command saveThePlanet(LEDSubsystem led) {
    return led.run(
            () -> {
              led.setLEDState(LEDState.NULL);
            })
        .ignoringDisable(true);
  }

  public static Command grabSomeGasoline(LEDSubsystem led) {
    return led.run(
            () -> {
              led.setLEDState(LEDState.ARSON);
            })
        .ignoringDisable(true);
  }
}

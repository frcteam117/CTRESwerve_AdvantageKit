package frc.robot.subsystems.led;

import static frc.robot.subsystems.led.LEDConstants.*;

import org.littletonrobotics.junction.AutoLog;

public interface LEDIO {
  @AutoLog
  public static class LEDIOInputs {
    public boolean connected = false;
    public LEDState currentState = LEDState.NULL;
  }

  public default void updateInputs(LEDIOInputs inputs) {}

  public default void changeState(LEDState state) {}

  public default void clear() {}
}

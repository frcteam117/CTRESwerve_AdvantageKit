package frc.robot.subsystems.led;

import static frc.robot.subsystems.led.LEDConstants.*;

import frc.robot.subsystems.led.LEDConstants.LEDState;

public class LEDIOSim implements LEDIO {
  private static LEDState ledState = LEDState.NULL;

  @Override
  public void updateInputs(LEDIOInputs inputs) {
    inputs.connected = true;
    inputs.currentState = ledState;
  }

  @Override
  public void changeState(LEDState state) {
    ledState = state;
  }
}

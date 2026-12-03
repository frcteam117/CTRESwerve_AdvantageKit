package frc.robot.subsystems.led;

import static frc.robot.subsystems.led.LEDConstants.*;

import com.ctre.phoenix6.sim.CANdleSimState;
import frc.robot.subsystems.led.LEDConstants.LEDState;

public class LEDIOSim implements LEDIO {
  private static final CANdleSimState candle = new CANdleSimState(null);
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

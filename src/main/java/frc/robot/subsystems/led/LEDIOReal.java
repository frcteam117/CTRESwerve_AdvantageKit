package frc.robot.subsystems.led;

import static frc.robot.subsystems.led.LEDConstants.*;

import com.ctre.phoenix6.hardware.CANdle;
import frc.robot.subsystems.led.LEDConstants.LEDState;

public class LEDIOReal implements LEDIO {
  private static final CANdle candle = new CANdle(CAN_ID, kCANBus);
  private static LEDState ledState = LEDState.NULL;

  @Override
  public void updateInputs(LEDIOInputs inputs) {
    inputs.connected = candle.isConnected();
    inputs.currentState = ledState;
  }

  @Override
  public void changeState(LEDState state) {
    ledState = state;
    switch (state) {
      case NULL:
        candle.setControl(emptyBlack);
        break;
      case ALLDERDICE:
        candle.setControl(defaultGreen);
        break;
      case SEIZURE:
        candle.setControl(flashingGreen);
        break;
      case GAY:
        candle.setControl(rainbowAnimation);
        break;
      case ARSON:
        candle.setControl(leftFireAnimation);
        candle.setControl(rightFireAnimation);
        break;
    }
  }

  @Override
  public void clear() {
    candle.clearAllAnimations();
  }
}

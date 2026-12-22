package frc.robot.subsystems.led;

import static edu.wpi.first.units.Units.*;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.controls.FireAnimation;
import com.ctre.phoenix6.controls.RainbowAnimation;
import com.ctre.phoenix6.controls.SolidColor;
import com.ctre.phoenix6.controls.StrobeAnimation;
import com.ctre.phoenix6.signals.AnimationDirectionValue;
import com.ctre.phoenix6.signals.RGBWColor;

public class LEDConstants {
  public static enum LEDState {
    NULL,
    ALLDERDICE,
    SEIZURE,
    GAY,
    ARSON,
  }

  private static int LED_LENGTH = 50; // 220;
  public static final RainbowAnimation rainbowAnimation =
      new RainbowAnimation(8, LED_LENGTH + 8)
          .withSlot(0)
          .withBrightness(1)
          .withDirection(AnimationDirectionValue.Forward)
          .withFrameRate(Hertz.of(300))
          .withBrightness(1);

  public static final FireAnimation leftFireAnimation =
      new FireAnimation(8, 8 + LED_LENGTH / 2)
          .withSlot(1)
          .withDirection(AnimationDirectionValue.Backward)
          .withFrameRate(Hertz.of(100))
          .withSparking(1)
          .withCooling(0.75)
          .withBrightness(1);

  public static final FireAnimation rightFireAnimation =
      new FireAnimation(9 + LED_LENGTH / 2, 8 + LED_LENGTH)
          .withSlot(2)
          .withDirection(AnimationDirectionValue.Forward)
          .withFrameRate(Hertz.of(100))
          .withSparking(1)
          .withCooling(0.25)
          .withBrightness(1);

  private static final RGBWColor black = new RGBWColor(0, 0, 0, 0);
  public static final SolidColor emptyBlack = new SolidColor(8, LED_LENGTH + 8).withColor(black);

  private static final RGBWColor green = new RGBWColor(10, 200, 10, 30);
  public static final SolidColor defaultGreen = new SolidColor(8, LED_LENGTH + 8).withColor(green);

  public static final StrobeAnimation flashingGreen =
      new StrobeAnimation(8, LED_LENGTH + 8)
          .withSlot(3)
          .withColor(green)
          .withUpdateFreqHz(300)
          .withFrameRate(20);

  public static int CAN_ID = 18;
  public static final CANBus kCANBus = new CANBus("Default Name", "./logs/example.hoot");
}

package frc.robot.subsystems.vision;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.wpilibj.RobotController;
import java.util.List;

public class TrackedFuel {
  //
  private final double acceptableDistOffset =
      0.05; // pose can be 0.05 meters off and still be considered the same fuel
  // private final double rotOffset = ;
  //
  private List<Fuel> trackedFuel;

  public class Fuel {
    public int index;
    public Pose2d lastSeenPose;
    public double lastSeenTimeStamp;

    public Fuel(int index, Pose2d initialPose, double initialTimeStamp) {
      this.index = index;
      this.lastSeenPose = initialPose;
      this.lastSeenTimeStamp = initialTimeStamp;
    }
  }

  public TrackedFuel(List<Fuel> fuel) {
    this.trackedFuel = fuel;
  }

  // ** loops through tracked poses & updates existing fuel and adds new ones */
  // TODO: use hash sets to save memory/time?
  // because right now it loops through the whole list several times per loop and thats not great
  // esp
  // with more gamepieces
  // TODO: figure out how to actually use a hash set for this
  public void updateOneFuelPositionWithTime(Pose2d pose, double timeStamp) {
    boolean addFuel = true;
    for (Fuel fuel : trackedFuel) {
      if (isPoseNear(fuel.lastSeenPose, pose, acceptableDistOffset)) {
        fuel.lastSeenPose = pose;
        fuel.lastSeenTimeStamp = timeStamp;
        addFuel = false;
        break;
      }
    }
    if (addFuel) {
      trackedFuel.add(new Fuel(trackedFuel.size(), pose, timeStamp));
    }
  }

  /** removes all fuel that havent been seen in 3 seconds or more from trackedFuel */
  public void clearOutdatedFuel() {
    for (Fuel fuel : trackedFuel) {
      double timeSinceSeen = RobotController.getFPGATime() - fuel.lastSeenTimeStamp;
      if (timeSinceSeen > 300) { // in microseconds: CHECK IF 300 IS RIGHT
        trackedFuel.remove(fuel.index);
      }
    }
  }

  public List<Fuel> getFuel() {
    return trackedFuel;
  }

  /** Checks if pose1 is within an acceptable offset of pose2 */
  private boolean isPoseNear(Pose2d pose1, Pose2d pose2, double acceptableOffset) {
    boolean isNear =
        (Math.abs(pose1.getMeasureX().baseUnitMagnitude() - pose2.getMeasureX().baseUnitMagnitude())
                <= acceptableOffset)
            && (Math.abs(
                    pose1.getMeasureY().baseUnitMagnitude()
                        - pose2.getMeasureY().baseUnitMagnitude())
                <= acceptableOffset);
    return isNear;
  }
}

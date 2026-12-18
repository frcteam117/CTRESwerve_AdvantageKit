package frc.robot.subsystems.vision;

import java.util.List;

import edu.wpi.first.math.geometry.Pose2d;

public class TrackedFuel {
    //
    private final double acceptableDistOffset = 0.05; // pose can be 0.05 meters off and still be considered the same fuel
    // private final double rotOffset = ;
    //
    private List<Fuel> trackedFuel;


    public record Fuel(
        Pose2d lastSeenPosition,
        double lastSeenTimeStamp
    ) {}

    public TrackedFuel(List<Fuel> fuel) {
        this.trackedFuel = trackedFuel;
    }

    public void updateOneFuelPositionWithTime(Pose2d pose, double timeStamp) {
        for (Fuel fuel : trackedFuel) {
            if (isPoseNear(fuel.lastSeenPosition, pose, acceptableDistOffset)) {
                fuel.lastSeenPosition = pose;
            }
        }

    }

    /** Checks if pose1 is within an acceptable offset of pose2 */
    private boolean isPoseNear(Pose2d pose1, Pose2d pose2, double acceptableOffset) {
        boolean isNear = 
            (Math.abs(pose1.getMeasureX().baseUnitMagnitude() 
                - pose2.getMeasureX().baseUnitMagnitude()) <= acceptableOffset) &&
            (Math.abs(pose1.getMeasureY().baseUnitMagnitude() 
                - pose2.getMeasureY().baseUnitMagnitude()) <= acceptableOffset);
        return isNear;
    }


    
}

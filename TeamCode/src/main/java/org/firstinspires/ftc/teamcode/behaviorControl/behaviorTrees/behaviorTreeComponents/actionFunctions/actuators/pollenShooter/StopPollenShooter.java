package org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.actuators.pollenShooter;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.ActionFunction;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.BlackBoard;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Status;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.pollenShooter.PollenShooterController;

/**
 * One-shot: stops the Pollen shooter, then answers SUCCESS forever (the latch).
 * Used in InitializeBehaviorTree so the robot starts with it stopped.
 */
public class StopPollenShooter implements ActionFunction {
    private final Telemetry telemetry;
    private final PollenShooterController pollenShooterController;
    private Status lastStatus = Status.FAILURE;   // FAILURE = "haven't done it yet"

    public StopPollenShooter(Telemetry telemetry, PollenShooterController pollenShooterController) {
        this.telemetry = telemetry;
        this.pollenShooterController = pollenShooterController;
    }

    @Override
    public Status perform(BlackBoard blackBoard) {
        if (lastStatus == Status.SUCCESS) {
            return lastStatus;                    // already done: skip
        }
        pollenShooterController.stop();
        lastStatus = Status.SUCCESS;
        return lastStatus;
    }
}

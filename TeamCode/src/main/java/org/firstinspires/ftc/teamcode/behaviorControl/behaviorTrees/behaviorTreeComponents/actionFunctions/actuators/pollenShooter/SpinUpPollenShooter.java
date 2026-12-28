package org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.actuators.pollenShooter;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.ActionFunction;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.BlackBoard;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Status;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.pollenShooter.PollenShooterController;

/**
 * Spins the Pollen flywheel up to the speed written on the blackboard, and waits
 * (RUNNING) until it gets there, then answers SUCCESS. Mirrors last season's
 * SpinUpShooter, which read "TargetShooterRPM" from the blackboard.
 *
 * New this season: a time limit. If it hasn't reached the speed after
 * TIMEOUT_SECONDS (low battery, a jam), it answers FAILURE instead of waiting forever.
 */
public class SpinUpPollenShooter implements ActionFunction {
    Telemetry telemetry;
    PollenShooterController pollenShooterController;
    Status lastStatus = Status.FAILURE;
    Status status;

    /** The blackboard slot this step reads the target speed (RPM) from.
     *  Something earlier in the tree must write it (e.g. a future CalculatePollenRPM). */
    public static final String TARGET_RPM_KEY = "PollenShooterTargetRPM";

    /** Give up after this long. */
    public static final double TIMEOUT_SECONDS = 3.0;
    private long startNanos = 0;   // 0 = not started yet

    public SpinUpPollenShooter(Telemetry telemetry, PollenShooterController pollenShooterController) {
        this.telemetry = telemetry;
        this.pollenShooterController = pollenShooterController;
    }

    public Status perform(BlackBoard blackBoard) {
        if (lastStatus == Status.SUCCESS) {
            return lastStatus;
        }

        Object target = blackBoard.getValue(TARGET_RPM_KEY);
        if (target == null) {
            telemetry.addData("[SpinUpPollenShooter]", "no target RPM on the blackboard");
            return Status.FAILURE;            // nothing told us how fast to spin
        }
        double targetVelocity = (double) target;

        // Start the clock on the first tick
        if (startNanos == 0) {
            startNanos = System.nanoTime();
        }

        // Activate the shooter mechanism
        pollenShooterController.spinToTargetVelocity(targetVelocity);
        telemetry.addData("[SpinUpPollenShooter]", targetVelocity);

        if (pollenShooterController.isOnTarget()) {
            status = Status.SUCCESS;          // up to speed: ready to fire
        } else if ((System.nanoTime() - startNanos) / 1e9 > TIMEOUT_SECONDS) {
            telemetry.addData("[SpinUpPollenShooter]", "never reached speed: gave up");
            startNanos = 0;                   // a retry gets a fresh time limit
            status = Status.FAILURE;
        } else {
            status = Status.RUNNING;          // still speeding up
        }

        lastStatus = status;
        return status;
    }
}


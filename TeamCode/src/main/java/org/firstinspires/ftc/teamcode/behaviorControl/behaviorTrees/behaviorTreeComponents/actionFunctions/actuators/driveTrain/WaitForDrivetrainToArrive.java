package org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.actuators.driveTrain;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.ActionFunction;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.BlackBoard;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Status;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.driveTrain.AutoDriveTrainController;

/**
 * Holds the tree here (RUNNING) until the robot finishes its drive, then SUCCESS.
 * Put one after every drive step.
 *
 * New this season: a time limit, like SpinUpPollenShooter's. If the robot gets stuck
 * (on a wall or another robot), it stops the wheels and answers FAILURE, so the tree
 * runs no more drives. That matters: the next path expects the robot to be at the end
 * of this one. From anywhere else, it could cut straight through the hive.
 */
public class WaitForDrivetrainToArrive implements ActionFunction {
    private AutoDriveTrainController autoDriveTrainController;
    private Telemetry telemetry;

    /** Give up after this long. TUNE: a little more than the longest drive really takes. */
    public static final double TIMEOUT_SECONDS = 5.0;

    private Status lastStatus = Status.FAILURE;
    private long startNanos = 0;   // 0 = not started yet
    private boolean gaveUp = false;

    public WaitForDrivetrainToArrive(Telemetry telemetry, AutoDriveTrainController autoDriveTrainController) {
        this.telemetry = telemetry;
        this.autoDriveTrainController = autoDriveTrainController;
    }

    @Override
    public Status perform(BlackBoard blackBoard) {
        if (lastStatus == Status.SUCCESS) {
            return lastStatus;
        }
        if (gaveUp) {
            return Status.FAILURE;
        }

        // Start the clock on the first tick
        if (startNanos == 0) {
            startNanos = System.nanoTime();
        }
        double seconds = (System.nanoTime() - startNanos) / 1e9;

        if (!autoDriveTrainController.isBusy()) {
            lastStatus = Status.SUCCESS;          // arrived
        } else if (seconds > TIMEOUT_SECONDS) {
            autoDriveTrainController.stop();      // stuck: stop pushing
            telemetry.addLine("[WaitForDrivetrainToArrive] took too long: stopped");
            gaveUp = true;
            lastStatus = Status.FAILURE;
        } else {
            lastStatus = Status.RUNNING;          // still driving
        }
        return lastStatus;
    }
}


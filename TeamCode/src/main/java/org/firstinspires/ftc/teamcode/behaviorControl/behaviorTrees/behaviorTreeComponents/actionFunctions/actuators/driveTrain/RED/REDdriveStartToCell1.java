package org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.actuators.driveTrain.RED;

import com.pedropathing.paths.Path;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.ActionFunction;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.BlackBoard;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Status;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.driveTrain.AutoDriveTrainController;
import org.firstinspires.ftc.teamcode.pedro.REDFieldPoses;

/**
 * RED drive 1 of 10: from the start to the Cell 1 shooting spot.
 * It only STARTS the drive. Put WaitForDrivetrainToArrive after it in the tree.
 */
public class REDdriveStartToCell1 implements ActionFunction {
    private AutoDriveTrainController autoDriveTrainController;
    private Telemetry telemetry;

    private Status lastStatus = Status.FAILURE;

    private Path drivePath;

    public REDdriveStartToCell1(Telemetry telemetry, AutoDriveTrainController autoDriveTrainController) {
        this.telemetry = telemetry;
        this.autoDriveTrainController = autoDriveTrainController;
    }

    @Override
    public Status perform(BlackBoard blackBoard) {
        // Already started: don't start it again
        if (lastStatus == Status.SUCCESS) {
            return lastStatus;
        }

        // Wait for the drive before this one to finish
        if (autoDriveTrainController.isBusy()) {
            lastStatus = Status.RUNNING;
            return lastStatus;
        }

        drivePath = REDFieldPoses.startToCell1();
        boolean started = autoDriveTrainController.followPath(drivePath);

        lastStatus = started ? Status.SUCCESS : Status.FAILURE;
        return lastStatus;
    }
}

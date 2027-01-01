package org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.actuators.driveTrain;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.ActionFunction;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.BlackBoard;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Status;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.driveTrain.AutoDriveTrainController;

/**
 * Every tick: lets Pedro read the robot's position and move the motors. Always SUCCESS.
 * It goes near the TOP of the auto tree, because nothing drives without it.
 * This is the auto version of RunDriveTrain.
 */
public class RunAutoDriveTrain implements ActionFunction {
    private AutoDriveTrainController autoDriveTrainController;
    private Telemetry telemetry;

    public RunAutoDriveTrain(Telemetry telemetry, AutoDriveTrainController autoDriveTrainController) {
        this.telemetry = telemetry;
        this.autoDriveTrainController = autoDriveTrainController;
    }

    @Override
    public Status perform(BlackBoard blackBoard) {
        autoDriveTrainController.update();
        autoDriveTrainController.showPosition();
        return Status.SUCCESS;
    }
}


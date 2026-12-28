package org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.actuators.pollenShooter;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.ActionFunction;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.BlackBoard;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Status;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.pollenShooter.PollenShooterController;

/**
 * Every tick: calls PollenShooterController.update(), which holds the flywheel at its target RPM.
 * A "service" step: it never decides anything and always answers SUCCESS.
 * Goes near the top of every tree that uses the Pollen shooter.
 */
public class RunPollenShooter implements ActionFunction {
    private final Telemetry telemetry;
    private final PollenShooterController pollenShooterController;

    public RunPollenShooter(Telemetry telemetry, PollenShooterController pollenShooterController) {
        this.telemetry = telemetry;
        this.pollenShooterController = pollenShooterController;
    }

    @Override
    public Status perform(BlackBoard blackBoard) {
        pollenShooterController.update();
        return Status.SUCCESS;
    }
}

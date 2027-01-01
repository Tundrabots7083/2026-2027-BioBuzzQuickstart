package org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.actuators.driveTrain;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.ActionFunction;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.BlackBoard;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Status;
import org.firstinspires.ftc.teamcode.hardwareConfig.sensors.gamepad.GamepadSnapshot;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.driveTrain.DriveTrainController;
import org.firstinspires.ftc.teamcode.hardwareControl.sensors.gamepad.GamepadDelta;

/**
 * TeleOp driving through Pedro 3 (every tick, always SUCCESS).
 *
 *   gamepad1 left stick      drive forward/back and strafe
 *   gamepad1 right stick X   turn
 *   gamepad1 right bumper    toggle slow mode (last season: gamepad2)
 *
 * Robot-centric: "forward" is wherever the robot is facing.
 * BRAKE PAD: while the blackboard says driveLocked = true (set by PollenShootAction),
 * the sticks are ignored and the robot stops (motors in brake mode).
 * Holding position against pushes needs Pedro: add it with autonomous.
 */
public class TeleOpDrive implements ActionFunction {
    private final Telemetry telemetry;
    private final DriveTrainController driveTrainController;

    /** Slow mode multiplies every stick by this (last season: 0.5). TUNE with the drivers. */
    private static final double SLOW_MULTIPLIER = 0.5;

    private boolean slowMode = false;   // toggled by gamepad1 right bumper

    public TeleOpDrive(Telemetry telemetry, DriveTrainController driveTrainController) {
        this.telemetry = telemetry;
        this.driveTrainController = driveTrainController;
    }

    @Override
    public Status perform(BlackBoard blackBoard) {
        // Brake pad down: ignore the sticks and stop
        if (Boolean.TRUE.equals(blackBoard.getValue("driveLocked"))) {
            driveTrainController.manualDrive(0, 0, 0);
            telemetry.addLine("DRIVE LOCKED (shooting)");
            return Status.SUCCESS;
        }

        // gamepad1 right bumper: toggle slow mode
        GamepadDelta gamepad1Delta = (GamepadDelta) blackBoard.getValue("gamepad1Delta");
        if (gamepad1Delta != null && gamepad1Delta.rightBumperPressed) {
            slowMode = !slowMode;
        }

        GamepadSnapshot gamepad1 = (GamepadSnapshot) blackBoard.getValue("gamepad1Snapshot");

        // No gamepad data yet (very first tick): ask Pedro to hold still.
        if (gamepad1 == null) {
            driveTrainController.manualDrive(0, 0, 0);
            return Status.SUCCESS;
        }

        double scale = slowMode ? SLOW_MULTIPLIER : 1.0;

        // The SDK's sticks: up is NEGATIVE, right is POSITIVE.
        // Pedro wants: forward +, LEFT +, counterclockwise +.  Hence all three minus signs.
        driveTrainController.manualDrive(
                -gamepad1.leftStickY * scale,   // forward
                -gamepad1.leftStickX * scale,   // lateral (left +)
                -gamepad1.rightStickX * scale   // turn (counterclockwise +)
        );
        return Status.SUCCESS;
    }
}

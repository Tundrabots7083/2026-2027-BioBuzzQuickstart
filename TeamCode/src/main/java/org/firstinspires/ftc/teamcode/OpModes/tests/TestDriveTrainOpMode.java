package org.firstinspires.ftc.teamcode.OpModes.tests;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTree.DriveTrainTestBehaviorTree;

/**
 * ============================================================
 *  TEST: DRIVETRAIN (TeleOp driving, same controls as last season)
 * ============================================================
 * Gamepad 1:  left stick = drive and strafe, right stick X = turn
 * Gamepad 2:  right bumper = slow mode on/off
 *
 * The screen shows the four wheel powers.
 */
@TeleOp(name = "Test DriveTrain", group = "test")
public class TestDriveTrainOpMode extends LinearOpMode {
    DriveTrainTestBehaviorTree behaviorTree = null;

    @Override
    public void runOpMode() {
        // ---------- INIT ----------
        for (LynxModule hub : hardwareMap.getAll(LynxModule.class)) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        behaviorTree = new DriveTrainTestBehaviorTree(this, telemetry);

        telemetry.addLine("Ready. Press Start, then drive with gamepad 1.");
        telemetry.update();

        waitForStart();

        // ---------- RUN ----------
        while (opModeIsActive()) {
            behaviorTree.tick();
            telemetry.update();
        }

        // ---------- END ----------
        behaviorTree.stopDrive();
    }
}

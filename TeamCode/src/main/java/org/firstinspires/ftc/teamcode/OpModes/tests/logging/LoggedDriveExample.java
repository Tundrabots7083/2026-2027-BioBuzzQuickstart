package org.firstinspires.ftc.teamcode.OpModes.tests.logging;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.utils.CsvLogger;

@TeleOp(name = "Logged Drive Example")
public class LoggedDriveExample extends LinearOpMode {
    @Override
    public void runOpMode() {
        DcMotor leftDrive = hardwareMap.get(DcMotor.class, "leftDrive");
        double targetPower = 0.0;
        int encoderPos = 0;

        CsvLogger logger = new CsvLogger("drive_test", "target_power", "encoder_pos", "state");

        telemetry.addData("Log File", logger.getFilePath());
        telemetry.update();

        waitForStart();

        try {
            while (opModeIsActive()) {
                targetPower = -gamepad1.left_stick_y;
                leftDrive.setPower(targetPower);
                encoderPos = leftDrive.getCurrentPosition();
                String state = Math.abs(targetPower) > 0.05 ? "MOVING" : "IDLE";

                logger.log(targetPower, encoderPos, state);

                telemetry.addData("Encoder", encoderPos);
                telemetry.update();
            }
        } finally {
            logger.close();
        }
    }
}

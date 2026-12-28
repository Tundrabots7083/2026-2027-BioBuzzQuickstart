package org.firstinspires.ftc.teamcode.hardwareConfig.actuators.driveTrain;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
public class DriveTrainConstants {
    // Motor names in the hub config. These are the MULE's (from Pedro tuning). CHECK for the robot you drive.
    public String frontLeftName = "front_left";
    public String frontRightName = "front_right";
    public String backLeftName = "rear_left";
    public String backRightName = "rear_right";
    // Directions: set so every wheel spins "forward" when given positive power. Left side is usually REVERSE.
    public DcMotorSimple.Direction frontLeftDirection = DcMotorSimple.Direction.REVERSE;
    public DcMotorSimple.Direction frontRightDirection = DcMotorSimple.Direction.FORWARD;
    public DcMotorSimple.Direction backLeftDirection = DcMotorSimple.Direction.REVERSE;
    public DcMotorSimple.Direction backRightDirection = DcMotorSimple.Direction.FORWARD;
    // BRAKE: wheels resist turning when the sticks are let go (last season used brake mode in TeleOp too).
    public DcMotor.ZeroPowerBehavior zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE;
    public double maxPower = 1.0;
}

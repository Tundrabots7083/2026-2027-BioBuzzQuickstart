package org.firstinspires.ftc.teamcode.hardwareConfig.actuators.nectarShooter;


import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

public class NectarShooterConstants {
    public String motorName = "NectarShooter";
    //public String motorConfigurationType = "clone";
    public int ticksPerRev = 28; // gobilda ticks 6000 rpm
    public double achievableMaxRPMFraction = 1.0;
    public double gearing = 1;
    public DcMotor.RunMode mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER;
    public DcMotor.RunMode resetMode = DcMotor.RunMode.STOP_AND_RESET_ENCODER;
    public DcMotorSimple.Direction motorDirection = DcMotorSimple.Direction.REVERSE;
    public DcMotor.ZeroPowerBehavior motorZeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE;
    public double startPosition = 0;
    public double targetPosition = 0;
    public double tolerableError = 30; //rpm

    public String elevationServoName = "ElevationServo";
    public double extendedPosition = 50;    //mm
    public double retractedPositon = 0;     //mm
}
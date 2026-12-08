package org.firstinspires.ftc.teamcode.hardwareControl.actuators.pollenShooter;


import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.MotorConfigurationType;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenShooter.PollenShooterConstants;
import org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenShooter.PollenShooterTBHControllerConstants;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.common.TBHController;

public class PollenShooterController {

    private DcMotorEx shooterMotor;

    PollenShooterConstants shooterConstants;
    PollenShooterTBHControllerConstants tbhConstants;

    private double START_VELOCITY;
    private double TOLERABLE_ERROR;
    private double targetVelocity;


    private double Kp;
    private double Kf_a;
    private double Kf_b;
    private double Kf_c;

    /// motion control
    private TBHController tbhController;

    private double currentVelocity;

    private double lastPower = 0.0;

    ///

    private boolean initialized = false;

    // Private static instance (eager initialization)
    private static final PollenShooterController INSTANCE = new PollenShooterController();
    private Telemetry telemetry;

    // Private constructor to prevent instantiation
    private PollenShooterController() {

    }

    // Public method to access the singleton instance
    public static PollenShooterController getInstance() {
        return INSTANCE;
    }


    // Initialization method — must be called once at the beginning
    public void initialize(HardwareMap hardwareMap, Telemetry telemetry) {
        if (initialized) {
            return;
        }
        this.telemetry = telemetry;
        setupConstants();

        initializeMotor(hardwareMap);
        initializeLocalVariablesWithConstants();
        initializeTBHController();

        initialized = true;
    }

    private void setupConstants() {
        shooterConstants = new PollenShooterConstants();
    }

    private void initializeMotor(HardwareMap hardwareMap){
        shooterMotor = hardwareMap.get(DcMotorEx.class, shooterConstants.motorName);
        MotorConfigurationType motorConfigurationType = shooterMotor.getMotorType().clone();
        motorConfigurationType.setTicksPerRev(shooterConstants.ticksPerRev);
        motorConfigurationType.setGearing(shooterConstants.gearing);
        motorConfigurationType.setAchieveableMaxRPMFraction(shooterConstants.achievableMaxRPMFraction);

        shooterMotor.setMotorType(motorConfigurationType);
        shooterMotor.setMode(shooterConstants.resetMode);
        shooterMotor.setMode(shooterConstants.mode);
        shooterMotor.setDirection(shooterConstants.motorDirection);
        shooterMotor.setPower(0.0);
    }

    private void initializeLocalVariablesWithConstants(){
        tbhConstants = new PollenShooterTBHControllerConstants();

        START_VELOCITY = shooterConstants.startVelocity;
        TOLERABLE_ERROR = shooterConstants.tolerableError;

        Kp = tbhConstants.velocityKp;

        Kf_a = tbhConstants.powerCurveA;
        Kf_b = tbhConstants.powerCurveB;
        Kf_c = tbhConstants.powerCurveC;
    }

    private void initializeTBHController(){

        tbhController = new TBHController(Kp, Kf_a, Kf_b, Kf_c, telemetry);
    }


    public void reset() {
        if(initialized) {
            if (!isOnTarget()) {
                this.spinToTargetVelocity(START_VELOCITY);
            } else {
                shooterMotor.setMode(shooterConstants.resetMode);
                shooterMotor.setMode(shooterConstants.mode);
                shooterMotor.setDirection(shooterConstants.motorDirection);
                shooterMotor.setZeroPowerBehavior(shooterConstants.motorZeroPowerBehavior);


                targetVelocity = 0.0;
            }
            initialized = false;
        }
    }


    /**
     * Gets the velocity of the shooter motor
     * @return returns rotations per minute
     */
    public double getCurrentVelocity() {
        return shooterMotor.getVelocity(AngleUnit.DEGREES) / 6;
    }

    public void stop() {
        spinToTargetVelocity(0.0);
    }

    public void spinToTargetVelocity(double newTargetVelocity){


        if (newTargetVelocity == 0.0 && targetVelocity != 0.0) {
            shooterMotor.setPower(0.0);
        }

        targetVelocity = newTargetVelocity;

        if (targetVelocity != 0.0) {
            update();
        }
    }

    public boolean isOnTarget(){
        currentVelocity = getCurrentVelocity();

        return (Math.abs(targetVelocity - currentVelocity) <= TOLERABLE_ERROR);
    }

    public void update(){
        if (targetVelocity == 0.0) {
            lastPower = 0.0;
            return;
        }

        currentVelocity = getCurrentVelocity();

        // Calculate motor tbhPower using TBH
        double tbhPower = tbhController.calculate(targetVelocity, currentVelocity);

        telemetry.addData("[PollenShooterController] CurrentVelocity", getCurrentVelocity());
        telemetry.addData("[PollenShooterController] TargetVelocity", targetVelocity);


        //Apply power to the motor if this is the first loop
        //Or if it's substantially different from what the motor is currently running at.
        //Otherwise, save time by ignoring small changes in power.
        if ((Math.abs(tbhPower - lastPower) >= 0.008)) {
            // Apply tbhPower to motor
            shooterMotor.setPower(tbhPower);
            lastPower = tbhPower;
        }
        telemetry.addData("[PollenNectarShooterController] SentPower:", tbhPower);

    }
}

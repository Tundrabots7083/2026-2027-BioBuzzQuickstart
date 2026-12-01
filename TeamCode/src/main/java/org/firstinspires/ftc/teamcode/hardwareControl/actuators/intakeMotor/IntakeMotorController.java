package org.firstinspires.ftc.teamcode.hardwareControl.actuators.intakeMotor;


import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.MotorConfigurationType;


import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.hardwareConfig.actuators.intakeMotor.IntakeMotorConstants;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.common.TBHController;


public class IntakeMotorController {

    private DcMotorEx intakeMotor;

    private IntakeMotorConstants intakeMotorConstants;

    private double TOLERABLE_ERROR;
    private double IDLE_RPM;
    private double INTAKE_RPM;
    private double REJECT_RPM;
    private double targetVelocity;
    private double lastPower = 0.0;

    // --- Effort-based stuck detection ---
    private boolean isStuck = false;

    private double STUCK_CURRENT;  // amps of large effort
    private long STUCK_TIME_MS;

    private long effortStartTime = -1;

    // --- Unstick ---
    private long UNSTICK_DURATION_MS;
    private double UNSTICK_REVERSE_POWER;
    private boolean AUTO_UNSTICK; //report the jam, but dont reverse

    private boolean unsticking = false;
    private long unstickStartTime = -1;



    /**
     * velocity gain
     */
    private double Kp; // TBH step
    private double Kf_a, Kf_b, Kf_c; // power curve: a + b*RPM + c*RPM^2

    private TBHController velocityController;
    private boolean initialized = false;

    private static final IntakeMotorController INSTANCE = new IntakeMotorController();
    private Telemetry telemetry;

    private IntakeMotorController() {}

    public static IntakeMotorController getInstance() {
        return INSTANCE;
    }


    public void initialize(HardwareMap hardwareMap, Telemetry telemetry) {
        if (initialized) return;

        setupConstants();
        this.telemetry = telemetry;

        initializeMotor(hardwareMap);
        initializeConstants();
        initializeVelControl();

        initialized = true;
    }

    private void setupConstants() {
        intakeMotorConstants = new IntakeMotorConstants();
    }
    
    private void initializeMotor(HardwareMap hardwareMap) {
        intakeMotor = hardwareMap.get(DcMotorEx.class, intakeMotorConstants.motorName);

        MotorConfigurationType type = intakeMotor.getMotorType().clone();
        type.setTicksPerRev(intakeMotorConstants.ticksPerRev);
        type.setGearing(intakeMotorConstants.gearing);
        type.setAchieveableMaxRPMFraction(intakeMotorConstants.achievableMaxRPMFraction);

        intakeMotor.setMotorType(type);
        intakeMotor.setMode(intakeMotorConstants.resetMode);
        intakeMotor.setMode(intakeMotorConstants.mode);
        intakeMotor.setDirection(intakeMotorConstants.motorDirection);
        intakeMotor.setZeroPowerBehavior(intakeMotorConstants.zeroPowerBehavior);
    }

    private void initializeConstants() {

        TOLERABLE_ERROR = intakeMotorConstants.tolerableError;
        Kp = intakeMotorConstants.velocityKp;
        Kf_a = intakeMotorConstants.Kf_a;
        Kf_b = intakeMotorConstants.Kf_b;
        Kf_c = intakeMotorConstants.Kf_c;
        IDLE_RPM = intakeMotorConstants.idleRPM;
        INTAKE_RPM = intakeMotorConstants.intakeRPM;
        REJECT_RPM = intakeMotorConstants.rejectRPM;
        STUCK_CURRENT = intakeMotorConstants.stuckCurrentAmps;
        STUCK_TIME_MS = intakeMotorConstants.stuckTimeMs;
        UNSTICK_DURATION_MS = intakeMotorConstants.unstickDurationMs;
        UNSTICK_REVERSE_POWER = intakeMotorConstants.unstickReversePower;
        AUTO_UNSTICK = intakeMotorConstants.autoUnstick;
    }

    private void initializeVelControl() {
        velocityController = new TBHController(Kp, Kf_a, Kf_b, Kf_c, telemetry);
    }

    /** RPM */
    public double getCurrentVelocity() {

        return intakeMotor.getVelocity(AngleUnit.DEGREES) / 6.0;
    }

    public double getTargetVelocity() {

        return targetVelocity;
    }

    public void spinToTargetVelocity(double newTargetVelocity) {
        if (newTargetVelocity != targetVelocity) {
            velocityController.reset();
            targetVelocity = newTargetVelocity;
        }

        update();
    }

    public void spinIdle(){
        spinToTargetVelocity(IDLE_RPM);
    }

    public void spinIntake(){
        spinToTargetVelocity(INTAKE_RPM);
    }

    public void spinReject(){
        spinToTargetVelocity(REJECT_RPM);
    }

    public boolean isOnTarget() {
        return Math.abs(targetVelocity - getCurrentVelocity()) <= TOLERABLE_ERROR;
    }

    public void reset() {
        if (!initialized) return;

        velocityController.reset();
        intakeMotor.setMode(intakeMotorConstants.resetMode);
        intakeMotor.setMode(intakeMotorConstants.mode);
        intakeMotor.setDirection(intakeMotorConstants.motorDirection);
        intakeMotor.setZeroPowerBehavior(intakeMotorConstants.zeroPowerBehavior);

        initialized = false;
    }

    public boolean isStuck() {

        return isStuck;
    }

    public boolean isUnsticking() {

        return unsticking;
    }

    public void stop() {
        spinToTargetVelocity(0.0);
        intakeMotor.setPower(0.0);
        lastPower = 0.0; // new - matches what the motor really has
    }

    public void clearStuck() {
        isStuck = false;
        effortStartTime = -1;
    }

    private void detectStuck(double current) {
        if (Math.abs(targetVelocity) < 10) {
            clearStuck();
            return;
        }

        boolean highEffort =
                Math.abs(current) > STUCK_CURRENT;

        if (highEffort) {
            if (effortStartTime < 0) {
                effortStartTime = System.currentTimeMillis();
            } else if (System.currentTimeMillis() - effortStartTime > STUCK_TIME_MS) {
                isStuck = true;
            }
        } else {
            clearStuck();
        }
    }

    private void startUnstick() {
        unsticking = true;
        unstickStartTime = System.currentTimeMillis();
        velocityController.reset();
        intakeMotor.setPower(UNSTICK_REVERSE_POWER);
        lastPower = UNSTICK_REVERSE_POWER; //new - so next power always sent, again.
    }


    public void update() {

        if (unsticking) {
            telemetry.addData("Intake Unsticking", true);
            if (System.currentTimeMillis() - unstickStartTime >= UNSTICK_DURATION_MS) {
                unsticking = false;
                clearStuck();
                velocityController.reset();
            } else {
                return; // hold reverse pulse
            }
        }

        // Stopped: send 0 and skip TBH (same as the shooters). Otherwise TBH's
        // "far from target = full power" rule would run the motor full reverse.
        if (targetVelocity == 0.0) {
            if (lastPower != 0.0) {
                intakeMotor.setPower(0.0);
                lastPower = 0.0;
            }
            return;
        }

        double currentVelocity = getCurrentVelocity();

        // Reverse speeds (reject): the power curve was measured going forward, so
        // run TBH on the mirrored (positive) numbers and flip the power it gives back.
        double direction = (targetVelocity < 0) ? -1.0 : 1.0;
        double power = direction * velocityController.calculate(direction * targetVelocity, direction * currentVelocity);


        double intakeCurrent = intakeMotor.getCurrent(CurrentUnit.AMPS);

        if (Math.abs(lastPower - power) > 0.02) {
            intakeMotor.setPower(power);
            lastPower = power;
        }

//        telemetry.addData("Intake Target RPM", targetVelocity);
//        telemetry.addData("Intake Current RPM", currentVelocity);
//        telemetry.addData("Intake Power", power);
//        telemetry.addData("Intake Current", intakeCurrent);


        detectStuck(intakeCurrent);

        if (isStuck && !unsticking && AUTO_UNSTICK) {
            startUnstick();
        }
    }
}


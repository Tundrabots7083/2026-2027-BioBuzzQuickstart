package org.firstinspires.ftc.teamcode.hardwareControl.actuators.driveTrain;

import static com.bylazar.panels.Panels.stop;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.hardwareConfig.actuators.driveTrain.DriveTrainConstants;
/**
 * ============================================================
 *  DRIVETRAIN: controller (plain mecanum, no Pedro yet)
 * ============================================================
 * Bare bones for TeleOp driving: sticks -> four wheel powers.
 * Same controls and feel as last season's Pedro TeleOp drive (robot-centric,
 * brake mode, powers scaled down together so none goes past maxPower).
 *
 * The methods use Pedro's directions on purpose (forward +, LEFT +, counterclockwise +),
 * so when Pedro is added for autonomous, only this class changes: TeleOpDrive,
 * RunDrivetrain and the trees stay the same.
 */
public class DriveTrainController {
    private DcMotorEx frontLeft, frontRight, backLeft, backRight;
    private DriveTrainConstants constants;
    private Telemetry telemetry;
    // The powers asked for by manualDrive(); sent to the motors in update()
    private double flPower = 0, frPower = 0, blPower = 0, brPower = 0;

    private boolean initialized = false;
    // Singleton: one drivetrain controller for the whole program
    private static final DriveTrainController INSTANCE = new DriveTrainController();

    private DriveTrainController() {}

    public static DriveTrainController getInstance() {
        return INSTANCE;
    }
        public void initialize(HardwareMap hardwareMap, Telemetry telemetry) {
            if (initialized) return;
            this.telemetry = telemetry;
            constants = new DriveTrainConstants();

            frontLeft = setupMotor(hardwareMap, constants.frontLeftName, constants.frontLeftDirection);
            frontRight = setupMotor(hardwareMap, constants.frontRightName, constants.frontRightDirection);
            backLeft = setupMotor(hardwareMap, constants.backLeftName, constants.backLeftDirection);
            backRight = setupMotor(hardwareMap, constants.backRightName, constants.backRightDirection);

            initialized = true;
        }
        private DcMotorEx setupMotor(HardwareMap hardwareMap, String name, com.qualcomm.robotcore.hardware.DcMotorSimple.Direction direction)
            {
                DcMotorEx motor = hardwareMap.get(DcMotorEx.class, name);
                motor.setDirection(direction);
                motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                motor.setZeroPowerBehavior(constants.zeroPowerBehavior);
                motor.setPower(0.0);
                return motor;
            }

    public void reset() {
        if (!initialized) return;
        stop();
        initialized = false;
    }
    /* Ask for a drive: forward +, lateral (LEFT) +, turn (counterclockwise) +. Each about -1 to 1.
            * If any wheel would go past maxPower, all four are scaled down together,
     * so the robot keeps going the direction you pushed.
     * It only stores the request: the motors change at the next update().
            */
    public void manualDrive(double forward, double lateral, double turn) {
        double strafeRight = -lateral;    // the mixing below uses "right +"
        double turnClockwise = -turn;

        double fl = forward + strafeRight + turnClockwise;
        double bl = forward - strafeRight + turnClockwise;
        double fr = forward - strafeRight - turnClockwise;
        double br = forward + strafeRight - turnClockwise;

        double biggest = Math.max(Math.max(Math.abs(fl), Math.abs(bl)), Math.max(Math.abs(fr), Math.abs(br)));
        double scale = (biggest > 1.0) ? constants.maxPower / biggest : constants.maxPower;

        flPower = fl * scale;
        blPower = bl * scale;
        frPower = fr * scale;
        brPower = br * scale;
    }
    public void update() {
        frontLeft.setPower(flPower);
        frontRight.setPower(frPower);
        backLeft.setPower(blPower);
        backRight.setPower(brPower);
    }
    public void stop() {
        flPower = frPower = blPower = brPower = 0;
        update();
    }
    public void showPowers() {
        telemetry.addData("Wheels FL / FR", "%.2f / %.2f", flPower, frPower);
        telemetry.addData("Wheels BL / BR", "%.2f / %.2f", blPower, brPower);
    }
}

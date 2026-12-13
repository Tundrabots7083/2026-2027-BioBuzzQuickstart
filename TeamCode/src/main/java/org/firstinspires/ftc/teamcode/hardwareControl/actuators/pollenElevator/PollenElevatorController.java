package org.firstinspires.ftc.teamcode.hardwareControl.actuators.pollenElevator;



import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenElevator.PollenElevatorConstants;

/**
 * Pollen elevator: the servo that tilts the shot up and down.
 *
 * You ask for an ANGLE (degrees above flat). The controller turns it into a servo
 * position with a straight line through two measured points:
 *   (lowestAngle  -> lowestPosition)
 *   (highestAngle -> highestPosition)
 * and never sends the servo past either end.
 */
public class PollenElevatorController {

    private ServoImplEx elevatorServo;

    private PollenElevatorConstants elevatorConstants;
    private Telemetry telemetry;

    // From the constants
    private double LOWEST_POSITION;
    private double HIGHEST_POSITION;
    private double LOWEST_ANGLE;
    private double HIGHEST_ANGLE;
    private double RESET_ANGLE;

    // Where it was last sent
    private double targetAngle = 0.0;
    private double targetPosition = 0.0;

    private boolean initialized = false;

    // Singleton instance
    private static final PollenElevatorController INSTANCE = new PollenElevatorController();


    private PollenElevatorController() {}

    public static PollenElevatorController getInstance() {
        return INSTANCE;
    }


    public void initialize(HardwareMap hardwareMap, Telemetry telemetry) {
        if (initialized) return;

        this.telemetry = telemetry;
        setupConstants();
        initializeServo(hardwareMap);
        initialized = true;
    }

    private void setupConstants() {
        elevatorConstants = new PollenElevatorConstants();

        LOWEST_POSITION = elevatorConstants.lowestPosition;
        HIGHEST_POSITION = elevatorConstants.highestPosition;
        LOWEST_ANGLE = elevatorConstants.lowestAngle;
        HIGHEST_ANGLE = elevatorConstants.highestAngle;
        RESET_ANGLE = elevatorConstants.resetAngle;
    }

    private void initializeServo(HardwareMap hardwareMap) {
        elevatorServo = hardwareMap.get(ServoImplEx.class, elevatorConstants.name);
        elevatorServo.setPwmRange(new PwmControl.PwmRange(500, 2500)); // goBILDA dual-mode servo, ~300 degrees
    }

    public void setTargetAngle(double angleDegrees) {
        double minAngle = Math.min(LOWEST_ANGLE, HIGHEST_ANGLE);
        double maxAngle = Math.max(LOWEST_ANGLE, HIGHEST_ANGLE);
        targetAngle = Range.clip(angleDegrees, minAngle, maxAngle);

        // Straight line through the two measured points
        double fraction = (targetAngle - LOWEST_ANGLE) / (HIGHEST_ANGLE - LOWEST_ANGLE);
        sendPosition(LOWEST_POSITION + fraction * (HIGHEST_POSITION - LOWEST_POSITION));

        telemetry.addData("[PollenElevatorController] Target angle", targetAngle);
    }

    /** Send a raw servo position (0 to 1), kept between lowestPosition and highestPosition. For testing. */
    public void setTargetPosition(double position) {
        sendPosition(position);
        targetAngle = LOWEST_ANGLE + (targetPosition - LOWEST_POSITION)
                / (HIGHEST_POSITION - LOWEST_POSITION) * (HIGHEST_ANGLE - LOWEST_ANGLE);
    }
    private void sendPosition(double position) {
        double minPosition = Math.min(LOWEST_POSITION, HIGHEST_POSITION);
        double maxPosition = Math.max(LOWEST_POSITION, HIGHEST_POSITION);
        targetPosition = Range.clip(position, minPosition, maxPosition);
        elevatorServo.setPosition(targetPosition);
    }

    public double getTargetAngle() {
        return targetAngle;
    }

    public double getTargetPosition() {
        return targetPosition;
    }

    /** Go to the reset angle and forget the hardware (start of an OpMode). */
    public void reset() {
        if (!initialized) return;
        setTargetAngle(RESET_ANGLE);
        initialized = false;
    }
}


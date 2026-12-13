package org.firstinspires.ftc.teamcode.OpModes.tests;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenElevator.PollenElevatorConstants;
import org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenShooter.PollenShooterConstants;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.pollenShooter.PollenShooterController;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  TEST: POLLEN SHOT  (find what scores from each distance)
 * ============================================================
 * Everything is set from PANELS on the laptop (http://192.168.43.1:8001):
 *   shooterPower       flywheel power, 0 to 1 (0 = stopped)
 *   useRPM / targetRPM true = hold targetRPM with take back half instead of a fixed power
 *   elevatorPosition   elevator servo position, 0 to 1
 *   elevatorMin / Max  safety limits for the elevator (tighten once you know its ends)
 *
 * Gamepad 1 records each shot:  A = made it,  B = missed.
 * The last shots are listed on the screen: photograph it before you stop.
 *
 * KEEP HANDS OUT OF THE WHEELS.
 */
@Configurable
@TeleOp(name = "Test Pollen Shot", group = "test")
public class TestPollenShotOpMode extends LinearOpMode {

    // ---------- Panels settings ----------
    public static double shooterPower = 0.0;
    public static boolean useRPM = false;
    public static double targetRPM = 3000;
    public static double elevatorPosition = 0.50;
    public static double elevatorMin = 0.0;
    public static double elevatorMax = 1.0;

    static final int SHOTS_SHOWN = 12;

    @Override
    public void runOpMode() {
        // ---------- INIT ----------
        JoinedTelemetry joinedTelemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);

        List<LynxModule> hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        // Shooter: the controller sets up the motor; POWER mode uses the same motor directly
        PollenShooterController shooter = PollenShooterController.getInstance();
        shooter.reset();
        shooter.initialize(hardwareMap, joinedTelemetry);
        DcMotorEx shooterMotor = hardwareMap.get(DcMotorEx.class, new PollenShooterConstants().motorName);

        // Elevator servo, driven directly by position
        ServoImplEx elevator = hardwareMap.get(ServoImplEx.class, new PollenElevatorConstants().name);
        elevator.setPwmRange(new PwmControl.PwmRange(500, 2500));

        joinedTelemetry.addLine("Ready. Open Panels at 192.168.43.1:8001, then press Start.");
        joinedTelemetry.addLine("The elevator moves to elevatorPosition at Start.");
        joinedTelemetry.update();

        waitForStart();

        // ---------- STATE ----------
        boolean lastUseRPM = useRPM;
        double lastElevatorSent = -1;
        boolean lastA = false, lastB = false;
        List<String> shots = new ArrayList<>();
        int shotNumber = 0;

        // ---------- RUN ----------
        while (opModeIsActive()) {
            for (LynxModule hub : hubs) {
                hub.clearBulkCache();
            }

            // ===== Shooter =====
            if (useRPM != lastUseRPM) {          // switched modes: stop first
                shooter.stop();
                shooterMotor.setPower(0.0);
                lastUseRPM = useRPM;
            }
            if (useRPM) {
                if (targetRPM > 0) {
                    shooter.spinToTargetVelocity(targetRPM);
                } else {
                    shooter.stop();
                }
            } else {
                shooterMotor.setPower(Range.clip(shooterPower, 0.0, 1.0));
            }
            double rpm = shooter.getCurrentVelocity();

            // ===== Elevator =====
            double elevatorTarget = Range.clip(elevatorPosition, elevatorMin, elevatorMax);
            if (elevatorTarget != lastElevatorSent) {
                elevator.setPosition(elevatorTarget);
                lastElevatorSent = elevatorTarget;
            }

            // ===== Record shots (A = made, B = missed) =====
            boolean aPressed = gamepad1.a && !lastA;
            boolean bPressed = gamepad1.b && !lastB;
            lastA = gamepad1.a;
            lastB = gamepad1.b;
            if (aPressed || bPressed) {
                shotNumber++;
                String setting = useRPM ? String.format("%.0f rpm", targetRPM) : String.format("%.2f pwr", shooterPower);
                shots.add(String.format("#%d  %s (%.0f) | elev %.3f | %s",
                        shotNumber, setting, rpm, elevatorTarget, aPressed ? "MADE" : "missed"));
                if (shots.size() > SHOTS_SHOWN) shots.remove(0);
            }

            // ===== Telemetry =====
            joinedTelemetry.addData("Mode", useRPM ? "RPM (take back half)" : "POWER");
            joinedTelemetry.addData("Setting", useRPM ? String.format("%.0f rpm", targetRPM) : String.format("%.2f power", shooterPower));
            joinedTelemetry.addData("Current RPM", "%.0f", rpm);
            joinedTelemetry.addData("Elevator position", "%.3f%s", elevatorTarget,
                    elevatorTarget != elevatorPosition ? "  (held at a limit)" : "");
            joinedTelemetry.addLine("--- shots: A = made, B = missed ---");
            for (String line : shots) {
                joinedTelemetry.addLine(line);
            }
            joinedTelemetry.update();
        }

        // ---------- END ----------
        shooterMotor.setPower(0.0);
        shooter.stop();
    }
}

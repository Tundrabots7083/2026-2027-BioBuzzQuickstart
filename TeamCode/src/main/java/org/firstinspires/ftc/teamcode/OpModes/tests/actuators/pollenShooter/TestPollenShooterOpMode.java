package org.firstinspires.ftc.teamcode.OpModes.tests.actuators.pollenShooter;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;

import org.firstinspires.ftc.teamcode.hardwareControl.actuators.pollenShooter.PollenShooterController;

import java.util.List;

@Configurable
@TeleOp(name = "Test Pollen Shooter", group = "test")
public class TestPollenShooterOpMode extends LinearOpMode {

    public static double velocityTargetPosition = 50;
    PollenShooterController shooterController;
    private Servo linearServo;

    public static double elevationPosition = 0;




    private long lastTime = System.nanoTime();

    JoinedTelemetry joinedTelemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());

    private long count = 0;

    // All lynx module hubs
    public List<LynxModule> allHubs;


    @Override
    public void runOpMode() {

        // Enable bulk reads. This is almost always the "correct" answer, and can speed up loop
        // times. We will be managing the bulk read caches manually, which requires each OpMode
        // to clear the cache at the start of each loop.
        allHubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : allHubs) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }

        joinedTelemetry.addData("TestPollenShooterOpMode", "runOpMode started");
        joinedTelemetry.update();
        waitForStart();

        /// Shooter
        this.shooterController = PollenShooterController.getInstance();

        this.shooterController.reset();
        this.shooterController.initialize(hardwareMap, joinedTelemetry);

        linearServo = hardwareMap.get(Servo.class, "ElevationServo");
        linearServo.setPosition(elevationPosition);
        /// End Shooter

        while (opModeIsActive()) {
            shooterController.spinToTargetVelocity(velocityTargetPosition);
            linearServo.setPosition(elevationPosition);

            long currentTime = System.nanoTime();
            double loopTimeMs = (currentTime - lastTime) / 1e6;
            lastTime = currentTime;

//            joinedTelemetry.addData("Loop Time (ms)", loopTimeMs);

            count++;
            joinedTelemetry.update();

            // Clear the bulk cache for each Lynx module hub. This must be performed once per loop
            // as the bulk read caches are being handled manually.
            for (LynxModule hub : allHubs) {
                hub.clearBulkCache();
            }
        }
    }

}


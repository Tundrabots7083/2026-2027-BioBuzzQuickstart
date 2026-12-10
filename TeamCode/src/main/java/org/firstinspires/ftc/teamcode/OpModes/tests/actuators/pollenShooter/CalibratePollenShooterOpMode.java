package org.firstinspires.ftc.teamcode.OpModes.tests.actuators.pollenShooter;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.MotorConfigurationType;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.hardwareConfig.actuators.pollenShooter.PollenShooterConstants;
import org.firstinspires.ftc.teamcode.utils.CsvLogger;

import java.util.List;

@Configurable
@Autonomous(name = "Calibrate Pollen Shooter", group = "test")
public class CalibratePollenShooterOpMode extends LinearOpMode {

    public static double currentPower = 0.0;

    private DcMotorEx shooterMotor;
    private double previousVelocity=0.0;


    PollenShooterConstants shooterConstants;

    JoinedTelemetry joinedTelemetry = new JoinedTelemetry(telemetry, PanelsTelemetry.INSTANCE.getFtcTelemetry());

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

        setupConstants();
        initializeMotor(hardwareMap);

        CsvLogger logger = new CsvLogger("shooter_", "velocity", "power");


        joinedTelemetry.addData("TestPollenShooterOpMode", "runOpMode started");
        joinedTelemetry.update();

        waitForStart();

        try {
            while (opModeIsActive()) {

                shooterMotor.setPower(currentPower);
                double currentVelocity = getCurrentVelocity();

                //log only if the current velocity has increased by at least 250
                if(currentVelocity >= previousVelocity + 250) {
                    logger.log(currentVelocity, currentPower);

                    previousVelocity = currentVelocity;
                }
                joinedTelemetry.addData("[PollenShooterCalibration] CurrentVelocity", currentVelocity);
                joinedTelemetry.addData("[PollenShooterCalibration] CurrentPower", currentPower);
                joinedTelemetry.addData("TestPollenShooterOpMode log file path", logger.getFilePath());

                joinedTelemetry.update();

                // Clear the bulk cache for each Lynx module hub. This must be performed once per loop
                // as the bulk read caches are being handled manually.
                for (LynxModule hub : allHubs) {
                    hub.clearBulkCache();
                }
            }
        } finally {
            logger.close();
        }
    }

    /**
     * Gets the velocity of the shooter motor
     * @return returns rotations per minute
     */
    public double getCurrentVelocity() {
        return shooterMotor.getVelocity(AngleUnit.DEGREES) / 6;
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

}


package org.firstinspires.ftc.teamcode.hardwareControl.actuators.driveTrain;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedro.Constants;

/**
 * ============================================================
 *  AUTO DRIVETRAIN: controller (Pedro, autonomous only)
 * ============================================================
 * Drives the paths in REDFieldPoses and BLUEFieldPoses.
 * TeleOp does NOT use this. It keeps its own DriveTrainController.
 *
 * Both classes use the same four motors, so an OpMode must set up only ONE of them:
 *   auto OpModes    AutoDriveTrainController  (motor names in pedro/Constants)
 *   TeleOp OpModes  DriveTrainController      (motor names in DriveTrainConstants)
 *
 * update() must run every tick. It reads the Pinpoint, so the robot knows where it is,
 * then moves the motors.
 */
public class AutoDriveTrainController {
    private Follower follower;
    private Telemetry telemetry;
    private boolean initialized = false;

    // Singleton: one auto drivetrain controller for the whole program
    private static final AutoDriveTrainController INSTANCE = new AutoDriveTrainController();

    private AutoDriveTrainController() {}

    public static AutoDriveTrainController getInstance() {
        return INSTANCE;
    }

    /**
     * Sets up the motors and the Pinpoint, and tells Pedro where the robot starts.
     * Keep the robot STILL: the Pinpoint calibrates here.
     */
    public void initialize(HardwareMap hardwareMap, Telemetry telemetry, Pose startPose) {
        if (initialized) return;
        this.telemetry = telemetry;
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        initialized = true;
    }

    /** Stops, and forgets the last OpMode's hardware. */
    public void reset() {
        if (!initialized) return;
        stop();
        follower = null;
        initialized = false;
    }

    /** Every tick: read the position, then drive. */
    public void update() {
        follower.update();
    }

    /** Stop the wheels now. */
    public void stop() {
        follower.stop();
        follower.drivetrain.stop();
    }

    /**
     * Start driving a path. It only STARTS it: update() does the driving, and isBusy()
     * says when it's finished. At the end, the robot holds its spot.
     * Returns false, and doesn't move, if Foresight isn't tuned yet.
     */
    public boolean followPath(Path path) {
        if (follower.algorithm() == null) {
            telemetry.addLine("Can't follow a path: Foresight isn't tuned (see pedro/Constants)");
            return false;
        }
        follower.follow(path);
        return true;
    }

    /** true while the robot is still driving a path or settling at the end of it. */
    public boolean isBusy() {
        return follower.isBusy();
    }

    /** Where Pedro thinks the robot is right now. */
    public Pose getPosition() {
        return follower.pose();
    }

    /** Correct the position, for example when the Limelight sees a tag. */
    public void setPosition(Pose pose) {
        follower.setPose(pose);
    }

    /** Where the robot is, for the Driver Station. */
    public void showPosition() {
        Pose pose = follower.pose();
        telemetry.addData("Position", "x %.1f  y %.1f  heading %.0f",
                pose.x(), pose.y(), Math.toDegrees(pose.heading()));
    }
}


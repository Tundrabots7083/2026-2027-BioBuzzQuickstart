package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;   // these three are grey until Foresight is pasted in
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/**
 * ============================================================
 *  PEDRO PATHING SETUP: COMPETITION ROBOT (Pedro 3.0.2)
 * ============================================================
 * Three parts, tuned in this order:
 *   1. drivetrainConfig - the four drive motors        (Mecanum Tuner)
 *   2. localizerConfig  - the Pinpoint and its pods    (Pinpoint Tuner)
 *   3. foresightConfig  - how to follow a path         (Foresight Tuner)
 *
 * Nothing here is measured yet. Every line marked TUNE is a placeholder.
 * TeleOp driving needs part 1 right. Auto needs all three.
 */
public class Constants {

    /** Change to true AFTER pasting the Foresight Tuner's numbers into part 3. */
    public static final boolean FORESIGHT_TUNED = false;

    // ---------- 1. Drivetrain ----------
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        // CHECK: these must match the robot's hub configuration exactly
        c.frontLeftName.set("front_left");
        c.frontRightName.set("front_right");
        c.backLeftName.set("rear_left");
        c.backRightName.set("rear_right");
        // TUNE: the Mecanum Tuner prints this whole block. Paste its version over this one.
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    // ---------- 2. Localizer: goBILDA Pinpoint ----------
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");     // CHECK: hub configuration name
        // CHECK on the robot: the CAD shows 4-bar pods. The wrong type makes every distance wrong.
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        // TUNE: the Pinpoint Tuner. At 0 the robot still drives, but its position is off when it turns.
        c.xPodOffset.set(0.0);
        c.yPodOffset.set(0.0);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    // ---------- 3. Path following ----------
    public static ForesightConfig foresightConfig = new ForesightConfig(c -> {
        // TUNE: the Foresight Tuner prints this whole block. Paste its version over this one.
    });

    /** Builds the Follower: the part of Pedro that knows where the robot is and drives it. */
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                // Foresight crashes if its numbers are missing, so leave it out until it's tuned.
                // Driving with the sticks works without it. Following paths doesn't.
                FORESIGHT_TUNED ? new Foresight(foresightConfig) : null
        );
    }
}

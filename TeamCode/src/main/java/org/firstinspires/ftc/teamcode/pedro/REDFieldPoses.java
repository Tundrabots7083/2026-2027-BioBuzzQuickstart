package org.firstinspires.ftc.teamcode.pedro;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

/**
 * ============================================================
 *  RED FIELD POSES: every spot RED auto drives to, and the paths between them
 * ============================================================
 * Like last season, each color has its own typed-in numbers. The other set is in
 * BLUEFieldPoses. If you move a spot here, check whether BLUE needs it too.
 *
 * A Pose is (x, y, heading):
 *   x, y     inches, measured to the CENTER of the robot. (0, 0) is the field's
 *            bottom-left corner in the Pedro Visualizer. x goes right, y goes up.
 *   heading  degrees. 0 = facing right, 90 = facing up, 180 = left, 270 = down.
 *
 * RED is the left half of the field.
 *
 * Use it like this:   autoDriveTrainController.followPath(REDFieldPoses.startToCell1());
 *
 * These are DRAFT numbers. They were checked on paper, not on a real field.
 */
public class REDFieldPoses {

    // ---------- The spots ----------
    public static final Pose start       = new Pose(   8.7,   28.0, Math.toRadians(  0)); // back against the left wall. x = half the robot's length: MEASURE
    public static final Pose launchCell1 = new Pose(  54.0,   28.0, Math.toRadians( 84)); // below the hive, facing Cell 1 (the one that starts UP)
    public static final Pose garden      = new Pose(   9.5,   11.7, Math.toRadians(270)); // front facing the 4 pollen in the garden
    public static final Pose launchCell2 = new Pose(  54.0,  119.0, Math.toRadians(270)); // above the hive, facing Cell 2
    public static final Pose farFlower   = new Pose(  47.2,  127.4, Math.toRadians( 90)); // the flower on the top wall
    public static final Pose partner     = new Pose(  25.0,  113.0, Math.toRadians( 90)); // the partner's 4 preloads. A GUESS until we agree on a spot
    public static final Pose nearFlower  = new Pose(  14.1,   47.2, Math.toRadians(180)); // the flower on the left wall
    public static final Pose loadingZone = new Pose(  17.0,  106.0, Math.toRadians(180)); // partly in the loading zone: nectar pickup AND park

    // ---------- Curve points ----------
    // The robot never goes TO these. They pull a path sideways so it misses the hive.
    private static final Pose bendGardenToCell2  = new Pose(  12.0,  106.0);
    private static final Pose bendPartnerToCell1 = new Pose(  14.0,   26.0);
    private static final Pose bendCell1ToLoading = new Pose(  24.0,   26.0);

    // ---------- The 10 drives, in route order ----------
    // line  = straight.   curve = bends toward the middle point.
    // .linear(a, b) = turn smoothly from a's heading to b's heading on the way.

    public static Path startToCell1()      { return line(start, launchCell1).linear(start, launchCell1); }
    public static Path cell1ToGarden()     { return line(launchCell1, garden).linear(launchCell1, garden); }
    public static Path gardenToCell2()     { return curve(garden, bendGardenToCell2, launchCell2).linear(garden, launchCell2); }
    public static Path cell2ToFarFlower()  { return line(launchCell2, farFlower).linear(launchCell2, farFlower); }
    public static Path farFlowerToCell2()  { return line(farFlower, launchCell2).linear(farFlower, launchCell2); }
    public static Path cell2ToPartner()    { return line(launchCell2, partner).linear(launchCell2, partner); }
    public static Path partnerToCell1()    { return curve(partner, bendPartnerToCell1, launchCell1).linear(partner, launchCell1); }
    public static Path cell1ToNearFlower() { return line(launchCell1, nearFlower).linear(launchCell1, nearFlower); }
    public static Path nearFlowerToCell1() { return line(nearFlower, launchCell1).linear(nearFlower, launchCell1); }
    public static Path cell1ToLoading()    { return curve(launchCell1, bendCell1ToLoading, loadingZone).linear(launchCell1, loadingZone); }
}


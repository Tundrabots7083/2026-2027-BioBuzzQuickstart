package org.firstinspires.ftc.teamcode.pedro;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

/**
 * ============================================================
 *  BLUE FIELD POSES: every spot BLUE auto drives to, and the paths between them
 * ============================================================
 * Like last season, each color has its own typed-in numbers. The other set is in
 * REDFieldPoses. If you move a spot here, check whether RED needs it too.
 *
 * A Pose is (x, y, heading):
 *   x, y     inches, measured to the CENTER of the robot. (0, 0) is the field's
 *            bottom-left corner in the Pedro Visualizer. x goes right, y goes up.
 *   heading  degrees. 0 = facing right, 90 = facing up, 180 = left, 270 = down.
 *
 * BLUE is the right half of the field.
 * These started as the RED numbers turned 180 degrees around the middle of the field
 * (x = 141.5 - red x, y = 141.5 - red y, heading + 180). Tune them on their own.
 *
 * Use it like this:   autoDriveTrainController.followPath(BLUEFieldPoses.startToCell1());
 *
 * These are DRAFT numbers. They were checked on paper, not on a real field.
 */
public class BLUEFieldPoses {

    // ---------- The spots ----------
    public static final Pose start       = new Pose( 132.8,  113.5, Math.toRadians(180)); // back against the right wall. x = 141.5 - half the robot's length: MEASURE
    public static final Pose launchCell1 = new Pose(  87.5,  113.5, Math.toRadians(264)); // above the hive, facing Cell 1 (the one that starts UP)
    public static final Pose garden      = new Pose( 132.0,  129.8, Math.toRadians( 90)); // front facing the 4 pollen in the garden
    public static final Pose launchCell2 = new Pose(  87.5,   22.5, Math.toRadians( 90)); // below the hive, facing Cell 2
    public static final Pose farFlower   = new Pose(  94.3,   14.1, Math.toRadians(270)); // the flower on the bottom wall
    public static final Pose partner     = new Pose( 116.5,   28.5, Math.toRadians(270)); // the partner's 4 preloads. A GUESS until we agree on a spot
    public static final Pose nearFlower  = new Pose( 127.4,   94.3, Math.toRadians(  0)); // the flower on the right wall
    public static final Pose loadingZone = new Pose( 124.5,   35.5, Math.toRadians(  0)); // partly in the loading zone: nectar pickup AND park

    // ---------- Curve points ----------
    // The robot never goes TO these. They pull a path sideways so it misses the hive.
    private static final Pose bendGardenToCell2  = new Pose( 129.5,   35.5);
    private static final Pose bendPartnerToCell1 = new Pose( 127.5,  115.5);
    private static final Pose bendCell1ToLoading = new Pose( 117.5,  115.5);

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


package org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTree;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.actuators.driveTrain.RunDriveTrain;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.actuators.driveTrain.TeleOpDrive;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.sensors.Gamepad.ComputeGamepad_1_Delta;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.sensors.Gamepad.ComputeGamepad_2_Delta;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.ActionFunctions.sensors.Gamepad.ReadGamepadsSnapshot;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Action;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.BehaviorTree;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.BlackBoard;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Node;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Sequence;
import org.firstinspires.ftc.teamcode.behaviorControl.behaviorTrees.behaviorTreeComponents.general.Status;
import org.firstinspires.ftc.teamcode.hardwareControl.actuators.driveTrain.DriveTrainController;

import java.util.Arrays;

/**
 * ============================================================
 *  DRIVETRAIN TEST TREE
 * ============================================================
 * Every tick, in order:
 *   1. ReadGamepadsSnapshot    - freeze both gamepads for this tick
 *   2. ComputeGamepad_1_Delta  - what was just pressed on gamepad 1
 *   3. ComputeGamepad_2_Delta  - ...and on gamepad 2 (slow-mode toggle)
 *   4. TeleOpDrive             - sticks -> the four wheel powers
 *   5. RunDriveTrain           - send them to the motors
 * Every step answers SUCCESS, so it runs until Stop.
 */
public class DriveTrainTestBehaviorTree {
    private BehaviorTree tree;
    private Node root;
    private BlackBoard blackBoard;
    protected Telemetry telemetry;
    protected HardwareMap hardwareMap;
    protected LinearOpMode opMode;

    protected DriveTrainController driveTrainController;

    public DriveTrainTestBehaviorTree(LinearOpMode opMode, Telemetry telemetry) {
        this.hardwareMap = opMode.hardwareMap;
        this.telemetry = telemetry;
        this.opMode = opMode;

        Init();
    }

    private void Init() {
        BlackBoard.getInstance(telemetry).reset();
        this.blackBoard = BlackBoard.getInstance(telemetry);

        // Get the controller, forget the last OpMode's hardware, set up the four motors.
        // (Crashes here if a drive motor name isn't in the hub config.)
        this.driveTrainController = DriveTrainController.getInstance();
        this.driveTrainController.reset();
        this.driveTrainController.initialize(hardwareMap, telemetry);

        telemetry.clearAll();

        this.root = new Sequence(
                Arrays.asList(
                        new Action(new ReadGamepadsSnapshot(telemetry, opMode), telemetry),
                        new Action(new ComputeGamepad_1_Delta(), telemetry),
                        new Action(new ComputeGamepad_2_Delta(), telemetry),
                        new Action(new TeleOpDrive(telemetry, driveTrainController), telemetry),
                        new Action(new RunDriveTrain(telemetry, driveTrainController), telemetry)
                ), telemetry);

        this.tree = new BehaviorTree(root, blackBoard);
    }

    public Status tick() {
        for (LynxModule hub : hardwareMap.getAll(LynxModule.class)) {
            hub.clearBulkCache();
        }

        Status result = tree.tick();

        // The four wheel powers this tick (full stick forward = all four at 1.00)
        driveTrainController.showPowers();
        return result;
    }

    public void stopDrive() {
        driveTrainController.stop();
    }
}


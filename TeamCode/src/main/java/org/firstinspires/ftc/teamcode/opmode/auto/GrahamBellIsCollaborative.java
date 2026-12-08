package org.firstinspires.ftc.teamcode.opmode.auto;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.mechanism.Robot;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;
import org.firstinspires.ftc.teamcode.mechanism.Vision;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.concurrent.TimeUnit;

// main idea: https://www.instagram.com/reels/Dgkv_BQgmqa/
// waits for hive to be available to score -> score preloaded -> pickup from flower -> score those -> park
// theoretical minimum 2 tip + park ?
@Autonomous(name = "Alexander Graham Bell's Collaborative Auto")
public class GrahamBellIsCollaborative extends OpMode {
    enum AutoState {
        BEGIN,
        WAIT_UNTIL_HIVE_AVAILABLE,
        MOVE_TO_SCORE,
        BEGIN_SCORING,
        EXTEND_FLOWERMABOB,
        MOVE_TO_FLOWER,
        PICKUP_FROM_FLOWER,
        RETRACT_FLOWERMABOB,
        MOVE_TO_END,
        EXIT_OPMODE
    }
    AutoState state;

    PoseFactory p;
    Robot robot;
    Pose start;
    Pose scorePose;
    Pose spikeMark;
    Pose spikeMarkPickup;
    Pose loadingZone;
    Path toFlower() {
        return Paths
                .curve(robot.currentPose(),
                        p.of(55, 116, 0),
                        spikeMark)
                .linear(robot.currentPose(), spikeMark);
    }
    Path pickupFromFlower() {
        return Paths
                .line(robot.currentPose(), spikeMarkPickup)
                .linear(robot.currentPose(), spikeMarkPickup)
                .with(
                    Constants.foresightConfig.maxPathSpeed.at(0.75) // slow it down to pickup
                );
    }
    Path toScorePostFlower() {
        return Paths
                .curve(robot.currentPose(), p.of(55, 116, 0), scorePose)
                .linear(robot.currentPose(), scorePose);
    }
    Path finalScoreToLoadingZone() {
        return Paths
                .curve(robot.currentPose(), new Pose(56, 108,270), loadingZone)
                .linear(robot.currentPose(), loadingZone);
    }
    boolean intookFlower = false;
    boolean flywheelReadyToShoot = false;
    boolean DEBUG_MODE = true;
    Timer scoreTimer = new Timer();
    Timer stateTimer = new Timer();

    TelemetryManager telemetryM;

    @Override
    public void init() {
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        state = AutoState.WAIT_UNTIL_HIVE_AVAILABLE;
        p = PoseFactory.degrees();
        robot = new Robot(hardwareMap);

        flywheelReadyToShoot = false;
        intookFlower = false;

        start =  p.of(59,133,180); // pods of robot is y = 11.5, x = 1 if at corner (0,0)

        scorePose = p.of(59,133,180); // WITH THE TURRET FACING -90

        spikeMark = p.of(47, 129, 90);
        spikeMarkPickup = p.of(47, 130, 90);

        loadingZone = p.of(10, 119, 180);

        robot.follower().setPose(start);
        robot.follower().update();
//        robot.turret().setAngle(-90)
        // TODO: PUT THIS BACK ON THE ROBOT COLTON
        telemetryM.update(telemetry);
    }
    Timer shootCycleTimer = new Timer();
    public void fsmRoutine() {
        switch(state) {
            case WAIT_UNTIL_HIVE_AVAILABLE:
                robot.hood().setupPollen();
                robot.shooter().setVelocity(
                        (double) Shooter.TESTING_SHOOTER_VELO / 2
                ); // Just rev the fryers and get ready
                // Reason I did this is just to be sure we can spin up faster than not,
                // because our shoot time is still kinda long if we want 4

                //TODO: PUT VISION BACK IN ROBOT CLASS WHEN LIMELIGHT GETS PLUGGED BACK IN
//                if(robot.vision().getHiveState() == Vision.HiveTipState.UPWARDS) {
//                    setState(AutoState.MOVE_TO_SCORE);
//                }
                // TODO: Should be replaced, but this will just wait while we don't have the vision/ll plugged in
                if(stateTimer.get(TimeUnit.MILLISECONDS) >= 18000) {
                    setState(AutoState.MOVE_TO_SCORE);
                }
                break;
            case MOVE_TO_SCORE:
                if(!robot.follower().isBusy()) {
                    shootCycleTimer.reset();
                    setState(AutoState.BEGIN_SCORING);
                }
                break;
            case BEGIN_SCORING:
                if(!flywheelReadyToShoot) {
                    flywheelReadyToShoot = true;
                    scoreTimer.reset();
                }
                if(stateTimer.get(TimeUnit.MILLISECONDS) >= 2500) {
                    long cycleTime = (long) shootCycleTimer.get(TimeUnit.MILLISECONDS) % 550;
                    robot.shooter().setVelocity(Shooter.TESTING_SHOOTER_VELO+20);
                    if (cycleTime <= 500){
                        robot.intake().intake();
                        robot.transfer().transfer();
                    } else {
                        robot.intake().outtake();
                        robot.transfer().outtake();
                    }
                } else if(robot.shooter().flywheelAtTargetVelocity()) {
                    robot.intake().intake();
                    robot.transfer().transfer();
                } else {
                    robot.intake().stop();
                    robot.transfer().stop();
                }
                if(flywheelReadyToShoot && scoreTimer.get(TimeUnit.MILLISECONDS) >= robot.hood().getCompression().getTimeToScore() * 4) {
                    // If we've scored (3 pollen, estimated score time)
                    robot.transfer().stop();
                    robot.shooter().stop();
                    flywheelReadyToShoot = false;
                    if(intookFlower) {
                        robot.follower().follow(finalScoreToLoadingZone());
                        setState(AutoState.RETRACT_FLOWERMABOB);
                    } else {
                        robot.follower().follow(toFlower());
                        setState(AutoState.EXTEND_FLOWERMABOB);
                    }
                }
                break;
            case EXTEND_FLOWERMABOB:
//                robot.flowermabob().extend();
                // TODO: PUT FLOWERMABOB ON ROBOT COLTON
                setState(AutoState.MOVE_TO_FLOWER);
                break;
            case MOVE_TO_FLOWER:
                robot.intake().outtake();
                if(!robot.follower().isBusy()) {
                    robot.follower().follow(pickupFromFlower());
                    setState(AutoState.PICKUP_FROM_FLOWER);
                }
                break;
            case PICKUP_FROM_FLOWER:
                robot.intake().intake();
                if(!robot.follower().isBusy() && stateTimer.get(TimeUnit.MILLISECONDS) >= 1500) {
                    robot.follower().follow(toScorePostFlower());
                    intookFlower = true;
                    setState(AutoState.MOVE_TO_SCORE);
                }
                break;
            case RETRACT_FLOWERMABOB:
//                robot.flowermabob().retract();
                // TODO: PUT FLOWERMABOB ON ROBOT COLTON
                setState(AutoState.MOVE_TO_END);
                break;
            case MOVE_TO_END:
                // Final cleanup
                robot.intake().stop();
                robot.shooter().stop();
                robot.transfer().stop();
                if(!robot.follower().isBusy()) {
                    setState(AutoState.EXIT_OPMODE);
                }
                break;
            case EXIT_OPMODE:
                // Final final cleanup
                requestOpModeStop();
                break;
        }
    }

    void debugRoutine() {
        telemetryM.addData("State", state.name());
        telemetryM.addData("Time in current state", stateTimer.get(TimeUnit.MILLISECONDS));
        telemetryM.addData("Score Timer", scoreTimer.get(TimeUnit.MILLISECONDS));
//        robot.showDebugInfoOn(telemetryM);
        robot.drawRobotOnPanels();

        telemetryM.update(telemetry);
        telemetry.update();
    }

    @Override
    public void loop() {
        fsmRoutine();

        robot.loop();

        if(DEBUG_MODE) debugRoutine();
        if(gamepad1.xWasPressed()) DEBUG_MODE = !DEBUG_MODE;
    }

    void setState(AutoState state) {
        this.state = state;
        stateTimer.reset();
    }
}

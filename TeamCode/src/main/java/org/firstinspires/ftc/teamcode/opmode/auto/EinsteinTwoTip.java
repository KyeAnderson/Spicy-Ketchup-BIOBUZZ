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

import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.mechanism.Robot;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.concurrent.TimeUnit;

@Autonomous(name = "Einstein's two tip auto")
public class EinsteinTwoTip extends OpMode {
    enum AutoState {
        BEGIN,
        MOVE_TO_SCORE,
        BEGIN_SCORING,
        MOVE_TO_SPIKE_MARK,
        PICKUP_FROM_SPIKE_MARK,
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
    Pose scorePostPickup;
    Pose loadingZone;
    Path startToSpikeMark() {
        return Paths
                .curve(robot.currentPose(),
                        p.of(36, 36, 0),
                        spikeMark)
                .linear(robot.currentPose(), spikeMark);
    }
    Path pickupFromSpikeMark() {
        return Paths
                .line(robot.currentPose(), spikeMarkPickup)
                .linear(robot.currentPose(), spikeMarkPickup)
                .with(
                    Constants.foresightConfig.maxPathSpeed.at(0.75) // slow it down to pickup
                );
    }
    Path spikeMarkToScore() {
        return Paths
                .curve(robot.currentPose(), new Pose(29, 116), scorePostPickup)
                .linear(robot.currentPose(), scorePostPickup);
    }
    Path startToScore() {
        return Paths
                .line(robot.currentPose(), scorePose)
                .linear(robot.currentPose(), scorePose);
    }
    Path finalScoreToLoadingZone() {
        return Paths
                .curve(robot.currentPose(), new Pose(12,62,270), loadingZone)
                .linear(robot.currentPose(), loadingZone);
    }
    boolean pickedUpSpikeMark = false;
    boolean flywheelReadyToShoot = false;
    boolean DEBUG_MODE = true;
    Timer scoreTimer = new Timer();
    Timer stateTimer = new Timer();

    TelemetryManager telemetryM;

    @Override
    public void init() {
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        state = AutoState.BEGIN;
        p = PoseFactory.degrees();
        robot = new Robot(hardwareMap);

        flywheelReadyToShoot = false;
        pickedUpSpikeMark = false;

        start = p.of(56,8,90); // pods of robot is y = 11.5, x = 1 if at corner (0,0)

        scorePose = p.of(56,8, 90);

        spikeMark = p.of(10, 25, 270);
        spikeMarkPickup = p.of(10, 10, 270);

        scorePostPickup = p.of(58, 130, 180);
        loadingZone = p.of(12, 92, 270);

        robot.follower().setPose(start);
        robot.follower().update();

        telemetryM.update(telemetry);
    }
    Timer shootCycleTimer = new Timer();
    public void fsmRoutine() {
        switch(state) {
            case BEGIN:
                robot.follower().follow(startToScore());
                setState(AutoState.MOVE_TO_SCORE);
                break;
            case MOVE_TO_SCORE:
             //   robot.hood().angleClose();
                robot.shooter().setVelocity(
                        Shooter.TESTING_SHOOTER_VELO
                );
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
                if(flywheelReadyToShoot && scoreTimer.get(TimeUnit.MILLISECONDS) >= Globals.EST_TIME_TO_SCORE_ONE_POLLEN * 4) {
                    // If we've scored (3 pollen, estimated score time)
                    robot.transfer().stop();
                    robot.shooter().stop();
                    flywheelReadyToShoot = false;
                    if(pickedUpSpikeMark) {
                        robot.follower().follow(finalScoreToLoadingZone());
                        setState(AutoState.MOVE_TO_END);
                    } else {
                        robot.follower().follow(startToSpikeMark());
                        setState(AutoState.MOVE_TO_SPIKE_MARK);
                    }
                }
                break;
            case MOVE_TO_SPIKE_MARK:
                robot.intake().outtake();
                if(!robot.follower().isBusy()) {
                    robot.follower().follow(pickupFromSpikeMark());
                    setState(AutoState.PICKUP_FROM_SPIKE_MARK);
                }
                break;
            case PICKUP_FROM_SPIKE_MARK:
                robot.intake().intake();
                if(!robot.follower().isBusy()) {
                    robot.follower().follow(spikeMarkToScore());
                    pickedUpSpikeMark = true;
                    setState(AutoState.MOVE_TO_SCORE);
                }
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

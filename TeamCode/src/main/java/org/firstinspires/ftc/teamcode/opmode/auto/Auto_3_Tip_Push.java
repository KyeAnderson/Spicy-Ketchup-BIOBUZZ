package org.firstinspires.ftc.teamcode.opmode.auto;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.mechanism.Robot;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.concurrent.TimeUnit;

@Disabled
@Autonomous(name = "AUTO 1 3 tip push...")
public class Auto_3_Tip_Push extends OpMode {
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
    Robot robot;
    Paths_3_Tip_Push paths;


    Timer scoreTimer = new Timer();
    Timer stateTimer = new Timer();

    TelemetryManager telemetryM;

    @Override
    public void init() {
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        state = AutoState.BEGIN;
        robot = new Robot(hardwareMap);
        paths = new Paths_3_Tip_Push();

        robot.follower().setPose(paths.start);
        robot.follower().update();

        telemetryM.update(telemetry);
    }

    public void fsmRoutine() {
        switch(state) {
            case BEGIN:
            //    robot.follower().follow(startToScore());
                setState(AutoState.MOVE_TO_SCORE);
                break;
            case MOVE_TO_SCORE:
                robot.hood().setupPollen();
                robot.shooter().setVelocity(
                        robot.shooterVelocityFor(Globals.redBasketAudienceGoal)
                );
                if(!robot.follower().isBusy()) {
                    setState(AutoState.BEGIN_SCORING);
                }
                break;
            case BEGIN_SCORING:
                if(robot.shooter().flywheelAtTargetVelocity()) {
//                    if(!flywheelReadyToShoot) {
//                        flywheelReadyToShoot = true;
//                        scoreTimer.reset();
//                    }
                    robot.transfer().transfer();
                } else {
                    robot.transfer().stop();
                }
//                if(flywheelReadyToShoot && scoreTimer.get(TimeUnit.MILLISECONDS) >= robot.hood().getCompression().getTimeToScore() * 4) {
//                    // If we've scored (3 pollen, estimated score time)
//                    robot.transfer().stop();
//                    robot.shooter().stop();
//                    flywheelReadyToShoot = false;
//                    if(pickedUpSpikeMark) {
//                        robot.follower().follow(finalScoreToLoadingZone());
//                        setState(AutoState.MOVE_TO_END);
//                    } else {
//                        robot.follower().follow(startToSpikeMark());
//                        setState(AutoState.MOVE_TO_SPIKE_MARK);
//                    }
//                }
                break;
            case MOVE_TO_SPIKE_MARK:
//                robot.intake().slowIntake();
//                if(!robot.follower().isBusy()) {
//                    robot.follower().follow(pickupFromSpikeMark());
//                    setState(AutoState.PICKUP_FROM_SPIKE_MARK);
//                }
                break;
            case PICKUP_FROM_SPIKE_MARK:
//                robot.intake().intake();
//                if(!robot.follower().isBusy()) {
//                    robot.follower().follow(spikeMarkToScore());
//                    pickedUpSpikeMark = true;
//                    setState(AutoState.MOVE_TO_SCORE);
//                }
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
        robot.showDebugInfoOn(telemetryM);
        robot.drawRobotOnPanels();

        telemetryM.update(telemetry);
        telemetry.update();
    }

    @Override
    public void loop() {
        fsmRoutine();

        robot.loop();

//        if(DEBUG_MODE) debugRoutine();
//        if(gamepad1.xWasPressed()) DEBUG_MODE = !DEBUG_MODE;
    }

    void setState(AutoState state) {
        this.state = state;
        stateTimer.reset();
    }
}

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

import java.util.concurrent.TimeUnit;

@Autonomous(name = "AUDIENCE 1 Tip + park")
public class AudienceTipPark extends OpMode {
    enum AutoState {
        BEGIN,
        MOVE_TO_SCORE,
        BEGIN_SCORING,
        MOVE_TO_END,
        EXIT_OPMODE
    }
    AutoState state;

    PoseFactory p;
    Robot robot;
    Pose start;
    Pose scorePose;
    Pose scoreToParkControl;
    Pose loadingZone;
    Path startToScore() {
        return Paths
                .line(robot.currentPose(), scorePose)
                .linear(robot.currentPose(), scorePose);
    }
    Path finalScoreToLoadingZone() {
        return Paths
                .curve(robot.currentPose(), scoreToParkControl, loadingZone)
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
        scoreToParkControl = p.of(12,62,270);
        loadingZone = p.of(12, 92, 90);

        // Compatibility layer so AudienceTipPark can easily extend this same logic
        delayMs = 0;
        spinUpDelayMs = 0;

        robot.follower().setPose(start);
        robot.follower().update();

        telemetryM.update(telemetry);
    }
    boolean doneOn = false;
    Timer shoeTimer = new Timer();
    Timer waitTimer = new Timer();
    int Test=0;
    int delayMs = 0;
    int spinUpDelayMs = 0;

    @Override
    public void start() {
        waitTimer.reset();
    }

    public void fsmRoutine() {
        switch(state) {
            case BEGIN:
                robot.follower().follow(startToScore());
                setState(AutoState.MOVE_TO_SCORE);
                break;
            case MOVE_TO_SCORE:
                robot.hood().setupPollen();
                if(waitTimer.get(TimeUnit.MILLISECONDS) >=delayMs) {
                    robot.shooter().setVelocity(robot.shooterVelocityFor(Globals.redBasketAudienceGoal));
                }
                robot.shooter().setVelocity(
                        Shooter.TESTING_SHOOTER_VELO
                );
                if(!robot.follower().isBusy() && waitTimer.get(TimeUnit.MILLISECONDS) >=(delayMs + spinUpDelayMs)) {
                    shoeTimer.reset();
                    doneOn = false;
                    setState(AutoState.BEGIN_SCORING);
                }
                break;
            case BEGIN_SCORING:
                if(robot.shooter().flywheelAtTargetVelocity()) {
                    if(!flywheelReadyToShoot) {
                        flywheelReadyToShoot = true;
                        scoreTimer.reset();
                    }
                    if(stateTimer.get(TimeUnit.MILLISECONDS) >= 2500) {
                        long cycleTime = (long) shoeTimer.get(TimeUnit.MILLISECONDS) % 550;
                        robot.shooter().setVelocity(Shooter.TESTING_SHOOTER_VELO+20);
                        if(robot.shooter().current() > 4) {
                            Test++;
                        }
                        if (cycleTime <= 500) {
                            robot.intake().intake();
                            robot.transfer().transfer();
                        } else {
                            robot.intake().outtake();
                            robot.transfer().outtake();
                        }
                    } else {
                        if(robot.shooter().flywheelAtTargetVelocity()) robot.intake().intake();
                        if(robot.shooter().flywheelAtTargetVelocity()) robot.transfer().transfer();
                    }
                } else {
                    robot.transfer().stop();
                }
                if(flywheelReadyToShoot && scoreTimer.get(TimeUnit.MILLISECONDS) >= robot.hood().getCompression().getTimeToScore() * 4) {
                    // If we've scored (3 pollen, estimated score time)
                    robot.transfer().stop();
                    robot.shooter().stop();
                    flywheelReadyToShoot = false;
                    robot.follower().follow(finalScoreToLoadingZone());
                    setState(AutoState.MOVE_TO_END);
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
        telemetryM.addData("Flywheel current", robot.shooter().current());
        telemetryM.addData("Test", Test);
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

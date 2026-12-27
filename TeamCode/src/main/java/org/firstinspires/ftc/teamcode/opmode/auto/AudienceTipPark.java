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

@Autonomous(name = "BASKET UP 1 Tip + park")
public class AudienceTipPark extends OpMode {
    TelemetryManager telemetryM;
    enum AutoState {
        WAIT_TO_SCORE,
        BEGIN_SCORING,
        MOVE_TO_END,
        EXIT_OPMODE
    }
    AutoState state;

    PoseFactory p;
    Robot robot;
    Pose start, moveToLoadingZoneControl, loadingZone;
    Path moveToLoadingZone() {
        return Paths
                .curve(robot.currentPose(), moveToLoadingZoneControl, loadingZone)
                .linear(robot.currentPose(), loadingZone);
    }
    boolean flywheelReadyToShoot = false;
    boolean DEBUG_MODE = true;
    int delayMs = 0;
    Timer scoreTimer = new Timer();
    Timer stateTimer = new Timer();
    Timer cycleTimer = new Timer();
    Timer waitTimer = new Timer();

    @Override
    public void init() {
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        state = AutoState.WAIT_TO_SCORE;
        p = PoseFactory.degrees();
        robot = new Robot(hardwareMap);

        flywheelReadyToShoot = false;

        start = p.of(56,8,90); // pods of robot is y = 11.5, x = 1 if at corner (0,0)
        moveToLoadingZoneControl = p.of(12,62,270);
        loadingZone = p.of(12, 92, 90);

        // Compatibility layer so AudienceTipPark can easily extend this same logic
        delayMs = 0;

        robot.follower().setPose(start);
        robot.follower().update();

        telemetryM.update(telemetry);
    }

    @Override
    public void start() {
        stateTimer.reset();
        waitTimer.reset();
     //   robot.hood().angleClose();
    }

    public void fsmRoutine() {
        switch(state) {
            case WAIT_TO_SCORE:
                if(waitTimer.get(TimeUnit.MILLISECONDS) >= delayMs) {
                    robot.shooter().setVelocity(Shooter.TESTING_SHOOTER_VELO);
                    if(!robot.follower().isBusy()) {
                        cycleTimer.reset();
                        setState(AutoState.BEGIN_SCORING);
                    }
                }
                break;
            case BEGIN_SCORING:
                if(robot.shooter().flywheelAtTargetVelocity()) {
                    if(!flywheelReadyToShoot) {
                        flywheelReadyToShoot = true;
                        scoreTimer.reset();
                    }
                    if(scoreTimer.get(TimeUnit.MILLISECONDS) >= 2500) {
                        long cycleTime = (long) cycleTimer.get(TimeUnit.MILLISECONDS) % 550;
                        robot.shooter().setVelocity(Shooter.TESTING_SHOOTER_VELO+20);

                        if (cycleTime <= 500) {
                            robot.intake().intake();
                            robot.transfer().transfer();
                        } else {
                            robot.intake().outtake();
                            robot.transfer().outtake();
                        }
                    } else if(robot.shooter().flywheelAtTargetVelocity())  {
                            robot.intake().intake();
                            robot.transfer().transfer();
                    }
                } else {
                    robot.transfer().stop();
                }
                if(flywheelReadyToShoot && scoreTimer.get(TimeUnit.MILLISECONDS) >= Globals.EST_TIME_TO_SCORE_ONE_POLLEN * 4) {
                    // If we've scored (3 pollen, estimated score time)
                    robot.intake().stop();
                    robot.transfer().stop();
                    robot.shooter().stop();
                    robot.follower().follow(moveToLoadingZone());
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
       // telemetryM.addData("Flywheel current", robot.shooter().current());
        telemetryM.addData("State", state.name());
        telemetryM.addData("Time in current state", stateTimer.get(TimeUnit.MILLISECONDS));
        telemetryM.addData("Score Timer", scoreTimer.get(TimeUnit.MILLISECONDS));
//        robot.showDebugInfoOn(telemetryM);
        robot.drawRobotOnPanels();

        telemetryM.update(telemetry);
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

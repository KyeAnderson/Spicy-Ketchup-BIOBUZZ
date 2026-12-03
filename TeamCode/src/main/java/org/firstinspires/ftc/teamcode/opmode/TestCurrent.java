package org.firstinspires.ftc.teamcode.opmode;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.drivetrains.CachedMotor;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.mechanism.Robot;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.TimeUnit;

@TeleOp(name="Current Tester")
public class TestCurrent extends OpMode {
    private Robot robot;
    private boolean showDebugInfo = true;
    private TelemetryManager telemetryM;
    CachedMotor[] motors;
    Timer averageCapture;

    @Override
    public void init() {
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        robot = new Robot(hardwareMap);
        robot.follower().setPose(new Pose(58,10,0));
        averageCapture = new Timer();
        averageCapture.reset();

        motors = new CachedMotor[]{
                new CachedMotor(hardwareMap.get(DcMotorEx.class, Constants.drivetrainConfig.frontLeftName.get()), Constants.drivetrainConfig.powerThreshold.get()),
                new CachedMotor(hardwareMap.get(DcMotorEx.class, Constants.drivetrainConfig.frontRightName.get()), Constants.drivetrainConfig.powerThreshold.get()),
                new CachedMotor(hardwareMap.get(DcMotorEx.class, Constants.drivetrainConfig.backLeftName.get()), Constants.drivetrainConfig.powerThreshold.get()),
                new CachedMotor(hardwareMap.get(DcMotorEx.class, Constants.drivetrainConfig.backRightName.get()), Constants.drivetrainConfig.powerThreshold.get())
        };
        drawQueue = new LinkedList<>();


        currentDraws = new double[] {
                robot.intake().current(),
                robot.shooter().current(),
                robot.transfer().current(),
                robot.turret().current(),
                drivetrainCurrent()[0],
                drivetrainCurrent()[1],
                drivetrainCurrent()[2],
                drivetrainCurrent()[3]
        };

        telemetryM.update(telemetry);
    }

    double[] drivetrainCurrent() {
        return new double[] {
                motors[0].raw().getCurrent(CurrentUnit.AMPS),
                motors[1].raw().getCurrent(CurrentUnit.AMPS),
                motors[2].raw().getCurrent(CurrentUnit.AMPS),
                motors[3].raw().getCurrent(CurrentUnit.AMPS),
        };
    }

    double[] currentDraws = new double[8];
    Queue<double[]> drawQueue;
    int startPruningAfter = 25;
    int captures = 0;
    @Override
    public void start() {
        averageCapture.reset();
    }

    @Override
    public void loop() {
        /// DRIVE + CONTROLS

        double forward = -gamepad1.left_stick_y;
        double lateral = -gamepad1.left_stick_x;
        double turn = -gamepad1.right_stick_x;

        boolean shouldDynamicVelocity = gamepad2.right_trigger > 0.7 || gamepad1.right_trigger > 0.7; // Incase 2 disconnects
        boolean shouldStaticVelocity = gamepad2.left_trigger > 0.7 || gamepad1.left_trigger > 0.7; // Incase 2 disconnects
        boolean shouldIntake = gamepad1.right_bumper || gamepad2.right_bumper;
        boolean shouldReverseTransfer = gamepad1.left_bumper;
        boolean shouldReverseIntake = gamepad1.left_bumper;
        boolean shouldTransfer = gamepad1.cross || gamepad2.right_bumper;
        boolean shouldToggleDebug = gamepad1.optionsWasPressed() || gamepad2.optionsWasPressed();
        boolean shouldRetractFlowermabob = gamepad1.squareWasPressed();
        boolean shouldExtendFlowermabob = gamepad1.xWasPressed();

        robot.follower().manual(forward, lateral, turn);

        if(shouldExtendFlowermabob) robot.flowermabob().extend();
        else if(shouldRetractFlowermabob) robot.flowermabob().retract();

        if(shouldStaticVelocity) {
            robot.shooter().setVelocity(Shooter.TESTING_SHOOTER_VELO);
        } else if (shouldDynamicVelocity){
            robot.shooter().setVelocity(
                    robot.shooterVelocityFor(Globals.redBasketAudienceGoal)
            );
        }else {
            robot.shooter().stop();
        }

        if(shouldIntake) {
            robot.intake().intake();
        } else if(shouldReverseIntake){
            robot.intake().outtake();
        } else {
            robot.intake().stop();
        }

        if(shouldTransfer) {
            robot.transfer().transfer();
        } else if(shouldReverseTransfer) {
            robot.transfer().outtake();
        } else {
            robot.transfer().stop();
        }

        if(shouldToggleDebug) showDebugInfo = !showDebugInfo;

        // telemetryM / LOOP

        if(gamepad1.touchpadWasPressed()) {
            telemetry.speak("They call me lord verity");
        }

        if(showDebugInfo) {
//            robot.showDebugInfoOn(telemetryM);
            telemetryM.addData("Goal Distance", robot.currentPose().distance(Globals.redBasketAudienceGoal));
            telemetryM.addLine("");
        }
        currentDraws[0]=robot.intake().current();
        currentDraws[1]=robot.shooter().current();
        currentDraws[2]=robot.transfer().current();
        currentDraws[3]=robot.turret().current();
        currentDraws[4]=drivetrainCurrent()[0];
        currentDraws[5]=drivetrainCurrent()[1];
        currentDraws[6]=drivetrainCurrent()[2];
        currentDraws[7]=drivetrainCurrent()[3];
        telemetryM.addData("Intake Current Draw ", currentDraws[0]);
        telemetryM.addData("Shooter Current Draw ", currentDraws[1]);
        telemetryM.addData("Transfer Current Draw ", currentDraws[2]);
        telemetryM.addData("Turret Current Draw ", currentDraws[3]);
        telemetryM.addData("FL Current Draw ", currentDraws[4]);
        telemetryM.addData("FR Current Draw ", currentDraws[5]);
        telemetryM.addData("BL Current Draw ", currentDraws[6]);
        telemetryM.addData("br Current Draw ", currentDraws[7]);


        telemetryM.addLine("G1 OR G2 / OPTIONS : " + (showDebugInfo ? "Hide" : "Show") + " Debug Information");
        telemetryM.addLine("G1 OR G2 / RIGHT BUMPER : Intake");
        telemetryM.addLine("G2 / CROSS : Outtake");
        telemetryM.addLine("G1 OR G2 / CIRCLE : Transfer");
        telemetryM.addLine("G2 / SQUARE : Reverse Transfer");
        telemetryM.addLine("G1 OR G2 / RIGHT TRIGGER : Dynamic Shooter Velocity");
        telemetryM.addLine("G1 OR G2 / LEFT TRIGGER : Static Shooter Velocity");
        robot.drawRobotOnPanels();
        robot.loop();
        telemetryM.update(telemetry);
    }

}

package org.firstinspires.ftc.teamcode.opmode.test;

import androidx.collection.ArraySet;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.mechanism.Robot;

@Disabled
@TeleOp(name = "Flywheel Tuner")
public class TuneFlywheel extends OpMode {
    private Robot robot;
    TelemetryManager telemetryM;
    ArraySet<double[]> doubleList;

    int addNToEditSize = 50;
    float rpm = 1000;
    float editSize = 100;

    @Override
    public void init() {
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        doubleList = new ArraySet<>();

        robot = new Robot(hardwareMap);
        robot.follower().setPose(new Pose(58, 10, Math.toRadians(0)));

        telemetryM.update(telemetry);
    }


    @Override
    public void loop() {
        /// DRIVE

        double forward = -gamepad1.left_stick_y;
        double lateral = -gamepad1.left_stick_x;
        double turn = -gamepad1.right_stick_x;
        boolean runIntake = gamepad1.right_bumper || gamepad2.right_bumper;
        boolean outtake = gamepad1.left_bumper;
        boolean runTransfer = gamepad1.right_trigger > 0.7;
        boolean reverseTransfer = gamepad1.left_bumper;

        Globals.lastPose = robot.follower().pose();
        robot.follower().manual(forward,lateral,turn);

        if(runIntake) {
            robot.intake().intake();
        } else if(outtake) {
            robot.intake().outtake();
        } else {
            robot.intake().stop();
        }

        if(runTransfer) {
            robot.transfer().transfer();
        } else if(reverseTransfer) {
            robot.transfer().outtake();
        } else {
            robot.transfer().stop();
        }

        if(gamepad1.dpadRightWasPressed()) {
            editSize += 50;
        }
        if(gamepad1.dpadLeftWasPressed()) {
            editSize -= 50;
        }
        if(gamepad1.dpadUpWasPressed()) {
            rpm += editSize;
        }
        if(gamepad1.dpadDownWasPressed()) {
            rpm -= editSize;
        }

        if(gamepad1.crossWasPressed()) {
            doubleList.add(new double[] {Globals.redBasketAudienceGoal.distance(robot.currentPose()), rpm});
        }
        //robot.shooter().setVelocity(rpm);

        // TELEMETRY / LOOP

//        telemetryM.addData("Edit Size", robot.shooter().toRPM(editSize));
//        telemetryM.addData("Distance to goal", robot.currentPose().distance(Globals.redBasketAudienceGoal));
//        telemetryM.addData("Setpoint RPM", robot.shooter().toRPM(rpm));
//        telemetryM.addData("Current RPM", robot.shooter().toRPM(robot.shooter().getVelocity()));
//        telemetryM.addLine("G1 Dpad LEFT : -"+robot.shooter().toRPM(addNToEditSize)+"RPM from edit size");
//        telemetryM.addLine("G1 Dpad RIGHT : +"+robot.shooter().toRPM(addNToEditSize)+"RPM from edit size");
//        telemetryM.addLine("G1 Dpad UP : +" + robot.shooter().toRPM(editSize)+"RPM");
//        telemetryM.addLine("G1 Dpad DOWN : -" + robot.shooter().toRPM(editSize) +"RPM");
        for(double[] i : doubleList) {
            telemetryM.addLine("{" + i[0] + ", " + i[1]+"},");
        }

        robot.showDebugInfoOn(telemetryM);
        robot.loop();
        telemetryM.update(telemetry);
    }
}

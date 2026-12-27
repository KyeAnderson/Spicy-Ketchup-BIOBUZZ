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
import org.firstinspires.ftc.teamcode.opmode.SpicyTele;

//@Disabled
@TeleOp(name = "Flywheel Tuner")
public class TuneFlywheel extends SpicyTele {
    TelemetryManager telemetryM;
    ArraySet<double[]> doubleList;

    int addNToEditSize = 50;
    float rpm = 1000;
    float editSize = 100;

    @Override
    public void init() {
        super.init();
        doubleList = new ArraySet<>();
    }


    @Override
    public void loop() {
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
        robot.shooter().setVelocity(rpm);

        // TELEMETRY / LOOP

        telemetryM.addData("Edit Size", robot.shooter().toRPM(editSize));
        telemetryM.addData("Distance to goal", robot.currentPose().distance(Globals.redBasketAudienceGoal));
        telemetryM.addData("Setpoint RPM", robot.shooter().toRPM(rpm));
        telemetryM.addData("Current RPM", robot.shooter().toRPM(robot.shooter().getVelocity()));
        telemetryM.addLine("G1 Dpad LEFT : -"+robot.shooter().toRPM(addNToEditSize)+"RPM from edit size");
        telemetryM.addLine("G1 Dpad RIGHT : +"+robot.shooter().toRPM(addNToEditSize)+"RPM from edit size");
        telemetryM.addLine("G1 Dpad UP : +" + robot.shooter().toRPM(editSize)+"RPM");
        telemetryM.addLine("G1 Dpad DOWN : -" + robot.shooter().toRPM(editSize) +"RPM");
        for(double[] i : doubleList) {
            telemetryM.addLine("{" + i[0] + ", " + i[1]+"},");
        }

        super.loop();
    }
}

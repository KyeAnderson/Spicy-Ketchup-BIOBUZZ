package org.firstinspires.ftc.teamcode.opmode.test;

import static org.firstinspires.ftc.teamcode.helpers.Globals.toRPM;

import androidx.collection.ArraySet;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.mechanism.Robot;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;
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

        telemetryM.addData("Edit Size", toRPM(editSize, Shooter.ENCODER_PPR));
        telemetryM.addData("Distance to goal", robot.currentPose().distance(Globals.redBasketAudienceGoal));
        telemetryM.addData("Setpoint RPM", toRPM(rpm, Shooter.ENCODER_PPR));
        telemetryM.addData("Current RPM", toRPM(robot.shooter().getVelocity(), Shooter.ENCODER_PPR));
        telemetryM.addLine("G1 Dpad LEFT : -"+toRPM(addNToEditSize, Shooter.ENCODER_PPR)+"RPM from edit size");
        telemetryM.addLine("G1 Dpad RIGHT : +"+toRPM(addNToEditSize, Shooter.ENCODER_PPR)+"RPM from edit size");
        telemetryM.addLine("G1 Dpad UP : +" + toRPM(editSize, Shooter.ENCODER_PPR)+"RPM");
        telemetryM.addLine("G1 Dpad DOWN : -" + toRPM(editSize, Shooter.ENCODER_PPR) +"RPM");
        for(double[] i : doubleList) {
            telemetryM.addLine("{" + i[0] + ", " + i[1]+"},");
        }

        super.loop();
    }
}

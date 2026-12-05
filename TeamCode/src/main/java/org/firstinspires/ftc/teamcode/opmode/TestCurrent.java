package org.firstinspires.ftc.teamcode.opmode;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.drivetrains.CachedMotor;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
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

@Disabled
@TeleOp(name="Current Tester")
public class TestCurrent extends SpicyTele {
    CachedMotor[] motors;
    double[] currentDraws;

    @Override
    public void init() {
        super.init();

        motors = new CachedMotor[]{
                new CachedMotor(hardwareMap.get(DcMotorEx.class, Constants.drivetrainConfig.frontLeftName.get()), Constants.drivetrainConfig.powerThreshold.get()),
                new CachedMotor(hardwareMap.get(DcMotorEx.class, Constants.drivetrainConfig.frontRightName.get()), Constants.drivetrainConfig.powerThreshold.get()),
                new CachedMotor(hardwareMap.get(DcMotorEx.class, Constants.drivetrainConfig.backLeftName.get()), Constants.drivetrainConfig.powerThreshold.get()),
                new CachedMotor(hardwareMap.get(DcMotorEx.class, Constants.drivetrainConfig.backRightName.get()), Constants.drivetrainConfig.powerThreshold.get())
        };

        currentDraws = new double[] {
                robot.intake().current(),
                0,
//                robot.shooter().current(),
                robot.transfer().current(),
                0,
//                robot.turret().current(),
                motors[0].raw().getCurrent(CurrentUnit.AMPS),
                motors[1].raw().getCurrent(CurrentUnit.AMPS),
                motors[2].raw().getCurrent(CurrentUnit.AMPS),
                motors[3].raw().getCurrent(CurrentUnit.AMPS)
        };
    }

    @Override
    public void loop() {
        currentDraws[0]=robot.intake().current();
//        currentDraws[1]=robot.shooter().current();
        currentDraws[2]=robot.transfer().current();
//        currentDraws[3]=robot.turret().current();
        currentDraws[4]=motors[0].raw().getCurrent(CurrentUnit.AMPS);
        currentDraws[5]=motors[1].raw().getCurrent(CurrentUnit.AMPS);
        currentDraws[6]=motors[2].raw().getCurrent(CurrentUnit.AMPS);
        currentDraws[7]=motors[3].raw().getCurrent(CurrentUnit.AMPS);
        telemetryM.addData("Intake Current Draw", currentDraws[0]);
        telemetryM.addData("Shooter Current Draw", currentDraws[1]);
        telemetryM.addData("Transfer Current Draw", currentDraws[2]);
        telemetryM.addData("Turret Current Draw", currentDraws[3]);
        telemetryM.addData("FL Current Draw", currentDraws[4]);
        telemetryM.addData("FR Current Draw", currentDraws[5]);
        telemetryM.addData("BL Current Draw", currentDraws[6]);
        telemetryM.addData("BR Current Draw", currentDraws[7]);
        telemetryM.addLine("");
        super.loop();
    }

}

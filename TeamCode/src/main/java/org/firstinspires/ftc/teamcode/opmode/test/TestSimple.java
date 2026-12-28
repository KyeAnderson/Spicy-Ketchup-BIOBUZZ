package org.firstinspires.ftc.teamcode.opmode.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;


@TeleOp(name="Chassis Test")
public class TestSimple extends LinearOpMode {

    private VoltageSensor myControlHubVoltageSensor;
DcMotorEx fly1, fly2;

    @Override
    public void runOpMode() throws InterruptedException {

        fly1 = hardwareMap.get(DcMotorEx.class, HardwareConstants.TRANSFER_MOTOR.getId());
        fly1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        fly1.setDirection(DcMotorSimple.Direction.FORWARD);
//        fly2 = hardwareMap.get(DcMotorEx.class, HardwareConstants.SHOOTER_FLYWHEEL_MOTOR_2.getId());
//        fly2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//        fly2.setDirection(DcMotorSimple.Direction.FORWARD);
        //    MecanumDrive dive = new MecanumDrive(hardwareMap, current_Position);


        waitForStart();

        while (opModeIsActive()) {

           if (gamepad1.cross) {
               fly1.setPower(1);
      //          fly2.setPower(1);
           }
           else {
               fly1.setPower(0);
      //         fly2.setPower(0);
           }


            // </editor-fold>

           telemetry.update();


        }
    }
}



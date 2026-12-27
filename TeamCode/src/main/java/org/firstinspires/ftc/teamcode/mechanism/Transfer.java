package org.firstinspires.ftc.teamcode.mechanism;

import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

public class Transfer extends Mechanism {
    public enum LollipopState {
        ISAAC_BINDING(0.7),
        ISAAC(0);
        final double p;
        LollipopState(double p) {
            this.p = p;
        }

        public double getPosition() {
            return p;
        }
    }
    public double cur() {
        return motor.getCurrent(CurrentUnit.MILLIAMPS);
    }
    public enum TransferVelocity {
        OFF(0),
        FRONT_ON(5000),
        SLOW(450),
        OUTTAKE(-5000),
        ON(5000);
        final int motorVelocity;
        TransferVelocity(int i) {
            motorVelocity = i;
        }

        public int getMotorVelocity() {
            return motorVelocity;
        }
    }

    LollipopState lollipopState;
    TransferVelocity setpointVelocity;
    DcMotorEx motor;
    Servo lollipop;
    double toRPM(double tps) {
        double ENCODER_PPR = 145.1; // https://www.gobilda.com/5203-series-yellow-jacket-planetary-gear-motor-5-2-1-ratio-24mm-length-8mm-rex-shaft-1150-rpm-3-3-5v-encoder
        return ((tps / ENCODER_PPR) * 60);
    }
    public Transfer(Robot robot){
        super(robot);
        motor = hardwareMap.get(DcMotorEx.class, HardwareConstants.TRANSFER_MOTOR.getId());
        lollipop = hardwareMap.get(Servo.class, HardwareConstants.LOLLIPOP_SERVO.getId());

        setpointVelocity = TransferVelocity.OFF;
        lollipopState = LollipopState.ISAAC_BINDING;

        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        initializeMotors(motor);

        displayTelemetry("RPM", ()->toRPM(motor.getVelocity()));
        displayTelemetry("Target RPM", ()-> toRPM(setpointVelocity.getMotorVelocity()));
        displayTelemetry("Current Lollipos", lollipop::getPosition);
        displayTelemetry("Target Lollipos", lollipopState::getPosition);
    }

    public void setLollipopState(LollipopState ls) {
        if(lollipopState == ls) return;
        lollipopState = ls;
    }
    public void setVelocity(TransferVelocity velo) {
        if(setpointVelocity == velo) return;
        setpointVelocity = velo;
    }
    public double current() {
        return motor.getCurrent(CurrentUnit.AMPS);
    }
    public void runFrontOnly() {
        setVelocity(TransferVelocity.FRONT_ON);
    }
    public void outtake() {
        setVelocity(TransferVelocity.OUTTAKE);
    }
    public void transfer() {
        setVelocity(TransferVelocity.ON);
    }
    public void block() {
        setLollipopState(LollipopState.ISAAC_BINDING);
    }
    public void unblock() {
        setLollipopState(LollipopState.ISAAC);
    }
    public void stop() {
        setVelocity(TransferVelocity.OFF);
    }

    @Override
    public void loop() {
        motor.setVelocity(setpointVelocity.getMotorVelocity());
        lollipop.setPosition(lollipopState.getPosition());
    }

    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
        telemetryM.addLine("G1 / Square: set velocity to TransferVelocity.ON");
        telemetryM.addLine("G1 / Triangle: set velocity to TransferVelocity.FRONT_ONLY");
        telemetryM.addLine("G1 / Circle: set velocity to TransferVelocity.OFF");
        if(g1.squareWasPressed()) {
            transfer();
        }
        if(g1.crossWasPressed()) {
            block();
        }
        if(g1.dpadDownWasPressed()) {
            unblock();
        }
        if(g1.triangleWasPressed()) {
            runFrontOnly();
        }
        if(g1.circleWasPressed()) {
            stop();
        }

    }
}

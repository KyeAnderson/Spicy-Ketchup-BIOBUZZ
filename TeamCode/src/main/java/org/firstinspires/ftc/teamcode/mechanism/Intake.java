package org.firstinspires.ftc.teamcode.mechanism;

import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

public class Intake extends Mechanism {
    boolean testing = false;
    public enum IntakeVelocity {
        OFF(0),
        INTAKE(5000),
        OUTTAKE(-5000),
        SLOW(500);
        final int velocity;
        IntakeVelocity(int i) {
            velocity = i;
        }

        public int getVelocity() {
            return velocity;
        }
    }

    DcMotorEx motor;
    IntakeVelocity velocity;

    double toRPM(double tps) {
        double ENCODER_PPR = 145.1; // https://www.gobilda.com/5203-series-yellow-jacket-planetary-gear-motor-5-2-1-ratio-24mm-length-8mm-rex-shaft-1150-rpm-3-3-5v-encoder/
        return ((tps/ ENCODER_PPR) * 60);
    }
    public Intake(Robot robot) {
        super(robot);
        this.robot = robot;
        initIntake(hardwareMap);
        testing = false;
    }
    public Intake(HardwareMap hm, Telemetry tele){
        super(hm, tele, null);
        initIntake(hm);
        testing = true;
    }
    public void initIntake(HardwareMap hm){
        motor = hm.get(DcMotorEx.class, HardwareConstants.INTAKE_MOTOR.getId());
        motor.setDirection(DcMotorSimple.Direction.REVERSE);
        displayTelemetry("TPS", motor::getVelocity);
        displayTelemetry("Target RPM", ()->toRPM(velocity.getVelocity()));
        displayTelemetry("RPM", ()->toRPM(motor.getVelocity()));
        velocity = IntakeVelocity.OFF;
        resetMotor(true, motor);
    }

    public void setVelocity(IntakeVelocity nextVelocity) {
        if(velocity == nextVelocity) return;
        velocity = nextVelocity;
    }

    public void slowIntake() {setVelocity(IntakeVelocity.SLOW);}
    public void intake() {setVelocity(IntakeVelocity.INTAKE);}
    public void outtake() {setVelocity(IntakeVelocity.OUTTAKE);}
    public void stop() {
        setVelocity(IntakeVelocity.OFF);
    }

    @Override
    public void loop() {
        motor.setVelocity(velocity.getVelocity());
    }

    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM, Follower follower) {
        if(g1.circleWasPressed()) intake();
        if(g1.crossWasPressed()) slowIntake();
        if(g1.triangleWasPressed()) outtake();
        if(g1.squareWasPressed()) stop();

        telemetryM.addLine("G1 / Circle : Intake");
        telemetryM.addLine("G1 / Cross : Slow Intake");
        telemetryM.addLine("G1 / Triangle : Outtake");
        telemetryM.addLine("G1 / Square : Stop");
    }
}

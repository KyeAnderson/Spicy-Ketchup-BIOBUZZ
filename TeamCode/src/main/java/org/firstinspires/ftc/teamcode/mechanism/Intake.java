package org.firstinspires.ftc.teamcode.mechanism;

import static org.firstinspires.ftc.teamcode.helpers.Globals.MAX_VELO;

import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

public class Intake extends Mechanism {
    public enum IntakeLift {
        INTAKE(0.05),
        OUTTAKE(0.2),
        STOP(0.235);
        final double pos;
        IntakeLift(double p) {
            pos = p;
        }

        public double getPos() {
            return pos;
        }
    }
    public enum IntakeVelocity {
        OFF(0),
        INTAKE(MAX_VELO),
        OUTTAKE(-MAX_VELO),
        SLOW(500);
        final int velocity;
        IntakeVelocity(int i) {
            velocity = i;
        }

        public int getVelocity() {
            return velocity;
        }
    }

    Servo lift;
    DcMotorEx motor;
    IntakeVelocity velocity;
    IntakeLift liftState;
    double toRPM(double tps) {
        double ENCODER_PPR = 145.1; // https://www.gobilda.com/5203-series-yellow-jacket-planetary-gear-motor-5-2-1-ratio-24mm-length-8mm-rex-shaft-1150-rpm-3-3-5v-encoder/
        return ((tps/ ENCODER_PPR) * 60);
    }
    public Intake(Robot robot) {
        super(robot);
        lift = hardwareMap.get(Servo.class, HardwareConstants.INTAKE_LIFT_SERVO.getId());
        motor = hardwareMap.get(DcMotorEx.class, HardwareConstants.INTAKE_MOTOR.getId());
        motor.setDirection(DcMotorSimple.Direction.REVERSE);

        velocity = IntakeVelocity.OFF;
        liftState = IntakeLift.INTAKE;

        resetMotor(true, motor);

        displayTelemetry("TPS", motor::getVelocity);
        displayTelemetry("Target RPM", ()->toRPM(velocity.getVelocity()));
        displayTelemetry("RPM", ()->toRPM(motor.getVelocity()));
        displayTelemetry("Lift Target", ()->liftState);
        displayTelemetry("Lift", lift::getPosition);
    }
    public void setLift(IntakeLift nextLS) {
        if(liftState == nextLS) return;
        liftState = nextLS;
    }
    public void setVelocity(IntakeVelocity nextVelocity) {
        if(velocity == nextVelocity) return;
        velocity = nextVelocity;
    }
    public double current() {
        return motor.getCurrent(CurrentUnit.AMPS);
    }
    public void slowIntake() {setLift(IntakeLift.INTAKE); setVelocity(IntakeVelocity.SLOW);}
    public void intake() {setLift(IntakeLift.INTAKE); setVelocity(IntakeVelocity.INTAKE);}
    public void outtake() {setLift(IntakeLift.OUTTAKE); setVelocity(IntakeVelocity.OUTTAKE);}
    public void stop() {
        setLift(IntakeLift.STOP); setVelocity(IntakeVelocity.OFF);
    }

    @Override
    public void loop() {
        lift.setPosition(liftState.getPos());
        motor.setVelocity(velocity.getVelocity());
    }

    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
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

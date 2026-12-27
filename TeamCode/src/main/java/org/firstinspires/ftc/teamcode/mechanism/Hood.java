//package org.firstinspires.ftc.teamcode.mechanism;
//
//import com.bylazar.telemetry.TelemetryManager;
//import com.qualcomm.robotcore.hardware.Gamepad;
//import com.qualcomm.robotcore.hardware.Servo;
//
//import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;
//
//public class Hood extends Mechanism{
//    public enum HoodAngle {
//        CLOSE(0.6),
//        FAR(0.45);
//        final double servoPosition;
//        HoodAngle(double servoPos) {
//            servoPosition = servoPos;
//        }
//        public double getPosition() {
//            return servoPosition;
//        }
//    }
//
//    Servo angServo;
//    HoodAngle setpointAng;
//    public Hood(Robot robot) {
//        super(robot);
//
//        angServo = hardwareMap.get(Servo.class, HardwareConstants.HOOD_ANGLE_SERVO.getId());
//        setpointAng = HoodAngle.CLOSE;
//        displayTelemetry("Setpoint Ang", ()-> setpointAng);
//        displayTelemetry("Servo Pos", angServo::getPosition);
//    }
//    public void setAngle(HoodAngle comp) {
//        if(setpointAng == comp) return;
//        setpointAng = comp;
//    }
//    public void angleFar() { setAngle(HoodAngle.FAR); }
//    public void angleClose() { setAngle(HoodAngle.CLOSE); }
//
//    public HoodAngle getCompression() { return setpointAng; }
//
//    @Override
//    public void loop() {
//        angServo.setPosition(setpointAng.getPosition());
//    }
//
//    @Override
//    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
//        if(g1.squareWasPressed()) {
//            angleClose();
//        }
//        if(g1.circleWasPressed()) {
//            angleFar();
//        }
//        telemetryM.addLine("G1 / SQUARE : Angle CLOSE");
//        telemetryM.addLine("G1 / CIRCLE : Angle FAR");
//    }
//}

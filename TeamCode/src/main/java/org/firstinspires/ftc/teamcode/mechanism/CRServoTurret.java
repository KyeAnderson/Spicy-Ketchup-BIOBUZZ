package org.firstinspires.ftc.teamcode.mechanism;

import com.arcrobotics.ftclib.controller.PIDController;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

import java.util.Arrays;

public class CRServoTurret extends Mechanism {
    private final CRServo actuatorL, actuatorR;
    private final PIDController turretPID;
    public static double p = 0.012, i = 0, d = 0.0004, f = 0; // Untuned but worked well
    private boolean turretActive;
    private final AnalogInput encoderL, encoderR;
    private double continuousDeg = 0.0;
    private double delta = 0;
    private double VOLT_MIN_MEASURED = 0;
    private double VOLT_MAX_MEASURED = 1;
    private double lastDeg;
    private double target;
    private boolean forceAim = false;
    double SUBTRACT_THIS_OFFSET = 66.2597; // TODO tune, deg from turret facing 0
    private static final double GEAR_RATIO = 2.75 * 1/2; // bc 2 servos ?
    private static final double SCALED_DEG_PER_REV = 360.0 / GEAR_RATIO;
    enum HiveTarget {
        TAGS,
        ZERO  // Zero means just stay forward / Position 0;
    }

    HiveTarget hive;
    public CRServoTurret(Robot robot) {
        super(robot);
        actuatorL = hardwareMap.get(CRServo.class, HardwareConstants.TURRET_SERVO_L.getId());
        actuatorR = hardwareMap.get(CRServo.class, HardwareConstants.TURRET_SERVO_R.getId());
        encoderL = hardwareMap.get(AnalogInput.class, HardwareConstants.TURRET_SERVO_L_ENCODER.getId());
        encoderR = hardwareMap.get(AnalogInput.class, HardwareConstants.TURRET_SERVO_R_ENCODER.getId());
        turretPID = new PIDController(p, i, d);

        lastDeg = getDegrees();
        continuousDeg = lastDeg;
        target = 0;
        turretActive = true;
        hive = HiveTarget.ZERO;

        turretPID.setPID(p, i, d);

        displayTelemetry("TUR Target", () -> target);
        displayTelemetry("TUR Current Power", () -> turretPower);
        displayTelemetry("ENC Voltage", encoderL::getVoltage);
        displayTelemetry("ENC Integral Angle (deg)", this::getContinuousDegrees);
        displayTelemetry("ENC Angle (deg)", this::getDegrees);
        displayTelemetry("ENC Delta (deg)", ()->delta);
    }

    void updateEncoder() {
        double current = getDegrees();
        delta = current - lastDeg;

        if (delta > SCALED_DEG_PER_REV / 2.0) {
            delta -= SCALED_DEG_PER_REV;
        } else if (delta < -SCALED_DEG_PER_REV / 2.0) {
            delta += SCALED_DEG_PER_REV;
        }

        continuousDeg += delta;
        lastDeg = current;
    }

    double turretPower = 0;
    @Override
    public void loop() {
        updateEncoder();

        if(hive == HiveTarget.TAGS) aimAtTags();

        if (turretActive && inTrackingRange()) {
            double turretPos = getContinuousDegrees(); //TODO: TEST
            turretPower = turretPID.calculate(turretPos, target);
            turretPower = Math.max(-1, Math.min(1.0, turretPower));
            setPower(turretPower);
        } else {
            setPower(0);
        }
    }
    public void stopTurret() {
        turretActive = false;
    }
    public void startTurret() {
        turretActive = true;
    }

    /**
     * Sets sought target to tracking tags
     */
    public void targetTags(){
        hive = HiveTarget.TAGS;
    }

    /**
     * Sets sought target to 0 degrees (tracking off)
     */
    public void targetZero(){
        if(hive != HiveTarget.ZERO) setTargetAngle(0);
        hive = HiveTarget.ZERO;
    }

    /**
     * Attempts to minimize tx using setTargetAngle
     */
    private void aimAtTags(){
//        if(!robot.shooter().aimReady()  && !forceAim) return;
//        Vision vision = robot.vision();
//        if(!vision.hasTarget()) return;
//        if(!vision.isNewFrame()) return;
//        double tx = vision.centerTx();
//        if(Math.abs(tx) < 0.75) return;
//        setTargetAngle(getContinuousDegrees() + .9 * tx);
    }

    public void setTargetAngle(double ang) {
        setTarget(
                Math.max(-90, Math.min(90, ang))
        );
    }
    public void setForceAim(boolean b) { forceAim = b; }
    private void setTarget(double target){
        this.target = target;
    }
    private void setPower(double turretPower){
        actuatorL.setPower(turretPower);
        actuatorR.setPower(turretPower);
    }
    public boolean inTrackingRange() {
        if (testMode) return true;
        double tolerance = 1000;
        return Math.abs(robot.shooter().getSetpointVelocity() - robot.shooter().getVelocity()) <= tolerance;
        // Check if Tick Velocity is within tolerance to start tracking. If not, the turret is deactivated to conserve power
    }

    public double getDegrees(AnalogInput encoder) {
        // TODO: ensure these are good values
        double minVoltage = 0.017;
        double maxVoltage = 3.228;
        // Provided by encoder
        double ratio = ((encoder.getVoltage() - minVoltage)  / (maxVoltage - minVoltage));
        ratio = Math.max(0.0, Math.min(1.0, ratio)); // lock to 0.0-1.0 JUST IN CASE
        return (ratio * (360.0 / GEAR_RATIO)) - (SUBTRACT_THIS_OFFSET / GEAR_RATIO);
    }

    public double getDegrees() {
        double degL = getDegrees(encoderL);
        double degR = getDegrees(encoderR);

        double span = 360.0 / GEAR_RATIO;
        double diff = degR - degL;

        // Handle wrap-around discontinuity if one encoder is just above 0 and the other just below max
        if (diff > span / 2.0) {
            degR -= span;
        } else if (diff < -span / 2.0) {
            degR += span;
        }

        return (degL + degR) / 2.0;
    }

    public double getContinuousDegrees() {
        return continuousDeg;
    }

    int testAngleIdx = 0;
    double[] testAngles = {-90, -45, -35, -15, 0, 15, 35, 45, 90};

    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
//        robot.vision().loop();   // TEST OpModes don't run Vision's loop
        if (g1.triangleWasPressed()) {       // hold triangle to track
            forceAim = true;
            targetTags();
        } else if (g1.squareWasPressed()){
            forceAim = false;
            targetZero();
        }

//        Vision vision = robot.vision();
        telemetryM.addData("Tracking", hive);
//        telemetryM.addData("Has target", vision.hasTarget());
//        telemetryM.addData("Center tx", vision.centerTx());
        telemetryM.addData("Target angle", target);
        telemetryM.addData("Turret angle", getContinuousDegrees());
        telemetryM.addLine("G1 / TRIANGLE (hold) : Track tags");
        telemetryM.addLine("G1 / SQUARE (hold) : Set target 0");

        if(g1.crossWasPressed()) {
            if(testAngleIdx >= testAngles.length) testAngleIdx = 0;
            setTargetAngle(testAngles[testAngleIdx++]);
        }
        if(g1.circle) {
            // -90deg, -pi/2, etc
            double LEFT_LIMIT = 260;
            // 90deg, pi/2, etc
            double RIGHT_LIMIT = -260;
            setTarget(Globals.map(-g1.right_stick_x, -1, 1, LEFT_LIMIT, RIGHT_LIMIT));
        }

        telemetryM.addLine("Currently using " + (g1.triangle ? "Preset Angle" : "Joystick"));
        telemetryM.addLine("Angle List: " + Arrays.toString(testAngles));
        telemetryM.addLine("G1 / CROSS : Cycle through preset angles");
        telemetryM.addLine("G1 / CIRCLE (hold) : Control turret with Right Stick");
        telemetryM.addLine("");

        if(encoderL.getVoltage() > VOLT_MAX_MEASURED) {
            VOLT_MAX_MEASURED = encoderL.getVoltage();
        }
        if(encoderL.getVoltage() < VOLT_MIN_MEASURED) {
            VOLT_MIN_MEASURED = encoderL.getVoltage();
        }
        double ratio = ((encoderL.getVoltage() - VOLT_MIN_MEASURED)  / (VOLT_MAX_MEASURED - VOLT_MIN_MEASURED));
        ratio = Math.max(0.0, Math.min(1.0, ratio)); // lock to 0.0-1.0 JUST IN CASE
        telemetryM.addLine("--> To tune, turn turret slowly to get full range (~0 -> 3.3v)");
        telemetryM.addData("PWM Volt Max", VOLT_MAX_MEASURED);
        telemetryM.addData("PWM Volt Min", VOLT_MIN_MEASURED);
        telemetryM.addData("Est. position", ((ratio * (360.0 / GEAR_RATIO)) - SUBTRACT_THIS_OFFSET));
    }
}

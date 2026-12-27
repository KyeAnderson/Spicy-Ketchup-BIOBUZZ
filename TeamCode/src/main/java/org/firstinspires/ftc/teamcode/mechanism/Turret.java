//package org.firstinspires.ftc.teamcode.mechanism;
//
//import com.arcrobotics.ftclib.controller.PIDController;
//import com.bylazar.telemetry.TelemetryManager;
//import com.pedropathing.follower.Follower;
//import com.qualcomm.robotcore.hardware.AnalogInput;
//import com.qualcomm.robotcore.hardware.DcMotor;
//import com.qualcomm.robotcore.hardware.DcMotorEx;
//import com.qualcomm.robotcore.hardware.Gamepad;
//
//import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
//import org.firstinspires.ftc.teamcode.helpers.Globals;
//import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;
//
//import java.util.Arrays;
//
//public class Turret extends Mechanism {
//    private final DcMotorEx turretMotor;
//    private final PIDController turretPID;
//    public static double p = 0.012, i = 0, d = 0.0004, f = 0; // Untuned but worked well
//    private boolean turretActive;
//    private final AnalogInput encoder;
//    private final double LEFT_LIMIT = 260; // -90deg, -pi/2, etc
//    private final double RIGHT_LIMIT = -260; // 90deg, pi/2, etc
//    public final double ticks_in_degrees = (751.8 * 2.75) / 360.0;
//    public final double volts_in_degrees = (3.228 * 2.75) / 360;//3.228
//    private double continuousDeg = 0.0;
//    private double delta = 0;
//    private double VOLT_MIN_MEASURED = 0;
//    private double VOLT_MAX_MEASURED = 1;
//    private double lastDeg;
//    private double target;
//    private boolean forceAim = false;
//    enum HiveTarget {
//        TAGS,
//        ZERO  // Zero means just stay forward / Position 0;
//    }
//
//    HiveTarget hive;
//    public Turret(Robot robot) {
//        super(robot);
//        turretMotor = hardwareMap.get(DcMotorEx.class, HardwareConstants.TURRET_MOTOR.getId());
//        encoder = hardwareMap.get(AnalogInput.class, HardwareConstants.TURRET_ENCODER.getId());
//        turretPID = new PIDController(p, i, d);
//
//        lastDeg = getDegrees();
//        continuousDeg = lastDeg;
//        target = 0;
//        turretActive = true;
//        hive = HiveTarget.ZERO;
//
//        turretPID.setPID(p, i, d);
//
//        turretMotor.setDirection(DcMotor.Direction.REVERSE);
//        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//        Mechanism.resetMotor(false, turretMotor);
//
//        displayTelemetry("TUR Target", () -> target);
//        displayTelemetry("TUR Current Power", () -> turretPower);
//        displayTelemetry("ENC Voltage", encoder::getVoltage);
//        displayTelemetry("ENC Integral Angle (deg)", this::getContinuousDegrees);
//        displayTelemetry("ENC Angle (deg)", this::getDegrees);
//        displayTelemetry("ENC Delta (deg)", ()->delta);
//    }
//    private static final double GEAR_RATIO = 2.75;
//    private static final double SCALED_DEG_PER_REV = 360.0 / GEAR_RATIO;
//
//    void updateEncoder() {
//        double current = getDegrees();
//        delta = current - lastDeg;
//
//        if (delta > SCALED_DEG_PER_REV / 2.0) {
//            delta -= SCALED_DEG_PER_REV;
//        } else if (delta < -SCALED_DEG_PER_REV / 2.0) {
//            delta += SCALED_DEG_PER_REV;
//        }
//
//        continuousDeg += delta;
//        lastDeg = current;
//    }
//
//    double turretPower = 0;
//    @Override
//    public void loop() {
//        updateEncoder();
//
//        if(hive == HiveTarget.TAGS) aimAtTags();
//
//        if (turretActive && inTrackingRange()) {
////            turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
//            double turretPos = getContinuousDegrees(); //TODO: TEST
////            double ff = Math.cos(Math.toRadians(target)) * f;
//            turretPower = turretPID.calculate(turretPos, target);
//            turretPower = Math.max(-1, Math.min(1.0, turretPower));
//            setPower(turretPower);
//        } else {
////            turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
//            setPower(0);
//        }
//    }
//    public void stopTurret() {
//        turretActive = false;
//    }
//    public void startTurret() {
//        turretActive = true;
//    }
//
//    /**
//     * Sets sought target to tracking tags
//     */
//    public void targetTags(){
//        hive = HiveTarget.TAGS;
//    }
//
//    /**
//     * Sets sought target to 0 degrees (tracking off)
//     */
//    public void targetZero(){
//        if(hive != HiveTarget.ZERO) setTargetAngle(0);
//        hive = HiveTarget.ZERO;
//    }
//
//    /**
//     * Attempts to minimize tx using setTargetAngle
//     */
//    private void aimAtTags(){
////        if(!robot.shooter().aimReady()  && !forceAim) return;
////        Vision vision = robot.vision();
////        if(!vision.hasTarget()) return;
////        if(!vision.isNewFrame()) return;
////        double tx = vision.centerTx();
////        if(Math.abs(tx) < 0.75) return;
////        setTargetAngle(getContinuousDegrees() + .9 * tx);
//
//    }
//    public void setTargetAngle(double ang) {
//        setTarget(
//                Math.max(-90, Math.min(90, ang))
//        );
//    }
//    public void setForceAim(boolean b) { forceAim = b; }
//    private void setTarget(double target){
//        this.target = target;
//    }
//    private void setPower(double turretPower){
//        turretMotor.setPower(turretPower);
//    }
//    public double current() {
//        return turretMotor.getCurrent(CurrentUnit.AMPS);
//    }
//    public boolean inTrackingRange() {
//        if (testMode) return true;
//        double tolerance = 1000;
//        return Math.abs(robot.shooter().getSetpointVelocity() - robot.shooter().getVelocity()) <= tolerance;
//        // Check if Tick Velocity is within tolerance to start tracking. If not, the turret is deactivated to conserve power
//    }
//
//    public double getDegrees() {
//        // TODO: ensure these are good values
//        double minVoltage = 0.017;
//        double maxVoltage = 3.228;
//        double SUBTRACT_THIS_OFFSET = (66.2597 / 2.75);
//        // Provided by encoder
//        double ratio = ((encoder.getVoltage() - minVoltage)  / (maxVoltage - minVoltage));
//        ratio = Math.max(0.0, Math.min(1.0, ratio)); // lock to 0.0-1.0 JUST IN CASE
//        return (ratio * (360.0 / GEAR_RATIO)) - SUBTRACT_THIS_OFFSET;
//    }
//
//    public double getContinuousDegrees() {
//        return continuousDeg;
//    }
//
//    private double calcPosForRightHive() { // Comments are just placeholders to represent logic
//        // if (!limelight.isNull())
//        // return limelight.posToHive()
//        // else return lozalizer.posToHive()
//        return 0;
//    }
//    private double calcPosForLeftHive() {
//        // if (!limelight.isNull())
//        // return limelight.posToHive()
//        // else return lozalizer.posToHive()
//        return 0;
//    }
//
//
//    int testAngleIdx = 0;
//    double[] testAngles = {-90, -45, -35, -15, 0, 15, 35, 45, 90};
//
//    /*@Override
//    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
//        if(g1.crossWasPressed()) {
//            if(testAngleIdx >= testAngles.length) testAngleIdx = 0;
//            setTargetAngle(testAngles[testAngleIdx++]);
//        }
//        if(g1.triangle) {
//            setTarget(Globals.map(-g1.right_stick_x, -1, 1, LEFT_LIMIT, RIGHT_LIMIT));
//        }
//
//        telemetryM.addLine("Currently using " + (g1.triangle ? "Preset Angle" : "Joystick"));
//        telemetryM.addLine("Angle List: " + Arrays.toString(testAngles));
//        telemetryM.addLine("G1 / CROSS : Cycle through preset angles");
//        telemetryM.addLine("G1 / TRIANGLE (hold) : Control turret with Right Stick");
//        telemetryM.addLine("");
//
//        if(encoder.getVoltage() > VOLT_MAX_MEASURED) {
//            VOLT_MAX_MEASURED = encoder.getVoltage();
//        }
//        if(encoder.getVoltage() < VOLT_MIN_MEASURED) {
//            VOLT_MIN_MEASURED = encoder.getVoltage();
//        }
//        telemetryM.addLine("--> To tune, turn turret slowly to get full range (~0 -> 3.3v)");
//        telemetryM.addData("PWM Volt Max", VOLT_MAX_MEASURED);
//        telemetryM.addData("PWM Volt Min", VOLT_MIN_MEASURED);
//    }*/
//
//    //vision-based turret
//    @Override
//    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
////        robot.vision().loop();   // TEST OpModes don't run Vision's loop
//        if (g1.triangleWasPressed()) {       // hold triangle to track
//            forceAim = true;
//            targetTags();
//        } else if (g1.squareWasPressed()){
//            forceAim = false;
//            targetZero();
//        }
//
////        Vision vision = robot.vision();
//        telemetryM.addData("Tracking", hive);
////        telemetryM.addData("Has target", vision.hasTarget());
////        telemetryM.addData("Center tx", vision.centerTx());
//        telemetryM.addData("Target angle", target);
//        telemetryM.addData("Turret angle", getContinuousDegrees());
//        telemetryM.addLine("G1 / TRIANGLE (hold) : Track tags)");
//    }
//}

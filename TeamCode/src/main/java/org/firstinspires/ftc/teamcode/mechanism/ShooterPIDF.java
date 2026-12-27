package org.firstinspires.ftc.teamcode.mechanism;

import com.arcrobotics.ftclib.controller.PIDFController;
import com.arcrobotics.ftclib.util.InterpLUT;
import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

import java.util.Arrays;
import java.util.Comparator;
@Configurable

public class ShooterPIDF extends Mechanism {
    public static final int TESTING_SHOOTER_VELO = 2140;
    DcMotorEx fly1, fly2;
    double setpointRPM;
    public static final double ratio = (40.0/20.0);
    public static double SHOOTER_TPR = 28 * ratio;
    public static double SHOOTER_P = 0.002;
    public static double SHOOTER_F = 0.0004; // 1 / 2400
    private PIDFController flyPIDF;

//
    // TODO: retune with new shooter
    double[][] distanceRPMTable = {
            {0, 1650.0},
            {30.13058603493952, 1700.0},
            {39.96349192038742, 1650.0},
            {43.99638393504309, 1800.0},
            {30.1274409546165, 1700.0},
            {43.99605856189457, 1750.0},
            {30.1388844686428, 1750.0},
    };
    InterpLUT distanceRPMLUT;
    public ShooterPIDF(Robot robot) {
        super(robot);
        setupLUT();

        fly1 = hardwareMap.get(DcMotorEx.class, HardwareConstants.SHOOTER_FLYWHEEL_MOTOR_1.getId());
        fly2 = hardwareMap.get(DcMotorEx.class, HardwareConstants.SHOOTER_FLYWHEEL_MOTOR_2.getId());
        setpointRPM = 0;
        initializeMotors(fly1, fly2);
        fly1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        fly1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        fly1.setDirection(DcMotorSimple.Direction.REVERSE);
        fly2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        fly2.setDirection(DcMotorSimple.Direction.FORWARD);
        flyPIDF = new PIDFController(SHOOTER_P, 0, 0, SHOOTER_F);

        displayTelemetry("Target RPM", this::getSetpointVelocity);
        displayTelemetry("RPM", this::getVelocity);
    }

    // <editor-fold desc="Don't Look">
    // <editor-fold desc="Trust me dont look">
    // <editor-fold desc="DONT DO IT>
    // colton was here

    // </editor-fold>
    // </editor-fold>
    // </editor-fold>

    void setupLUT() {
        // Add each dist->velo pair so FTCLib can generate LUT
        distanceRPMLUT = new InterpLUT();

        // Inputting values into LUT must be in order, so this is a hacky fix for that
        Arrays.sort(distanceRPMTable, Comparator.comparingDouble(a -> a[0]));
        for(double[] pair : distanceRPMTable) {
            if(pair.length == 0 || pair.length == 1) {
                throw new Error("Missing a pair of distance -> RPM!!");
            }
            distanceRPMLUT.add(pair[0], pair[1]);
        }

        distanceRPMLUT.createLUT();
    }

    public double getVelocityForDist(double distance){
        double minDistance = distanceRPMTable[0][0]+.01;
        double maxDistance = distanceRPMTable[distanceRPMTable.length-1][0]-.02;
        // the above makes sure you're within 0.1 < distance < (about) 45.02
        // this is a very hacky fix because LUT doesn't like 0, or going to the exact maximum value

        double clampedDistance = Math.max(minDistance, Math.min(distance, maxDistance));
        return distanceRPMLUT.get(clampedDistance);
    }

    public boolean atRPMForDist(double distance) {
        double v= getVelocityForDist(distance);
        double tolerance = 50;
        // are we within 50 tps of wanted velocity?
        return Math.abs(getVelocity() - v) < tolerance;
    }

    public void setRPM(double v) {
        setpointRPM = v;
    }
    public double getSetpointVelocity(){
        return setpointRPM; // Geared Down
    }

    public boolean flywheelAtTargetVelocity() {
        return setpointRPM != 0 && Math.abs(fly1.getVelocity() - setpointRPM) < 50.67;
    }

    public void stop() {
        fly1.setPower(0);
        fly2.setPower(0);
    }

    @Override
    public void loop() {
        if (testMode)
            flyPIDF = new PIDFController(SHOOTER_P, 0, 0, SHOOTER_F);
        double wheel1RPM = (60 * (fly1.getVelocity() / SHOOTER_TPR));
        double output1 = flyPIDF.calculate(wheel1RPM, setpointRPM);
        fly1.setPower(output1);
        fly2.setPower(output1);
    }

    public double getVelocity() {
        return (int) ((60 * (fly1.getVelocity() / SHOOTER_TPR)) / ratio);
    }

    public static double testRPM = 1000;
    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
        if(g1.dpadUpWasPressed()) {
            testRPM += 50;
        }
        if(g1.dpadDownWasPressed()) {
            testRPM -= 5;
        }
        if(g1.cross) {
            setRPM(105);
//            fly1.setPower(.25);
//          //  fly2.setPower(1);
        } else {
            //   fly1.setPower(0);
     //   setRPM(testRPM);
      //  loop();
        }

      //  loop();

        telemetryM.addLine("Currently using " + (g1.cross ? "MAX POWER" : "RPM"));
        telemetryM.addLine("G1 / CROSS (HOLD) : Maximum power (1.0)");
        telemetryM.addLine("G1 / DPAD UP : add 5 to testRPM");
        telemetryM.addLine("G1 / DPAD UP : subtract 5 from testRPM");
        telemetryM.addData("testRPM", testRPM);
    }
}

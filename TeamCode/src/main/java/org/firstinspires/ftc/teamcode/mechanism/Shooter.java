package org.firstinspires.ftc.teamcode.mechanism;

import com.arcrobotics.ftclib.util.InterpLUT;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

import java.util.Arrays;
import java.util.Comparator;

public class Shooter extends Mechanism {
//    public static final int TESTING_SHOOTER_VELO = 845;
    public static final int TESTING_SHOOTER_VELO = 1845;
    DcMotorEx flywheelTop;
    DcMotorEx flywheelBottom;
    double setpointVelocity;
    private boolean coast = false;

    // TODO: retune with new shooter
    double[][] distanceVelocityTable = {
            {0, 1650.0},
            {30.13058603493952, 1700.0},
            {39.96349192038742, 1650.0},
            {43.99638393504309, 1800.0},
            {30.1274409546165, 1700.0},
            {43.99605856189457, 1750.0},
            {30.1388844686428, 1750.0},
    };
    InterpLUT distanceVelocityLUT;
    double ENCODER_PPR = 28.0; // https://www.gobilda.com/5203-series-yellow-jacket-motor-1-1-ratio-24mm-length-8mm-rex-shaft-6000-rpm-3-3-5v-encoder/
    public double toMotorVelocity(double rpm) {
        return (rpm*ENCODER_PPR)/60;
    }
    public double toRPM(double tps) {
        return ((tps/ ENCODER_PPR) * 60);
    }
    public Shooter(Robot robot) {
        super(robot);
        setupLUT();

        flywheelTop = hardwareMap.get(DcMotorEx.class, HardwareConstants.SHOOTER_FLYWHEEL_MOTOR_1.getId());
        flywheelBottom = hardwareMap.get(DcMotorEx.class, HardwareConstants.SHOOTER_FLYWHEEL_MOTOR_2.getId());
        setpointVelocity = 0;
        initializeMotors(flywheelTop, flywheelBottom);
        flywheelTop.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        flywheelTop.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheelBottom.setDirection(DcMotorSimple.Direction.FORWARD);

        displayTelemetry("Current (A)", this::current);
        displayTelemetry("sTarget RPM", ()->toRPM(setpointVelocity));
        displayTelemetry("sRPM", ()->toRPM(this.getVelocity()));
    }

    public double current() {
        return (flywheelTop.getCurrent(CurrentUnit.AMPS) + flywheelBottom.getCurrent(CurrentUnit.AMPS)) / 2.0;
    }

    void setupLUT() {
        // Add each dist->velo pair so FTCLib can generate LUT
        distanceVelocityLUT = new InterpLUT();

        // Inputting values into LUT must be in order, so this is a hacky fix for that
        Arrays.sort(distanceVelocityTable, Comparator.comparingDouble(a -> a[0]));
        for(double[] pair : distanceVelocityTable) {
            if(pair.length == 0 || pair.length == 1) {
                throw new Error("Missing a pair of distance -> velocity!!");
            }
            distanceVelocityLUT.add(pair[0], pair[1]);
        }

        distanceVelocityLUT.createLUT();
    }

    public double getVelocityForDist(double distance){
        double minDistance = distanceVelocityTable[0][0]+.01;
        double maxDistance = distanceVelocityTable[distanceVelocityTable.length-1][0]-.02;
        // the above makes sure you're within 0.1 < distance < (about) 45.02
        // this is a very hacky fix because LUT doesn't like 0, or going to the exact maximum value

        double clampedDistance = Math.max(minDistance, Math.min(distance, maxDistance));
        return distanceVelocityLUT.get(clampedDistance);
    }

    public boolean atVelocityForDist(double distance) {
        double v= getVelocityForDist(distance);
        double tolerance = 50;
        // are we within 50 tps of wanted velocity?
        return Math.abs(getVelocity() - v) < tolerance;
    }

    public void setVelocity(double v) {
        if(setpointVelocity == v) return;
        setpointVelocity = v;
    }
    public double getSetpointVelocity(){
        return setpointVelocity; // Geared Down
    }

    public boolean flywheelAtTargetVelocity() {
        return setpointVelocity != 0 && Math.abs(this.getVelocity() - setpointVelocity) < 50.67;
    }

    public void stop() {
        setVelocity(0);
    }

    @Override
    public void loop() {
        //if setpointvelocity ==0
            //if not coasting
                //run w/o., coast
            //setpower
        //else
            //if coasting
                //runw/, uncoast
            //setvelocity
        if(setpointVelocity == 0){
            if(!coast){
                flywheelTop.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                flywheelBottom.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                coast = true;
            }
            flywheelTop.setPower(0);
            flywheelBottom.setPower(0);
        } else {
            if(coast){
                flywheelTop.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                flywheelBottom.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                coast = false;
            }
            flywheelTop.setVelocity(setpointVelocity);
            flywheelBottom.setVelocity(setpointVelocity);
        }
    }

    public double getVelocity() {
        return (flywheelTop.getVelocity() + flywheelBottom.getVelocity()) / 2.0;
    }
    public boolean aimReady(){
        return setpointVelocity > 0 && getVelocity() >= setpointVelocity * 0.9;
    }
    double testVelocity = toMotorVelocity(1000);
    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
        if(g1.dpadUpWasPressed()) {
            testVelocity += toMotorVelocity(5);
        }
        if(g1.dpadDownWasPressed()) {
            testVelocity -= toMotorVelocity(5);
        }
        if(g1.cross) {
            flywheelTop.setPower(1);
            flywheelBottom.setPower(1);
        } else {
            setVelocity(testVelocity);
        }

        telemetryM.addLine("Currently using " + (g1.cross ? "MAX POWER" : "Velocity"));
        telemetryM.addLine("G1 / CROSS (HOLD) : Maximum power (1.0)");
        telemetryM.addLine("G1 / DPAD UP : add 5RPM to testVelocity");
        telemetryM.addLine("G1 / DPAD UP : subtract 5RPM from testVelocity");
        telemetryM.addData("testVelocity", toRPM(testVelocity));
    }
}

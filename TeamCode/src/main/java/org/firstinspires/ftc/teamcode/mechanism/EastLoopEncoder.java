package org.firstinspires.ftc.teamcode.mechanism;

import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

public class EastLoopEncoder extends Mechanism {
    private static final double NOISE_TOLERANCE = 0.05;
    private final AnalogInput encoder;
    private final double maxVoltage = 3.228; // Provided by encoder
    private final double minVoltage = 0.017;

    private double lastDeg;
    private double continuousDeg = 0.0;
    private double zeroOffsetDeg = 0.0;
    private double SUBTRACT_THIS_OFFSET = 66.2597;
    public EastLoopEncoder(HardwareMap hm, Telemetry tele) {
        super(hm, tele);
        encoder = hm.get(AnalogInput.class, HardwareConstants.TURRET_ENCODER.getId());

        lastDeg = getDegrees();
        continuousDeg = lastDeg;

        displayTelemetry("Max Voltage", encoder::getMaxVoltage);
        displayTelemetry("Cur Voltage", encoder::getVoltage);
        displayTelemetry("Total Degrees", this::getContinuousDegrees);
        displayTelemetry("Enc Degrees", this::getDegrees);
    }

    public double getDegrees() {
        double ratio = ((encoder.getVoltage() - minVoltage)  / (maxVoltage - minVoltage));
        ratio = Math.max(0.0, Math.min(1.0, ratio)); // lock to 0.0-1.0 JUST IN CASE
        return (ratio * 360.0) - SUBTRACT_THIS_OFFSET;
    }
    public double getContinuousDegrees() {
        return continuousDeg - zeroOffsetDeg;
    }
    public void resetZero() {
        zeroOffsetDeg = continuousDeg;
    }

    @Override
    public void loop() {
        double current = getDegrees();
        double delta = current - lastDeg;

        if (delta > 180.0) {
            delta -= 360.0; // Rollover counter-clockwise (e.g., 5° - 355° = -350° -> +10°)
        } else if (delta < -180.0) {
            delta += 360.0; // Rollover clockwise (e.g., 355° - 5° = 350° -> -10°)
        }
        telemetry.addLine("getDegrees: " + getDegrees());
        telemetry.addData("Delta", delta);
        telemetry.addData("lastDeg", lastDeg);
  //      if (Math.abs(delta) >= NOISE_TOLERANCE) {
            continuousDeg += delta;
    //    }
        lastDeg = current;
    }

    double lastHighest = 0;
    double lastLowest = 1;
    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM, Follower follower) {
        if(encoder.getVoltage() > lastHighest) {
            lastHighest = encoder.getVoltage();
        }
        if(encoder.getVoltage() < lastLowest) {
            lastLowest = encoder.getVoltage();
        }
        telemetry.addData("Highest", lastHighest);
        telemetry.addData("Lowest", lastLowest);
    }

}
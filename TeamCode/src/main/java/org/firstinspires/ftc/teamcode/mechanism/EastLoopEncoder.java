package org.firstinspires.ftc.teamcode.mechanism;

import com.arcrobotics.ftclib.controller.PIDFController;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

public class EastLoopEncoder extends Mechanism {
    private static final double NOISE_TOLERANCE = 0.05;
    private final AnalogInput encoder;
    private final double maxVoltage; // Provided by encoder

    private double lastDeg;
    private double continuousDeg = 0.0;
    private double zeroOffsetDeg = 0.0;
    public EastLoopEncoder(HardwareMap hm, Telemetry tele) {
        super(hm, tele);
        encoder = hm.get(AnalogInput.class, HardwareConstants.TURRET_ENCODER.getId());
        maxVoltage = encoder.getMaxVoltage();

        lastDeg = getContinuousDegrees();

        displayTelemetry("Max Voltage", encoder::getMaxVoltage);
        displayTelemetry("Cur Voltage", encoder::getVoltage);
        displayTelemetry("Total Degrees", this::getDegrees);
        displayTelemetry("Enc Degrees", this::getContinuousDegrees);
    }

    public double getContinuousDegrees() {
        return (encoder.getVoltage() / maxVoltage * 360);
    }
    public double getDegrees() {
        return continuousDeg - zeroOffsetDeg;
    }
    public void resetZero() {
        zeroOffsetDeg = continuousDeg;
    }

    @Override
    public void loop() {
        double current = getContinuousDegrees();
        double delta = current - lastDeg;

        if (delta > 180.0) {
            delta -= 360.0; // Rollover counter-clockwise (e.g., 5° - 355° = -350° -> +10°)
        } else if (delta < -180.0) {
            delta += 360.0; // Rollover clockwise (e.g., 355° - 5° = 350° -> -10°)
        }

        if (Math.abs(delta) >= NOISE_TOLERANCE) {
            continuousDeg += delta;
            lastDeg = current;
        }
    }

    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM, Follower follower) {
    }

}
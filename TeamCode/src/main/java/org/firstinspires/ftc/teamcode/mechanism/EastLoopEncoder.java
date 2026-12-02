package org.firstinspires.ftc.teamcode.mechanism;

import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

public class EastLoopEncoder extends Mechanism {
    private final AnalogInput encoder;
    private double lastDeg;
    private double continuousDeg = 0.0;
    private double delta = 0;
    private double VOLT_MIN_MEASURED = 0;
    private double VOLT_MAX_MEASURED = 1;
    public EastLoopEncoder(HardwareMap hm, Telemetry tele) {
        super(hm, tele);
        encoder = hm.get(AnalogInput.class, HardwareConstants.TURRET_ENCODER.getId());

        lastDeg = getDegrees();
        continuousDeg = lastDeg;

        displayTelemetry("Max Voltage", encoder::getMaxVoltage);
        displayTelemetry("Cur Voltage", encoder::getVoltage);
        displayTelemetry("Total Degrees", this::getContinuousDegrees);
        displayTelemetry("Enc Degrees", this::getDegrees);
        displayTelemetry("Degree Delta", ()->delta);
    }

    public double getDegrees() {
        // TODO: ensure these are good values
        double minVoltage = 0.017;
        double maxVoltage = 3.228;
        // Provided by encoder
        double ratio = ((encoder.getVoltage() - minVoltage)  / (maxVoltage - minVoltage));
        ratio = Math.max(0.0, Math.min(1.0, ratio)); // lock to 0.0-1.0 JUST IN CASE
        double SUBTRACT_THIS_OFFSET = 66.2597;
        return (ratio * 360.0) - SUBTRACT_THIS_OFFSET;
    }
    public double getContinuousDegrees() {
        return continuousDeg;
    }
    @Override
    public void loop() {
        double current = getDegrees();
        delta = current - lastDeg;

        if (delta > 180.0) {
            delta -= 360.0;
        } else if (delta < -180.0) {
            delta += 360.0;
        }

        continuousDeg += delta;
        lastDeg = current;
    }

    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM, Follower follower) {
        if(encoder.getVoltage() > VOLT_MAX_MEASURED) {
            VOLT_MAX_MEASURED = encoder.getVoltage();
        }
        if(encoder.getVoltage() < VOLT_MIN_MEASURED) {
            VOLT_MIN_MEASURED = encoder.getVoltage();
        }
        telemetry.addData("PWM Volt MAX", VOLT_MAX_MEASURED);
        telemetry.addData("PWM Volt MIN", VOLT_MIN_MEASURED);
    }

}
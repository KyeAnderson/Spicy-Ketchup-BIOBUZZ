package org.firstinspires.ftc.teamcode.mechanism;

import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.helpers.HardwareConstants;

public class Lights extends Mechanism {
    private final Servo RPMLight;
    private final Servo capacityLight;

    public Lights(Robot robot) {
        super(robot);
        RPMLight = hardwareMap.get(Servo.class, HardwareConstants.RPM_LIGHT.getId());
        capacityLight = hardwareMap.get(Servo.class, HardwareConstants.CAP_LIGHT.getId());


        displayTelemetry("RPM Light Num", RPMLight::getPosition);
        displayTelemetry("RPM Light Color", RPMLight::getPosition); // Need to add colors if used
        displayTelemetry("Capacity Light Num", capacityLight::getPosition);
        displayTelemetry("Capacity Light Color", capacityLight::getPosition); // Need to add colors if used
    }

    @Override
    public void loop() {
        if (inRPMRange()) setRPMGreen();
        else setRPMRed();
    }
    public void setRPMGreen(){
        RPMLight.setPosition(0.5); // Value not tested
    }
    public void setRPMRed(){
        RPMLight.setPosition(0.7); // Value not tested
    }
    public void stopRPMLight(){
        RPMLight.setPosition(0);
    }
    public boolean inRPMRange(){
        if (testMode) return false;
        return robot.shooter().flywheelAtTarget();
    }

    @Override
    public void test(Gamepad g1, Gamepad g2, TelemetryManager telemetryM) {
        if(g1.circleWasPressed()) setRPMRed();
        if(g1.triangleWasPressed()) setRPMGreen();
        if(g1.xWasPressed()) stopRPMLight();

        telemetryM.addLine("G1 / Circle : Red");
        telemetryM.addLine("G1 / Triangle : Green");
        telemetryM.addLine("G1 / X : Off");

    }
}

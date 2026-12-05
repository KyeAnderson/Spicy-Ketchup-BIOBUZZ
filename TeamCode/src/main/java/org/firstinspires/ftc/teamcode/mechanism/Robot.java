package org.firstinspires.ftc.teamcode.mechanism;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.helpers.SelfTelemetryProvider;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.Drawing;

import java.util.concurrent.ThreadPoolExecutor;

public class Robot extends SelfTelemetryProvider {
    private final Follower follower;
    private final Intake intake;
    private final Shooter shooter;
    private final Transfer transfer;
//    private final Flowermabob flowermabob;
    private final Hood hood;
//    private final Turret turret;
//    private final Vision vision;
//    private final Lights lights = null;
    private final HardwareMap hm;

    public Robot(HardwareMap hm) {
        this.hm = hm;
        follower = Constants.create(hm);
//        vision = new Vision(this);
        intake = new Intake(this);
        shooter = new Shooter(this);
        transfer = new Transfer(this);
        hood = new Hood(this);
//        turret = new Turret(this);
//        flowermabob = new Flowermabob(this);
//        lights = new Lights(this);
        displayTelemetry("Current Pose", follower::pose);
        displayTelemetry("!!EMPTY-Robot",()->"");
//        displayTelemetry("Vision", vision);
        displayTelemetry("Intake", intake);
        displayTelemetry("Shooter", shooter);
        displayTelemetry("Transfer", transfer);
        displayTelemetry("Hood", hood);
//        displayTelemetry("Turret", turret);
//        displayTelemetry("Flowermabob", flowermabob);
//        displayTelemetry("Lights", lights);

//        flowermabob.retract();
//        flowermabob.loop();
    }

    public HardwareMap hardwareMap() {return hm;}
    public Follower follower() {return follower;}
    public Intake intake() {return intake;}
    public Shooter shooter() {return shooter;}
    public Transfer transfer() {return transfer;}
    public Hood hood() {return hood;}
//    public Turret turret() {return turret;}
//    public Flowermabob flowermabob() {return flowermabob;}
//    public Vision vision() {return vision;}
//    public Lights lights() {return lights;} // TODO: Re-enable
    public Pose currentPose() {return follower.pose();}

    public double shooterVelocityFor(Pose target) {
        return shooter.getVelocityForDist(follower.pose().distance(target));
    }
    public void drawRobotOnPanels() {
        Drawing.drawCurrent(follower);
    }
    public void showDebugInfoOnPanels() {
        showDebugInfoOn(PanelsTelemetry.INSTANCE.getTelemetry());
    }
    public void showDebugInfoOn(Telemetry telemetry) {
        telemetry.addLine(toString());
    }
    public void showDebugInfoOn(TelemetryManager telemetryM) {
        telemetryM.getLines().addAll(toStrings());
    }

    public void loop() {
        Globals.lastPose = currentPose();

        follower.update();
//        vision.loop();
        intake.loop();
        shooter.loop();
        transfer.loop();
        hood.loop();
//        turret.loop();
//        flowermabob.loop();
//        lights.loop();
    }
}

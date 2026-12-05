package org.firstinspires.ftc.teamcode.opmode;

import com.bylazar.gamepad.Gamepad;
import com.bylazar.gamepad.GamepadManager;
import com.bylazar.gamepad.PanelsGamepad;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.helpers.Globals;
import org.firstinspires.ftc.teamcode.mechanism.Robot;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;

import java.util.List;

@TeleOp(name="Powell at League Meet 2: Hola")
public class SpicyTele extends OpMode {
    protected Robot robot;
  //  private boolean showDebugInfo = true;
    boolean usePanelsGamepad = false; // Powell's Panels LIVES ON
    private GamepadManager gamepadOneM;
    private GamepadManager gamepadTwoM;
    protected TelemetryManager telemetryM;
    List<LynxModule> allHubs;

    @Override
    public void init() {
        telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
        gamepadOneM = PanelsGamepad.INSTANCE.getFirstManager();
        gamepadTwoM = PanelsGamepad.INSTANCE.getSecondManager();
        robot = new Robot(hardwareMap);
        robot.follower().setPose(new Pose(58,10,0));

        allHubs = hardwareMap.getAll(LynxModule.class);
        for(LynxModule m : allHubs) {
            m.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        }
        telemetryM.update(telemetry);
    }

    @Override
    public void init_loop(){
        if(gamepad1.circleWasPressed()) Globals.redAlliance = !Globals.redAlliance;
        telemetry.addLine("G1 / CIRCLE : Change Alliance Color");
        telemetry.addData("Alliance color:", Globals.redAlliance? "RED" : "BLUE");
    }
    @Override
    public void loop() {
        for(LynxModule m : allHubs) {
            m.clearBulkCache();
        }
        /// DRIVE + CONTROLS
        if(usePanelsGamepad) {
            gamepad1 = gamepadOneM.getAsFTCGamepad();
            gamepad2 = gamepadTwoM.getAsFTCGamepad();
        }

        double forward = -gamepad1.left_stick_y;
        double lateral = -gamepad1.left_stick_x;
        double turn = -gamepad1.right_stick_x;

        boolean shouldIntake = gamepad1.right_bumper || gamepad2.right_bumper;
        boolean shouldReverseTransfer = gamepad1.left_bumper;
        boolean shouldReverseIntake = gamepad1.left_bumper;
        boolean shouldTransfer = gamepad1.circle || gamepad2.circle;
      //  boolean shouldToggleDebug = gamepad1.optionsWasPressed() || gamepad2.optionsWasPressed();
        boolean shouldRetractFlowermabob = gamepad1.squareWasPressed();
        boolean shouldExtendFlowermabob = gamepad1.crossWasPressed();

        boolean staticShoot = gamepad1.left_trigger > 0.8 || gamepad2.left_trigger > 0.8;
        boolean calcShoot = gamepad1.right_trigger > 0.8 || gamepad2.right_trigger > 0.8;

        boolean STOPTURRET = gamepad1.shareWasPressed();
        boolean STARTTURRET = gamepad1.optionsWasPressed();



        robot.follower().manual(forward, lateral, turn);
//        if (STOPTURRET)
//            robot.turret().stopTurret();
//        else if (STARTTURRET)
//            robot.turret().startTurret();

//        if(shouldExtendFlowermabob) robot.flowermabob().extend();
//        else if(shouldRetractFlowermabob) robot.flowermabob().retract();

        if(staticShoot) {
            robot.shooter().setVelocity(Shooter.TESTING_SHOOTER_VELO);
        } else if(gamepad1.triangle) {
            robot.shooter().setVelocity((double) -(Shooter.TESTING_SHOOTER_VELO) /2.0);
        } else if (calcShoot){
            robot.shooter().setVelocity(
                    robot.shooterVelocityFor(Globals.redBasketAudienceGoal)
            );
        }else {
            robot.shooter().stop();
        }

  /*      boolean shouldAim = gamepad2.triangle;
        if(shouldAim || staticShoot || calcShoot){
            robot.turret().setForceAim(shouldAim);
            robot.turret().targetTags();
        } else {
            robot.turret().targetZero();
        }*/

        if(shouldIntake) {
            robot.intake().intake();
        } else if(shouldReverseIntake){
            robot.intake().outtake();
        } else {
            robot.intake().stop();
        }

        if(shouldTransfer) {
            robot.transfer().transfer();
        } else if(shouldReverseTransfer) {
            robot.transfer().outtake();
        } else {
            robot.transfer().stop();
        }

  //      if(shouldToggleDebug) showDebugInfo = !showDebugInfo;

        // telemetryM / LOOP

//        if(gamepad1.touchpadWasPressed()) {
//            telemetry.speak("They call me lord verity");
//        }

//        if(showDebugInfo) {
//            robot.showDebugInfoOn(telemetryM);
//            telemetryM.addData("Goal Distance", robot.currentPose().distance(Globals.redBasketAudienceGoal));
//            telemetryM.addLine("");
//        }
  //      telemetryM.addLine("G1 OR G2 / OPTIONS : " + (showDebugInfo ? "Hide" : "Show") + " Debug Information");
        telemetryM.addLine("G1 OR G2 / RIGHT BUMPER : Intake");
        telemetryM.addLine("G2 / CROSS : Outtake");
        telemetryM.addLine("G1 OR G2 / CIRCLE : Transfer");
        telemetryM.addLine("G2 / SQUARE : Reverse Transfer");
        telemetryM.addLine("G1 OR G2 / RIGHT TRIGGER : Dynamic Shooter Velocity");
        telemetryM.addLine("G1 OR G2 / LEFT TRIGGER : Static Shooter Velocity");
        robot.drawRobotOnPanels();
        robot.loop();
        telemetryM.update(telemetry);
    }

}

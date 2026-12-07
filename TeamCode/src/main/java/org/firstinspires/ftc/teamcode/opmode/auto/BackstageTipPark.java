package org.firstinspires.ftc.teamcode.opmode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "BACKSTAGE 1 Tip + Park")
public class BackstageTipPark extends AudienceTipPark {

    @Override
    public void init() {
        super.init();
        start = p.of(59,133,270); // pods of robot is y = 11.5, x = 1 if at corner (0,0)
        scorePose = p.of(59, 133, 270);
        scoreToParkControl = p.of(62, 119, 0);
        loadingZone = p.of(11, 119, 270);

        delayMs = 18000; // Wait 18s before spinning flywheel
        spinUpDelayMs = 4000; // Wait 4 seconds after flywheel begins spinning

        robot.follower().setPose(start);
        robot.follower().update();

    }
}

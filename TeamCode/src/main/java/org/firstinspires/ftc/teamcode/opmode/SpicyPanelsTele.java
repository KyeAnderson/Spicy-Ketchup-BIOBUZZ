package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@Disabled
@TeleOp(name="Powell's Panels: Hola")
public class SpicyPanelsTele extends SpicyTele {
    @Override
    public void init() {
        super.init();
        usePanelsGamepad = true;
    }
}

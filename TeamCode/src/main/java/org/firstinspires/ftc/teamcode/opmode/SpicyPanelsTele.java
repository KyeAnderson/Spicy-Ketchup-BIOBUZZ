package org.firstinspires.ftc.teamcode.opmode;

import com.bylazar.gamepad.GamepadManager;
import com.bylazar.gamepad.PanelsGamepad;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@Disabled
@TeleOp(name="Powell's Panels: Hola")
public class SpicyPanelsTele extends SpicyTele {
    private GamepadManager gamepadOneM;
    private GamepadManager gamepadTwoM;

    @Override
    public void init() {
        super.init();
        gamepadOneM = PanelsGamepad.INSTANCE.getFirstManager();
        gamepadTwoM = PanelsGamepad.INSTANCE.getSecondManager();
    }

    @Override
    public void loop() {
        gamepad1 = gamepadOneM.getAsFTCGamepad();
        gamepad2 = gamepadTwoM.getAsFTCGamepad();
        super.loop();
    }
}

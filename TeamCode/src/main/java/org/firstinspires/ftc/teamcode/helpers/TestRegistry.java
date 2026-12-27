package org.firstinspires.ftc.teamcode.helpers;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpModeManager;
import com.qualcomm.robotcore.eventloop.opmode.OpModeRegistrar;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.internal.opmode.OpModeMeta;
//import org.firstinspires.ftc.teamcode.mechanism.Flowermabob;
//import org.firstinspires.ftc.teamcode.mechanism.Hood;
import org.firstinspires.ftc.teamcode.mechanism.Intake;
import org.firstinspires.ftc.teamcode.mechanism.Mechanism;
import org.firstinspires.ftc.teamcode.mechanism.Robot;
import org.firstinspires.ftc.teamcode.mechanism.Shooter;
import org.firstinspires.ftc.teamcode.mechanism.ShooterPIDF;
import org.firstinspires.ftc.teamcode.mechanism.Transfer;
//import org.firstinspires.ftc.teamcode.mechanism.Turret;
import org.firstinspires.ftc.teamcode.mechanism.Vision;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

public class TestRegistry {
    static class GenericTest extends OpMode {
        public Class<? extends Mechanism> mechanismClass;
        Mechanism mechanism;
        TelemetryManager telemetryM;

        public GenericTest(Class<? extends Mechanism> m) {
            super();
            this.mechanismClass = m;
        }

        @Override
        public void init() {
            Robot rob = new Robot(hardwareMap);
            telemetryM = PanelsTelemetry.INSTANCE.getTelemetry();
            try {
                mechanism = mechanismClass.getConstructor(Robot.class).newInstance(rob);
            } catch (IllegalAccessException | InstantiationException | InvocationTargetException |
                     NoSuchMethodException e) {
                telemetryM.addLine("ERROR: Failed to construct " + mechanismClass.getSimpleName());
                telemetryM.addLine(String.valueOf(e));
                telemetryM.addLine(Arrays.toString(e.getStackTrace()));
                telemetryM.update(telemetry);
                return;
            }
            telemetryM.update(telemetry);
        }

        @Override
        public void loop() {
            mechanism.loop();
            mechanism.test(gamepad1, gamepad2, telemetryM);

            telemetryM.addLine(mechanism.toString());
            telemetryM.update(telemetry);
        }

        public OpModeMeta meta() {
            return new OpModeMeta.Builder()
                    .setName("TEST: " + mechanismClass.getSimpleName())
                    .setFlavor(OpModeMeta.Flavor.TELEOP)
                    .setGroup("Tests")
                    .setSource(OpModeMeta.Source.EXTERNAL_LIBRARY)
                    .build();
        }
    }


    @OpModeRegistrar
    public static void register(OpModeManager manager) {
        if (!Globals.hideTests) {
            GenericTest[] modes = {
                    // TODO: Add more testable mechanisms
                    new GenericTest(Intake.class),
                    new GenericTest(Shooter.class),
                    new GenericTest(Transfer.class),
            //        new GenericTest(Hood.class),
            //        new GenericTest(Turret.class),
            //        new GenericTest(Flowermabob.class),
                    new GenericTest(Vision.class),
                    new GenericTest(ShooterPIDF.class)
            };

            for (GenericTest mode : modes) {
                manager.register(mode.meta(), mode);
            }
        }
    }
}
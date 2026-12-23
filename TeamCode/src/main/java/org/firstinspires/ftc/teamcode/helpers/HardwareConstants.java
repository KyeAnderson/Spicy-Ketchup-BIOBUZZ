package org.firstinspires.ftc.teamcode.helpers;

public enum HardwareConstants {
    INTAKE_MOTOR("spin"),
    TRANSFER_MOTOR("tf"),
    TRANSFER_SERVO("ts"),
    TURRET_MOTOR("tm"),
    TURRET_ENCODER("te"),
    FLOWER_SERVO_L("fs1"),
//    FLOWER_SERVO_R("fs2"), // Removed? in mk3
    BIRDIE_SERVO_L("bsl"),
    BIRDIE_SERVO_R("bsr"),
    SHOOTER_FLYWHEEL_MOTOR("fly"),
    SHOOTER_COMPRESSION_SERVO("ang"),
    VISION_LIMELIGHT("limelight"),
    LIGHTS_RPM("rpmlight"),
    LIGHTS_CAPACITY("caplight");

    //TEST_MOTOR("mtr");

    private final String id;
    HardwareConstants(String id) {
        this.id = id;
    }
    public String getId() {return id;}
}

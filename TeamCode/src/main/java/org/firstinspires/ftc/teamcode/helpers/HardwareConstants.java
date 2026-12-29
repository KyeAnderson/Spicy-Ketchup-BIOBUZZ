package org.firstinspires.ftc.teamcode.helpers;

public enum HardwareConstants {
    // active
    INTAKE_MOTOR("intake"),
    INTAKE_LIFT_SERVO("intakeLift"),
    TRANSFER_MOTOR("transfer"),
    LOLLIPOP_SERVO("lollipop"),
    TURRET_SERVO_L("turretL"),
    TURRET_SERVO_L_ENCODER("turretLE"),
    TURRET_SERVO_R("turretR"),
    TURRET_SERVO_R_ENCODER("turretRE"),
    SHOOTER_FLYWHEEL_MOTOR_1("fly1"),
    SHOOTER_FLYWHEEL_MOTOR_2("fly2"),
    BIRDIE_SERVO("birdie"),
    VISION_LIMELIGHT("limelight"),
    UNDER_LIGHT("under"),
    /// TODO: DECOMMISSIONED Please delete these.
    TURRET_MOTOR("tm"),
    TURRET_ENCODER("te"),
    FLOWER_SERVO_L("fs1"),
    BIRDIE_SERVO_L("bsl"),
    BIRDIE_SERVO_R("bsr"),
  //  SHOOTER_FLYWHEEL_MOTOR("fly"),
    HOOD_ANGLE_SERVO("ang"),
    LIGHTS_RPM("rpmlight"),
    LIGHTS_CAPACITY("caplight");

    private final String id;
    HardwareConstants(String id) {
        this.id = id;
    }
    public String getId() {return id;}
}

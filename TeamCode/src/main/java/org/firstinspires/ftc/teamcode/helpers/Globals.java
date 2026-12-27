package org.firstinspires.ftc.teamcode.helpers;

import com.pedropathing.math.Pose;

public class Globals {
    public static final double EST_TIME_TO_SCORE_ONE_POLLEN = 2400; //ms
    public static Pose lastPose;
    public static Pose redBasketAudienceGoal = new Pose(58, 54);
    public static final boolean hideTests = false;
    public static boolean redAlliance = true;
    public static double map(double value, double inMin, double inMax, double outMin, double outMax) {
        double inRange = inMax - inMin;
        if (inRange == 0.0) {
            throw new IllegalArgumentException("Input range cannot be zero.");
        }
        if(value > inMax) value = inMax;
        if(value < inMin) value = inMin;

        return outMin + ((value - inMin) / inRange) * (outMax - outMin);
    }
}

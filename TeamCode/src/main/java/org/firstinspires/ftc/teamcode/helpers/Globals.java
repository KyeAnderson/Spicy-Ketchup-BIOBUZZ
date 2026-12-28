package org.firstinspires.ftc.teamcode.helpers;

import com.pedropathing.math.Pose;

public class Globals {
    public static final double EST_TIME_TO_SCORE_ONE_POLLEN = 2400; //ms
    public static Pose lastPose;
    public static Pose redBasketAudienceGoal = new Pose(58, 54);
    public static final boolean hideTests = false;
    public static boolean redAlliance = true;
    public static final int MAX_VELO = 5000; // just a large number to max out velocity calculation
    public static double toRPM(double tps, double ePpr) {
        return (tps / ePpr) * 60.0;
    }
    public static double toTPS(double rpm, double ePpr) {
        return (rpm / 60.0) * ePpr;
    }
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

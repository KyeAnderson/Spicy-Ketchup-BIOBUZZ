package org.firstinspires.ftc.teamcode.opmode.auto;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;

public class Paths_3_Tip_Push {

    public final PoseFactory poseFactory = PoseFactory.degrees();

    public final Pose start = poseFactory.of(38, 8, 90);
    public final Pose path1 = poseFactory.of(35, 13, 90);
    public final Pose point2Start = poseFactory.of(35, 13, 90);
    public final Pose point2 = poseFactory.of(10, 70.1771, 90);
    public final Pose point2Control1 = poseFactory.of(16.4303, 41, 0);
    public final Pose point3Start = poseFactory.of(10, 70.1771, 90);
    public final Pose point3 = poseFactory.of(10, 87, 90);
    public final Pose point4 = poseFactory.of(47, 125, 90);
    public final Pose point4Control1 = poseFactory.of(28, 75, 0);
    public final Pose point4Segment1Start = poseFactory.of(47, 125, 90);
    public final Pose point4Segment1End = poseFactory.of(47, 125, 90);
    public final Pose point4Segment2Start = poseFactory.of(47, 125, 90);
    public final Pose point4Segment2End = poseFactory.of(47, 125, 90);
    public final Pose point5Start = poseFactory.of(47, 125, 90);
    public final Pose point5 = poseFactory.of(47, 131, 90);
    public final Pose point6 = poseFactory.of(18, 46, 180);
    public final Pose point6Segment1Heading = poseFactory.of(18, 46, 90);
    public final Pose point6Segment2Start = poseFactory.of(18, 46, 90);
    public final Pose point6Segment2End = poseFactory.of(18, 46, 180);
    public final Pose point6Segment3Start = poseFactory.of(18, 46, 180);
    public final Pose point6Segment3End = poseFactory.of(18, 46, 180);
    public final Pose point7Start = poseFactory.of(18, 46, 180);
    public final Pose point7 = poseFactory.of(10, 46, 180);
    public final Pose point8 = poseFactory.of(33, 17, 90);
    public final Pose point8Control1 = poseFactory.of(25.4937, 35.2088, 0);
    public final Pose point8Segment1Heading = poseFactory.of(33, 17, 180);
    public final Pose point8Segment2Start = poseFactory.of(33, 17, 180);
    public final Pose point8Segment2End = poseFactory.of(33, 17, 90);
    public final Pose point9 = poseFactory.of(8.3243, 8.3113, 270);
    public final Pose point9Segment1Start = poseFactory.of(8.3243, 8.3113, 90);
    public final Pose point9Segment1End = poseFactory.of(8.3243, 8.3113, 270);
    public final Pose point9Segment2Start = poseFactory.of(8.3243, 8.3113, 270);
    public final Pose point9Segment2End = poseFactory.of(8.3243, 8.3113, 270);
    public final Pose point10 = poseFactory.of(32.2555, 20.431, -270);
    public final Pose point10Segment1Heading = poseFactory.of(32.2555, 20.431, 270);
    public final Pose point10Segment2Start = poseFactory.of(32.2555, 20.431, -90);
    public final Pose point10Segment2End = poseFactory.of(32.2555, 20.431, 90);
    public final Pose point11 = poseFactory.of(14.5131, 96.0522, 90);

    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point3Start, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.curve(point3, point4Control1, point4).heading(Interpolator.piecewise().until(0.85, Interpolator.linear(point4Segment1Start, point4Segment1End)).until(1, Interpolator.linear(point4Segment2Start, point4Segment2End)));
    }

    public Path path5() {
        return Paths.line(point5Start, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.line(point5, point6).heading(Interpolator.piecewise().until(0.5, Interpolator.constant(point6Segment1Heading)).until(0.85, Interpolator.linear(point6Segment2Start, point6Segment2End)).until(1, Interpolator.linear(point6Segment3Start, point6Segment3End)));
    }

    public Path path7() {
        return Paths.line(point7Start, point7).linear(point7Start, point7);
    }

    public Path path8() {
        return Paths.curve(point7, point8Control1, point8).heading(Interpolator.piecewise().until(0.1, Interpolator.constant(point8Segment1Heading)).until(1, Interpolator.linear(point8Segment2Start, point8Segment2End)));
    }

    public Path path9() {
        return Paths.line(point8, point9).heading(Interpolator.piecewise().until(0.6, Interpolator.linear(point9Segment1Start, point9Segment1End)).until(1, Interpolator.linear(point9Segment2Start, point9Segment2End)));
    }

    public Path path10() {
        return Paths.line(point9, point10).heading(Interpolator.piecewise().until(0.3, Interpolator.constant(point10Segment1Heading)).until(1, Interpolator.linear(point10Segment2Start, point10Segment2End)));
    }

    public Path path11() {
        return Paths.line(point10, point11).constant(point11);
    }
}

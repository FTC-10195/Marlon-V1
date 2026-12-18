package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Subsystems.Camera.Limelight;

import pedro.Constants;
@Config
public class Localizer {
    public static Pose blueGoalLeft = new Pose(80,60,0);   // fill in from CAD
    public static Pose blueGoalRight = new Pose(80,80,0);
    public static Pose redGoalLeft = new Pose(60,80,0);
    public static Pose redGoalRight = new Pose(60,60,0);
    public static Follower follower;
    public static Pose startingPose = new Pose(72, 72, 0);
    public static Pose robotPose = startingPose;
    public static Limelight limelight = new Limelight();
    public static double limelightWeighting = 0.1;
    public static double distanceNoise = 10;
    public static double angularNoise = 0.25;
    public static double distanceFromGoal(){
        return robotPose.distance(getGoalPosition());
        //does this actually work???
    }
    public static Pose getPose(){
        return robotPose;
    }
    public static Pose getGoalPosition(){
        if (TeamColor.currentTeamColor == TeamColor.Teams.BLUE && TeamColor.currentTipOrientation == TeamColor.TipOrientation.LEFT){
            return blueGoalLeft;
        }
        if (TeamColor.currentTeamColor == TeamColor.Teams.BLUE && TeamColor.currentTipOrientation == TeamColor.TipOrientation.RIGHT){
            return blueGoalRight;
        }
        if (TeamColor.currentTeamColor == TeamColor.Teams.RED && TeamColor.currentTipOrientation == TeamColor.TipOrientation.LEFT){
            return redGoalLeft;
        }
        if (TeamColor.currentTeamColor == TeamColor.Teams.RED && TeamColor.currentTipOrientation == TeamColor.TipOrientation.RIGHT){
            return redGoalRight;
        }
        return null;
    }

    public static double angleSumForPedroCoordinates(double a1, double a2){
        if (Math.signum(a1/a2) == -1){
            double a; //negative
            double b; //positive
            if (Math.signum(a1) == -1){
                a = a1;
                b = a2;
            }else{
                a = a2;
                b = a1;
            }
            double sum = Math.abs(a) + b;
            if (Math.abs(a) < b){
                sum = sum * -1;
            }
            return sum;

        }else{
            return a1 + a2;
        }
    }
    Pose prevLimelightPose = null;
    public void sensorFusion(){
        double weight = limelightWeighting;
        if (!limelight.canSeeTag) {
            weight = 0;
            prevLimelightPose = null;
            return;
        }
        if (prevLimelightPose != null) {
            if (limelight.getLimelightPose().distance(prevLimelightPose) > distanceNoise){
                weight = 0;
            }
            if (Math.abs(limelight.getLimelightPose().heading() - prevLimelightPose.heading()) > angularNoise){
                weight = 0;
            }
        }
        prevLimelightPose = limelight.getLimelightPose();
        if (weight == 0){
            return;
        }

        double x = (limelight.getLimelightPose().x() * weight) + (follower.pose().x() * (1 - weight));
        double y = (limelight.getLimelightPose().y() * weight) + (follower.pose().y() * (1 - weight));
        double heading = angleSumForPedroCoordinates((limelight.getLimelightPose().heading() * weight), (follower.pose().heading() * (1 - weight)));
        follower.setPose(new Pose(x, y, heading));
    }
    public void update(Telemetry telemetry){
        follower.update();
        sensorFusion();
        distanceFromGoal();
        robotPose = follower.pose();
        telemetry.addData("Calculated Robot Pos:", robotPose);
    }
    public void initiate(HardwareMap hardwareMap){
        follower = Constants.create(hardwareMap);
        follower.setPose(startingPose);
        follower.update();
        limelight.initiate(hardwareMap);
    }
}

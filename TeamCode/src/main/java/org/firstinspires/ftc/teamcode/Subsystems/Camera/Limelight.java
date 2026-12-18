package org.firstinspires.ftc.teamcode.Subsystems.Camera;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.TeamColor;

public class Limelight {
    public enum Target {
        RED,
        BLUE,
        NONE;
    }
    Target currentTarget = Target.NONE;
    public Target getCurrentTarget(){
        return currentTarget;
    }
    Limelight3A limelight;
    Pose pose = new Pose(0,0);
    public void setTarget(Target target){
        currentTarget = target;
    }
    public Pose getLimelightPose(){
        return pose;
    }
    public boolean canSeeTag = false;
    public double output = 0;
    public void isIntakeFull(){

    }

    public void translateLLtoPP(Pose3D limelightPose){
        double x = limelightPose.getPosition().toUnit(DistanceUnit.INCH).y + 72;
        double y = (limelightPose.getPosition().toUnit(DistanceUnit.INCH).x * -1) + 72;
        double heading = limelightPose.getOrientation().getYaw(AngleUnit.RADIANS);
        if (heading<0){
            heading += (2 * Math.PI);
        }
        heading -= (Math.PI/2); //gay

        pose = new Pose(x,y,heading);
    }
    public void initiate(HardwareMap hardwareMap){
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();
    }
    public void update(Telemetry telemetry){
        canSeeTag = false;
        LLResult result = limelight.getLatestResult();
        if (!result.isValid()){
            output = 0;
            return;
        }
        for (int i = 0; i < result.getFiducialResults().size(); i++){
            LLResultTypes.FiducialResult fiducial = result.getFiducialResults().get(i);
            int id = fiducial.getFiducialId();
            if (TeamColor.blueIDS.contains(id) || TeamColor.redIDS.contains(id)){
                canSeeTag = true;
            }
        }
        translateLLtoPP(result.getBotpose());
        telemetry.addData("Limelight expected pose:", pose);
    }

}

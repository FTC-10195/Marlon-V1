package org.firstinspires.ftc.teamcode.Subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Localizer;
@Config

public class Turret {
    public enum States{
        AIM,
        MANUAL;
    }
    public States currentTurretState = States.AIM;
    public States getCurrentTurretState(){
        return currentTurretState;
    }
    Servo rightServo; //dominant
    Servo leftServo;
    public static double defaultPose; //set after testing
    public static double maxDegrees; //set after testing
    public static double minDegrees = 0; //this is probably true
    public static double maxPos; //set after testing

    public static double minPos; //set after testing
    private double deltaX = 0;
    private double deltaY = 0;
    private double theta = 0;
    private double heading; //radians
    private double targetRadians;

    private double targetTicks;

    public void setTurretState(States newState){
        currentTurretState = newState;
    }

    public double calculateRadiansToTicks(double radians){
        return defaultPose + Math.toDegrees(radians)/maxDegrees;
    }
    public void calculateTurretAngle(){
        deltaX = Localizer.getGoalPosition().x() - Localizer.getPose().x();
        deltaY = Localizer.getGoalPosition().y() - Localizer.getPose().y();
        theta = Math.atan2(deltaY, deltaX); //in Radians
        targetRadians = theta - heading;
        if (targetRadians > Math.PI){
            targetRadians = -((2 * Math.PI) - targetRadians);
        }
        targetTicks = calculateRadiansToTicks(targetRadians);
    }
    public void initiate(HardwareMap hardwareMap){
        rightServo = hardwareMap.servo.get("rightServo");
        leftServo = hardwareMap.servo.get("leftServo");
    }
    public void update(Telemetry telemetry){
        heading = Localizer.robotPose.heading();
        switch (currentTurretState){
            case AIM:
                calculateTurretAngle();
                if (targetTicks > maxPos){
                    targetTicks = maxPos;
                }
                if (targetTicks < minPos){
                    targetTicks = minPos;
                }
                rightServo.setPosition(targetTicks);
                leftServo.setPosition(targetTicks);
                break;
            case MANUAL:
                rightServo.setPosition(defaultPose);
                leftServo.setPosition(defaultPose);
                break;
        }
        telemetry.addData("Target Radians", targetRadians);
        telemetry.addData("Target Ticks", targetTicks);
        telemetry.addData("Target Degrees", Math.toDegrees(targetRadians));
    }
}

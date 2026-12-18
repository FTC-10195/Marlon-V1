package org.firstinspires.ftc.teamcode.Subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Localizer;
@Config
public class Flywheel {
    public enum States {
        ON,
        OFF,
        COAST,
        MANUAL;
    }

    DcMotorEx FW;
    VoltageSensor voltageSensor;
    public States currentFWState = States.OFF;
    public boolean isReady = false;
    public static double defaultPower = 0.6;
    public static double increment = 0.05;
    public double power = defaultPower;
    public static double kF;
    public static double kP;
    public double m; //set later, needs testing
    public double b; //set later, needs testing

    //create a regression line for what velocities to spin flywheel at to shoot
    public double pid(double velocity, double targetVelocity) {
        return (targetVelocity - velocity) * kP;
    }

    public double feedForward(double targetVelocity, double voltage) {
        return targetVelocity * kF * 12 / voltage;
    }

    public double bangBang(double velocity, double targetVelocity) {
        if (velocity > targetVelocity - (targetVelocity * 0.3)) {
            return 0;
        } else {
            return 1;
        }

    }

    public double velocityRegression() { //for now linear and incomplete
        double y = m * Localizer.distanceFromGoal() + b;
        return y;
    }

    public void initiate(HardwareMap hardwareMap) {
        FW = hardwareMap.get(DcMotorEx.class, "FW1");
        FW.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
    }

    public States getCurrentFWState() {
        return currentFWState;
    }

    public void update(Telemetry telemetry) {
        switch (currentFWState) {
            case COAST:
                FW.setPower(defaultPower);
                break;
            case ON:
                FW.setPower(feedForward(velocityRegression(), voltageSensor.getVoltage()) + pid(FW.getVelocity(), velocityRegression()));
                break;
            case OFF:
                FW.setPower(0);
                break;
            case MANUAL:
                FW.setPower(power);
                break;
        }

    }

    public void increase() {
        power = power + increment;
    }
    public void decrease(){
        power = power - increment;
    }
}

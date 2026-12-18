package org.firstinspires.ftc.teamcode.Subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.SwitchableLight;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@Config
public class Intake {
    public enum States {
        ON,
        OFF,
        EJECT;
    }

    DcMotorEx intakeMotor;
    DcMotorEx transferMotor;
    ColorSensor colorSensor;
    public static double intakePower = 1;
    public static double ejectPower = -0.6;
    public static int maxBalls = 4;
    public static boolean useDistanceIfAvailable = true;
    public static double maxDistanceCm = 4;
    public static double minAlpha = 150; //test and change
    public static double blueMaxRatio = 0.5;
    public static double rgMinRatio = 0.6;
    public static long minMsBetweenBalls = 100; //stops double counting also test and change this value
    public static long stopDelayMs = 150;
    public static long sampleIntervalMs = 20;
    public static boolean resetCountOnEject = true;

    public States currentIntakeState = States.OFF;

    private int ballCount = 0;
    private boolean wasPresent = false;
    private boolean stopPending = false;

    private final Timer sampleTimer = new Timer();
    private final Timer countTimer = new Timer();
    private final Timer stopTimer = new Timer();

    private int lastAlpha;
    private double lastDistanceCm = Double.NaN;

    public States getCurrentIntakeState() {
        return currentIntakeState;
    }

    public void initiate(HardwareMap hardwareMap) {
        intakeMotor = hardwareMap.get(DcMotorEx.class, "intakeMotor");
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        transferMotor = hardwareMap.get(DcMotorEx.class, "transferMotor");
        transferMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        colorSensor = hardwareMap.get(ColorSensor.class, "colorSensor");
        if (colorSensor instanceof SwitchableLight) {
            ((SwitchableLight) colorSensor).enableLight(true);
        }
        resetCount();
    }

    private boolean isBallPresent() {
        lastAlpha = colorSensor.alpha();

        if (useDistanceIfAvailable && colorSensor instanceof DistanceSensor) {
            lastDistanceCm = ((DistanceSensor) colorSensor).getDistance(DistanceUnit.CM);
            return !Double.isNaN(lastDistanceCm) && lastDistanceCm < maxDistanceCm;
        }
        lastDistanceCm = Double.NaN;
        return lastAlpha >= minAlpha;
    }

    private void updateCount() {
        if (!sampleTimer.doneWaiting()) {
            return;
        }
        sampleTimer.setWaitTime(sampleIntervalMs); //resets timer

        boolean present = isBallPresent();
        if (present && !wasPresent && !stopPending && countTimer.doneWaiting()) {
            ballCount++;
            countTimer.setWaitTime(minMsBetweenBalls);
            if (ballCount >= maxBalls) {
                stopPending = true;
                stopTimer.setWaitTime(stopDelayMs);
            }
        }
        wasPresent = present;
    }

    public void update(Telemetry telemetry) {
        if (currentIntakeState == States.ON) {
            updateCount();
        }

        if (stopPending && stopTimer.doneWaiting()) {
            currentIntakeState = States.OFF;
            stopPending = false;
        }

        switch (currentIntakeState) {
            case ON:
                intakeMotor.setPower(intakePower);
                transferMotor.setPower(intakePower);
                break;
            case OFF:
                intakeMotor.setPower(0);
                transferMotor.setPower(0);
                break;
            case EJECT:
                intakeMotor.setPower(ejectPower);
                transferMotor.setPower(ejectPower);
                break;
        }
        if (telemetry != null) {
            telemetry.addLine("INTAKE");
            telemetry.addData("State:", currentIntakeState);
            telemetry.addData("Ball count:", ballCount + " / " + maxBalls);
            telemetry.addData("Is ball present?:", wasPresent);
            telemetry.addData("Distance (cm):", lastDistanceCm);
            telemetry.addData("Alpha:", lastAlpha);
        }
    }

    public void setState(States newState) {
        if (newState == States.ON && isFull()) {
            return; //stops intake from runnig if full
        }
        if (newState == States.EJECT && resetCountOnEject) {
            resetCount();
        }
        if (newState != States.ON) {
            stopPending = false;
        }
        currentIntakeState = newState;
    }
    public int getBallCount(){
        return ballCount;
    }

    public boolean isFull(){
        return ballCount >= maxBalls;
    }
    public void resetCount(){
        ballCount = 0;
        stopPending = false;
        wasPresent = false;
    }

    //manual overrides that i may or may not actually implement in teleop
    public void addBall() {
        ballCount = Math.min(ballCount + 1, maxBalls);
    }

    public void removeBall() {
        ballCount = Math.max(ballCount - 1, 0);
    }

}

package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Localizer;
import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.Subsystems.Flywheel;
import org.firstinspires.ftc.teamcode.Subsystems.Gate;
import org.firstinspires.ftc.teamcode.Subsystems.Intake;
import org.firstinspires.ftc.teamcode.Subsystems.Turret;
import org.firstinspires.ftc.teamcode.TeamColor;

@TeleOp
public class RobotCentric extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException{
        waitForStart();
        Drivetrain drivetrain = new Drivetrain();
        drivetrain.initiate(hardwareMap);
        Intake intake = new Intake();
        intake.initiate(hardwareMap);
        Turret turret = new Turret();
        turret.initiate(hardwareMap);
        Flywheel flywheel = new Flywheel();
        flywheel.initiate(hardwareMap);
        Localizer localizer = new Localizer();
        localizer.initiate(hardwareMap);
        Gate gate = new Gate();
        gate.initiate(hardwareMap);
        if (isStopRequested()){
            return;
        }
        while (opModeIsActive()){
            //Team switching
            if (gamepad1.optionsWasPressed()){
                TeamColor.switchTeams();
            }
            //Drivetrain
            double y = -gamepad1.left_stick_y; // Remember, Y stick value is reversed
            double x = gamepad1.left_stick_x * 1.1; // Counteract imperfect strafing
            double rx = gamepad1.right_stick_x;
            //Intake
            if (gamepad1.leftTriggerWasPressed()){
                switch (intake.currentIntakeState){
                    case OFF:
                        intake.setState(Intake.States.ON);
                        break;
                    case ON:
                        intake.setState(Intake.States.OFF);
                        break;
                }
            }
            if (gamepad1.square){
                intake.setState(Intake.States.EJECT);
            }
            if (gamepad1.squareWasReleased()){
                intake.setState(Intake.States.OFF);
            }
            //Turret
            if (gamepad1.triangleWasPressed()){
                switch (turret.currentTurretState){
                    case AIM:
                        turret.setTurretState(Turret.States.MANUAL);
                        break;
                    case MANUAL:
                        turret.setTurretState(Turret.States.AIM);
                        break;
                }
            }
            //update loops
            drivetrain.update(x, y, rx);
            intake.update(telemetry);
            TeamColor.update(telemetry);
            localizer.update(telemetry);
        }
    }
}

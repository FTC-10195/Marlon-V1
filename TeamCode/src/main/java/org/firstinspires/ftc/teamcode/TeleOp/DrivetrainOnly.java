package org.firstinspires.ftc.teamcode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Subsystems.Drivetrain;

@TeleOp
public class DrivetrainOnly extends LinearOpMode{
    @Override
    public void runOpMode() throws InterruptedException{
        waitForStart();
        Drivetrain drivetrain = new Drivetrain();
        drivetrain.initiate(hardwareMap);
        if (isStopRequested()){
            return;
        }
        while (opModeIsActive()){
            if (gamepad2.circleWasPressed()){
                switch (drivetrain.currentState){
                    case FIELD_CENTRIC:
                        drivetrain.setCurrentState(Drivetrain.States.ROBOT_CENTRIC);
                        break;
                    case ROBOT_CENTRIC:
                        drivetrain.setCurrentState(Drivetrain.States.FIELD_CENTRIC);
                        break;
                }
            }
            double y = -gamepad1.left_stick_y; // Remember, Y stick value is reversed
            double x = gamepad1.left_stick_x * 1.1; // Counteract imperfect strafing
            double rx = gamepad1.right_stick_x;
            drivetrain.update(x,y,rx);
        }
    }
}

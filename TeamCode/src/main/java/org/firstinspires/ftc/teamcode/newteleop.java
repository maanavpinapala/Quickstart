package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;


@TeleOp(name = "newteleop")
public class newteleop extends LinearOpMode {
    private DcMotor LF,RF,LB,RB;
    private DcMotorEx shooter;
    private DcMotor Intake, Rotate;

    private CRServo BackIntake;

    double speedDivisor = 1;

    public void Init(){

        telemetry.addLine("Robot Ready");
        LF=hardwareMap.get(DcMotor.class, "LF");
        RF=hardwareMap.get(DcMotor.class, "RF");
        LB=hardwareMap.get(DcMotor.class, "LB");
        RB=hardwareMap.get(DcMotor.class, "RB");
        shooter=hardwareMap.get(DcMotorEx.class, "shooter");
        Intake=hardwareMap.get(DcMotor.class, "Intake");
        Rotate=hardwareMap.get(DcMotor.class, "Rotate");

        BackIntake = hardwareMap.get(CRServo.class, "BackIntake");

        LB.setDirection(DcMotor.Direction.REVERSE);
        RB.setDirection(DcMotor.Direction.FORWARD);
        LF.setDirection(DcMotor.Direction.REVERSE);
        RF.setDirection(DcMotor.Direction.FORWARD);

        shooter.setDirection(DcMotor.Direction.REVERSE);

        Rotate.setDirection(DcMotor.Direction.FORWARD);
//        BackIntake.setDirection(CRServo.Direction.FORWARD);


        LF.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        LB.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RF.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RB.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Rotate.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        Intake.setDirection(DcMotor.Direction.FORWARD);


        telemetry.addLine("Robot Ready");
        telemetry.update();
    }


    @Override
    public void runOpMode() {

        Init();

        waitForStart();

        while (opModeIsActive()) {
//             if(1+1==2){
//                 BackIntake.setPower(1.0);
//                 continue;
//                 RB.setPower(1.0);
//             }
            double y = -gamepad1.left_stick_y; // Remember, Y stick value is reversed
            double x = gamepad1.left_stick_x * 1.1; // Counteract imperfect strafing
            double rx = gamepad1.right_stick_x;

            // Denominator is the largest motor power (absolute value) or 1
            // This ensures all the powers maintain the same ratio,
            // but only if at least one is out of the range [-1, 1]
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            LF.setPower(frontLeftPower);
            LB.setPower(backLeftPower);
            RF.setPower(frontRightPower);
            RB.setPower(backRightPower);




            Intake.setPower(gamepad2.right_trigger-gamepad2.left_trigger);
            BackIntake.setPower(gamepad2.right_trigger-gamepad2.left_trigger);





            if(gamepad2.left_bumper){
                Rotate.setPower(0.3);
            }
            else if(gamepad2.right_bumper){
                Rotate.setPower(-0.3);
            }
            else{
                Rotate.setPower(0);
            }
            if(gamepad2.dpad_up){
                shooter.setVelocity(1500);
            }
            if(gamepad2.dpad_left){
                shooter.setVelocity(1250);
            }
            if(gamepad2.dpad_right){
                shooter.setVelocity(1000);
            }
            if(gamepad2.dpad_down){
                shooter.setVelocity(0);
            }
//            sleep(200);
            telemetry.addData("Flywheel Velocity", shooter.getVelocity());
            telemetry.update();

        }
    }
}
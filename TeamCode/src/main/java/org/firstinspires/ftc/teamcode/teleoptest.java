package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;


@TeleOp(name = "teleoptest")
public class teleoptest extends LinearOpMode {
    private DcMotor LF,RF,LB,RB, shooter;
    private DcMotor Intake, Rotate;
    private CRServo ShooterServo;

    private CRServo BackIntake;

    double speedDivisor = 1;

    public void Init(){

        telemetry.addLine("Robot Ready");
        LF=hardwareMap.get(DcMotor.class, "LF");
        RF=hardwareMap.get(DcMotor.class, "RF");
        LB=hardwareMap.get(DcMotor.class, "LB");
        RB=hardwareMap.get(DcMotor.class, "RB");
        shooter=hardwareMap.get(DcMotor.class, "shooter");

        Intake=hardwareMap.get(DcMotor.class, "Intake");
        Rotate=hardwareMap.get(DcMotor.class, "Rotate");

        BackIntake = hardwareMap.get(CRServo.class, "BackIntake");
        ShooterServo = hardwareMap.get(CRServo.class, "ShooterServo");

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
            double drive  = -gamepad1.left_stick_y / speedDivisor;
            double strafe =  gamepad1.left_stick_x / speedDivisor;
            double turn   =  gamepad1.right_stick_x;

            double frontLeftPower  = drive + strafe + turn / 2;
            double frontRightPower = drive - strafe - turn / 2;
            double backLeftPower   = drive - strafe + turn / 2;
            double backRightPower  = drive + strafe - turn / 2;

            LF.setPower(frontLeftPower);
            RF.setPower(frontRightPower);
            LB.setPower(backLeftPower);
            RB.setPower(backRightPower);



            if (gamepad1.a) {
                Intake.setPower(1.0);
                BackIntake.setPower(1.0);
                ShooterServo.setPower(1.0);
            }
            else if(gamepad1.y) {
                Intake.setPower(-1.0);
                BackIntake.setPower(-1.0);
                ShooterServo.setPower(-1.0);
            }
            else{
                Intake.setPower(0);
                BackIntake.setPower(0);
                ShooterServo.setPower(0);
            }

            if(gamepad1.b){
                BackIntake.setPower(1.0);
                ShooterServo.setPower(1.0);
            }
            else if(gamepad1.x){
                BackIntake.setPower(-1.0);
                ShooterServo.setPower(-1.0);
            }
            else{
                BackIntake.setPower(0);
                ShooterServo.setPower(0);
            }

            if(gamepad2.left_bumper){
                Rotate.setPower(0.3);
            }
            else if(gamepad2.right_bumper){
                Rotate.setPower(-0.3);
            }
            else{
                Rotate.setPower(0);
            }

            if(gamepad2.b){
                shooter.setPower(0.5);
            }
            else{
                shooter.setPower(0);
            }
            telemetry.update();

        }
    }
}
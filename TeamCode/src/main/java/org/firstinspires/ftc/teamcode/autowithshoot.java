package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
//chatgpt program
@Autonomous(name = "autowithshoot")
public class autowithshoot extends LinearOpMode {
    private DcMotor LF, RF, LB, RB;
    private DcMotorEx shooter;
    private DcMotor Intake, Rotate;

    private CRServo BackIntake, ShooterServo;

    public double shootervelo =0;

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
        ShooterServo = hardwareMap.get(CRServo.class, "ShooterServo");

        LB.setDirection(DcMotor.Direction.REVERSE);
        RB.setDirection(DcMotor.Direction.FORWARD);
        LF.setDirection(DcMotor.Direction.REVERSE);
        RF.setDirection(DcMotor.Direction.FORWARD);

        shooter.setDirection(DcMotor.Direction.REVERSE);
        shooter.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        shooter.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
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

        shooter.setVelocity(250 , AngleUnit.DEGREES);
        sleep(4000);
////
        shoot();
        drive_func(0.5,0,0);
        sleep(200);
        drive_func(0,0,-0.3);
        sleep(200);
        drive_func(0, -0.7, 0);
        sleep(1400);
        drive_func(0, 0, 0);
        sleep(300);

        drive_func(0.7, 0, 0);
        sleep(1900);
//        readyforshoot();

    }
    //drive_func(0.5, 0, 0)   forward
    //drive_func(-1, 0,0)   backward
    //drive_func(0, 0, -1~1) turn


    public void drive_func(double drive, double strafe, double turn) {
        double frontLeftPower = drive + strafe + turn / 2;
        double frontRightPower = drive - strafe - turn / 2;
        double backLeftPower = drive - strafe + turn / 2;
        double backRightPower = drive + strafe - turn / 2;

        LF.setPower(frontLeftPower);
        RF.setPower(frontRightPower);
        LB.setPower(backLeftPower);
        RB.setPower(backRightPower);
    }
    public void readyforshoot(){
        shooter.setVelocity(250, AngleUnit.DEGREES);
        sleep(3000);
    }
    public void getball(int time){
        Intake.setPower(-1);
        BackIntake.setPower(-1);
        ShooterServo.setPower(1);
        sleep(time);
        Intake.setPower(0);
        BackIntake.setPower(0);
        ShooterServo.setPower(0);

    }
    public void shoot(){
//        readyforshoot();
        getball(1200);
        readyforshoot();
        getball(1000);
        readyforshoot();
        getball(1000);

        shooter.setVelocity(0, AngleUnit.DEGREES);
    }
}
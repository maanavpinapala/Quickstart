package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.intellij.lang.annotations.Flow;

import dev.nextftc.control.ControlSystem;
import dev.nextftc.control.KineticState;

@Config
@TeleOp(name = "newteleop")
public class newteleop extends LinearOpMode {
    private DcMotor LF,RF,LB,RB;
    public static double p=0.5,i=0.005,d=0;
    public static double v=0,a=0,s=0;
    private ControlSystem cs;
    private DcMotorEx flywheel;
    public static double targetTicksPerSecond=800;
    private DcMotor Intake, Rotate;

    private CRServo ShooterServo;
    private Servo FlowerServo;

    double speedDivisor = 1;
    public static int highvel=1300,lowvel=1100,midvel=1200;

    public void Init(){

        telemetry.addLine("Robot Ready");
        LF=hardwareMap.get(DcMotor.class, "LF");
        RF=hardwareMap.get(DcMotor.class, "RF");
        LB=hardwareMap.get(DcMotor.class, "LB");
        RB=hardwareMap.get(DcMotor.class, "RB");
        Intake=hardwareMap.get(DcMotor.class, "Intake");
        Rotate=hardwareMap.get(DcMotor.class, "Rotate");

        ShooterServo = hardwareMap.get(CRServo.class, "ShooterServo");
        flywheel = hardwareMap.get(DcMotorEx.class,"shooter");
        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setDirection(DcMotor.Direction.REVERSE);
        flywheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        cs =  ControlSystem.builder()
                .velPid(p, i, d)
                //.basicFF(v,a,s)
                .build();
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        FlowerServo = hardwareMap.get(Servo.class, "flowerservo");
        FlowerServo.setDirection(Servo.Direction.REVERSE);
        LB.setDirection(DcMotor.Direction.REVERSE);
        RB.setDirection(DcMotor.Direction.FORWARD);
        LF.setDirection(DcMotor.Direction.REVERSE);
        RF.setDirection(DcMotor.Direction.FORWARD);

        Rotate.setDirection(DcMotor.Direction.FORWARD);
        ShooterServo.setDirection(CRServo.Direction.REVERSE);


        LF.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        LB.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RF.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RB.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Rotate.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        Intake.setDirection(DcMotor.Direction.FORWARD);
        targetTicksPerSecond=0;

        telemetry.addLine("Robot Ready");
        telemetry.update();
    }


    @Override
    public void runOpMode() {

        Init();
        int t=0;
        waitForStart();
        double pos=0.5;
        while (opModeIsActive()) {
//             if(1+1==2){
//                 FlowerServo.setPosition(1);
//                 sleep(2000);
//                 FlowerServo.setPosition(0);
//                 sleep(2000);
//                 continue;
//             }
            shoot();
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


            getball(-gamepad2.right_trigger+gamepad2.left_trigger);


            if(gamepad2.b){
                pos=0;
            }
            else if(gamepad2.a){
                pos=0.2;
            }
            else if(gamepad2.x){
                pos=0.5;
            }
            FlowerServo.setPosition(pos);

            if(gamepad2.left_stick_x<0){
                Rotate.setPower(0.3);
            }
            else if(gamepad2.left_stick_x>0){
                Rotate.setPower(-0.3);
            }
            else{
                Rotate.setPower(0);
            }
            if(gamepad2.dpad_up){
                targetTicksPerSecond=highvel;
            }
            if(gamepad2.dpad_left){
                targetTicksPerSecond=lowvel;
            }
            if(gamepad2.dpad_right){
                targetTicksPerSecond=midvel;
            }
            if(gamepad2.dpad_down){
                targetTicksPerSecond=0;
            }
//            sleep(200);
            telemetry.update();

        }
    }
    public void getball(double pow){
        Intake.setPower(gamepad2.right_trigger-gamepad2.left_trigger);
//        BackIntake.setPower(gamepad2.right_trigger-gamepad2.left_trigger);
        ShooterServo.setPower(gamepad2.right_trigger-gamepad2.left_trigger);
    }
    public void shoot(){
        double output,output2=0;
        if(targetTicksPerSecond!=0) {
            cs.setGoal(new KineticState(0, targetTicksPerSecond));
            KineticState current = new KineticState(flywheel.getCurrentPosition(), Math.abs(flywheel.getVelocity()));
            output = cs.calculate(current);
            output2 = cs.calculate();
        }
        else{
            output=0;
        }
        flywheel.setPower(output);
        telemetry.addData("motor current speed",Math.abs(flywheel.getVelocity()));
        telemetry.addData("target",targetTicksPerSecond);
        telemetry.addData("output",output);
        telemetry.addData("output2",output2);
    }
}
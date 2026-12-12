package org.firstinspires.ftc.teamcode.autoplay;

import static com.pedropathing.api.Paths.*;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import dev.nextftc.control.ControlSystem;
import dev.nextftc.control.KineticState;

@Autonomous(name="pedroauto")
public class pedroauto extends LinearOpMode {

    public static double p=0.5,i=0.005,d=0;
    public static double v=0,a=0,s=0;
    private ControlSystem cs;
    private DcMotorEx flywheel;
    public static double targetTicksPerSecond=1200;
    private DcMotor Intake, Rotate;

    private CRServo BackIntake,ShooterServo;

    double speedDivisor = 1;

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(63, 8, 90);
    private final Pose path1 = poseFactory.of(21.6076, 8, 180);
    private final Pose path1Control1 = poseFactory.of(43.1578, 33.0645, 0);
    private final Pose point2 = poseFactory.of(8, 8, 180);
    private final Pose point3Start = poseFactory.of(8, 8, 180);
    private final Pose point3 = poseFactory.of(63, 133, 270);
    private final Pose point3Control1 = poseFactory.of(21.2026, 88.3266, 0);
    private final Pose point4Start = poseFactory.of(63, 133, 270);
    private final Pose point4 = poseFactory.of(47.3456, 130.8938, 90);
    private final Pose point4Control1 = poseFactory.of(54.6261, 110.0514, 0);
    private final Pose point5Start = poseFactory.of(47.3456, 130.8938, 90);
    private final Pose point5 = poseFactory.of(63, 133, 270);
    private final Pose point5Control1 = poseFactory.of(54.63, 110.05, 0);
    private final Pose point6 = poseFactory.of(8.698, 114.08, 270);
    private final Pose point6Control1 = poseFactory.of(37.2352, 105.4495, 0);


    public void Init(){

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

        BackIntake = hardwareMap.get(CRServo.class, "BackIntake");


        Rotate.setDirection(DcMotor.Direction.FORWARD);
        ShooterServo.setDirection(CRServo.Direction.REVERSE);

        Intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Rotate.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        Intake.setDirection(DcMotor.Direction.FORWARD);
        targetTicksPerSecond=0;

    }

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                shoot_ball(),
                follow(follower, path1()),
                instant(()->getball(1.0)),
                follow(follower, path2()),
                waitMs(500),
                instant(()->getball(0.0)),
                follow(follower, path3()),
                shoot_ball(),
                follow(follower, path4()),
                collect_flower(4),
                follow(follower, path5()),
                shoot_ball(),
                follow(follower, path6())
        );
    }
    public Command shoot_ball(){
        return sequential(
                instant(()->shoot(targetTicksPerSecond)),
                instant(()->getball(1.0)),
                waitMs(500),
                instant(()->getball(0)),
                waitMs(300),//first ball

                instant(()->getball(1.0)),
                waitMs(500),
                instant(()->getball(0)),
                waitMs(300),//second ball

                instant(()->getball(1.0)),
                waitMs(500),
                instant(()->getball(0)),
                waitMs(300),//third ball

                instant(()->getball(1.0)),
                waitMs(500),
                instant(()->getball(0)),//fourth ball
                instant(()->shoot(0))
        );
    }
    public void getball(double pow){
        Intake.setPower(pow);
        BackIntake.setPower(pow);
        ShooterServo.setPower(pow);
    }
    public void getball1(double pow){
        Intake.setPower(pow);
        BackIntake.setPower(pow);
        ShooterServo.setPower(pow);
    }
    public Command ready_shoot(double time){
        return sequential(
                instant(()->getball(1.0)),
                waitMs(time*1000),
                instant(()-> getball(0))
        );
    }
    public Command collect_flower(double time){
        return sequential(
                instant(()->getball1(1.0)),
                waitMs(time*1000),
                instant(()-> getball1(0))
        );
    }
    public void shoot(double target){
        double output,output2=0;
        if(target!=0) {
            cs.setGoal(new KineticState(0, target));
            KineticState current = new KineticState(flywheel.getCurrentPosition(), Math.abs(flywheel.getVelocity()));
            output = cs.calculate(current);
            output2 = cs.calculate();
        }
        else{
            output=0;
        }
        flywheel.setPower(output);
        telemetry.addData("motor current speed",Math.abs(flywheel.getVelocity()));
        telemetry.addData("target",target);
        telemetry.addData("output",output);
        telemetry.addData("output2",output2);
    }
    @Override
    public void runOpMode() {
        Init();
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.line(path1, point2).constant(point2);
    }

    public Path path3() {
        return Paths.curve(point3Start, point3Control1, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.curve(point4Start, point4Control1, point4).linear(point4Start, point4);
    }

    public Path path5() {
        return Paths.curve(point5Start, point5Control1, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.curve(point5, point6Control1, point6).constant(point6);
    }
}

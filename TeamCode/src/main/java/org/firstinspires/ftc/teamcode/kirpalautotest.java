
package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "kirpalautotest", group = "Autonomous")
public class kirpalautotest extends LinearOpMode {

    private DcMotor LF, RF, LB, RB;
    private DcMotorEx shooter;
    private DcMotor Intake, Rotate;
    private CRServo ShooterServo;

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 90);

    private final Pose path1 = poseFactory.of(
            120.1991, 52.8113, 90
    );

    private final Pose path1Control1 = poseFactory.of(
            48.382, 56.1096, 0
    );

    private final Pose path1Control2 = poseFactory.of(
            128.1798, 7.206, 0
    );

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, path1())
        );
    }

    // Hardware initialization
    public void Init() {

        LF = hardwareMap.get(DcMotor.class, "LF");
        RF = hardwareMap.get(DcMotor.class, "RF");
        LB = hardwareMap.get(DcMotor.class, "LB");
        RB = hardwareMap.get(DcMotor.class, "RB");

        shooter = hardwareMap.get(DcMotorEx.class, "shooter");

        Intake = hardwareMap.get(DcMotor.class, "Intake");
        Rotate = hardwareMap.get(DcMotor.class, "Rotate");

        ShooterServo = hardwareMap.get(CRServo.class, "ShooterServo");

        // Motor directions
        LB.setDirection(DcMotor.Direction.REVERSE);
        RB.setDirection(DcMotor.Direction.FORWARD);

        LF.setDirection(DcMotor.Direction.REVERSE);
        RF.setDirection(DcMotor.Direction.FORWARD);

        shooter.setDirection(DcMotor.Direction.REVERSE);

        Rotate.setDirection(DcMotor.Direction.FORWARD);
        Intake.setDirection(DcMotor.Direction.FORWARD);

        // Shooter encoder
        shooter.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Zero power behavior
        LF.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        LB.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RF.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        RB.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        Intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Rotate.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addLine("Robot Ready");
        telemetry.update();
    }

    @Override
    public void runOpMode() {

        Scheduler.reset();

        // Initialize hardware
        Init();

        // Initialize Pedro Pathing
        follower = Constants.create(hardwareMap);

        follower.setPose(start);
        follower.update();

        telemetry.addLine("Robot Ready");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        //Intake.setPower(-1);
        //BackIntake.setPower(-1);
        //ShooterServo.setPower(1);


        // Start autonomous
        schedule(autoRoutine());


        while (opModeIsActive()) {


            Intake.setPower(-1);
            ShooterServo.setPower(1);
            shooter.setVelocity(250 , AngleUnit.DEGREES);
            sleep(2000);

            // Update Pedro Pathing
            follower.update();

            // Execute Ivy commands
            Scheduler.execute();

            // Position telemetry
            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {

                telemetry.addData(
                        "Current path distance remaining",
                        follower.distanceToEndpoint()
                );

                telemetry.addData(
                        "Path number",
                        follower.pathIndex()
                );
            }

            telemetry.update();
        }

        // Stop shooter when autonomous ends
        shooter.setVelocity(0);
    }

        // Pedro Pathing curve
        public Path path1 () {

            return Paths.curve(
                    start,
                    path1Control1,
                    path1Control2,
                    path1
            ).linear(start, path1);
        }

}

package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.intakeindex;

import static com.pedropathing.api.Paths.line;


// to the java gods that might be looking down upon this code, I am deeply sorry for the crimes against java commited in this code. Please bless team code and make pedro work.

@Autonomous(name = "Barlow Code", group = "Auto")
public class crapBarlowCodeThatMightFixEverythingButAlsoMightMakeEverythingWorse extends LinearOpMode {
    private static final int RED_LIMELIGHT_PIPELINE = 0;
    private static final long TARGET_WAIT_MS = 2500;
    private static final long PATH_TIMEOUT_MS = 10000;
    private static final long FLYWHEEL_SPINUP_MS = 1700;
    private static final long FEED_TIME_MS = 500;
    private static final double INTAKE_POWER = -1.0;
    private static final double INDEX_POWER = 1.0;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose startPose = poseFactory.of(56.0, 8.0, 90.0);
    private final Pose path1Pose = poseFactory.of(56.3323, 23.5168, 180.0);
    private final Pose point2Start = poseFactory.of(56.3323, 23.5168, 180.0);
    private final Pose point2 = poseFactory.of(23.2471, 3.6007, 180.0);
    private final Pose point3 = poseFactory.of(6.7921, 3.8541, 179.1177);
    private final Pose point4Start = poseFactory.of(6.7921, 3.8541, 180.0);
    private final Pose point4 = poseFactory.of(56.3591, 7.5371, 90.0);
    private final Pose point5 = poseFactory.of(5.0927, 91.698, -58.6524);

    @Override
    public void runOpMode() {
        Follower follower = Constants.create(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);
        shooter.setLimelightPipeline(RED_LIMELIGHT_PIPELINE);
        intakeindex transfer = new intakeindex(hardwareMap);

        Servo intake1 = hardwareMap.get(Servo.class, "intake1");
        Servo intake2 = hardwareMap.get(Servo.class, "intake2");
        Servo flower1 = hardwareMap.get(Servo.class, "flower1");
        Servo flower2 = hardwareMap.get(Servo.class, "flower2");

        follower.setPose(startPose);
        follower.update();

        Path path1 = line(startPose, path1Pose).linear(startPose, path1Pose);
        Path path2 = line(point2Start, point2).linear(point2Start, point2);
        Path path3 = line(point2, point3).tangent();
        Path path4 = line(point4Start, point4).linear(point4Start, point4);
        Path path5 = line(point4, point5).reverseTangent();
        Path returnPath = line(point5, startPose).linear(point5, startPose);

        telemetry.addData("Status", "Ready");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) {
            return;
        }

        deployServos(intake1, intake2, flower1, flower2);

        // Keep the intake running from the first shot through the pickup route and return.
        transfer.intake(-INTAKE_POWER);
        shootPreload(shooter, transfer);

        followPath(follower, path1, "Path 1");
        shoot(shooter);
        followPath(follower, path2, "Path 2");
        followPath(follower, path3, "Path 3");
        shoot(shooter);
        followPath(follower, path4, "Path 4");
        followPath(follower, path5, "Path 5");
        followPath(follower, returnPath, "Returning to start");

        shootPreload(shooter, transfer);

        follower.hold(startPose);
        while (opModeIsActive()) {
            follower.update();

            Pose robotPose = follower.pose();
            telemetry.addData("Status", "Holding start position");
            telemetry.addData("X", robotPose.x());
            telemetry.addData("Y", robotPose.y());
            telemetry.addData("Heading", Math.toDegrees(robotPose.heading()));
            telemetry.update();
        }
    }

    private void deployServos(
            Servo intake1,
            Servo intake2,
            Servo flower1,
            Servo flower2
    ) {
        // Equivalent to the teleop endpoint positions, expressed as valid servo values.
        intake1.setPosition(1.0);
        intake2.setPosition(0.0);
        flower1.setPosition(1.0);
        flower2.setPosition(0.0);
    }

    private void shootPreload(Shooter shooter, intakeindex transfer) {
        ElapsedTime targetWaitTimer = new ElapsedTime();
        double flywheelRPM = -1.0;

        while (opModeIsActive() && targetWaitTimer.milliseconds() < TARGET_WAIT_MS) {
            flywheelRPM = shooter.flywheelRPMFromLatestTarget();
            if (flywheelRPM >= 0.0) {
                break;
            }

            telemetry.addData("Status", "Waiting for red Limelight target");
            telemetry.addData("Pipeline", RED_LIMELIGHT_PIPELINE);
            telemetry.update();
            sleep(20);
        }

        if (!opModeIsActive() || flywheelRPM < 0.0) {
            telemetry.addData("Status", "No valid target; shot skipped");
            telemetry.update();
            stopShooter(shooter, transfer);
            return;
        }

        telemetry.addData("Status", "Spinning up flywheel");
        telemetry.addData("Pipeline", RED_LIMELIGHT_PIPELINE);
        telemetry.addData("Flywheel RPM", flywheelRPM);
        telemetry.update();

       // shooter.setFlywheelRPM(flywheelRPM);
        //sleep(FLYWHEEL_SPINUP_MS);

        if (!opModeIsActive()) {
            stopShooter(shooter, transfer);
            return;
        }

        telemetry.addData("Status", "Feeding indexer");
        telemetry.addData("Intake power", INTAKE_POWER);
        telemetry.addData("Index power", INDEX_POWER);
        telemetry.update();

        transfer.intake(INTAKE_POWER);
        transfer.index(INDEX_POWER);
        sleep(FEED_TIME_MS);

        stopShooter(shooter, transfer);
    }

    void shoot(Shooter shooter){
        double flywheelRPM = 4000;
        intakeindex.index(0);
        shooter.setFlywheelRPM(flywheelRPM);
        sleep(3000);
        intakeindex.index(1);
        sleep(3000);
        shooter.setFlywheelRPM(0);
    }

    private void stopShooter(Shooter shooter, intakeindex transfer) {
        shooter.setFlywheelRPM(0.0);
        // Leave the intake running; only the flywheel and indexer stop after shooting.
        transfer.index(0.0);
    }

    private void followPath(Follower follower, Path path, String statusLabel) {
        ElapsedTime pathTimer = new ElapsedTime();
        follower.follow(path);

        while (opModeIsActive()
                && follower.isBusy()
                && pathTimer.milliseconds() < PATH_TIMEOUT_MS) {
            follower.update();

            Pose robotPose = follower.pose();
            telemetry.addData("Status", statusLabel);
            telemetry.addData("X", robotPose.x());
            telemetry.addData("Y", robotPose.y());
            telemetry.addData("Heading", Math.toDegrees(robotPose.heading()));
            telemetry.addData("Remaining distance", follower.distanceToEndpoint());
            telemetry.addData("Path time", pathTimer.milliseconds());
            telemetry.update();
        }

        if (opModeIsActive() && follower.isBusy()) {
            telemetry.addData("Status", statusLabel + " timed out; continuing");
            telemetry.update();
            follower.stop();
        }
    }
}

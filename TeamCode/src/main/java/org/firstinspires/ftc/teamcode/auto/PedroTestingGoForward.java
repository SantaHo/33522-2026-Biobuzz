package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.intakeindex;

import static com.pedropathing.api.Paths.line;

@Autonomous(name = "PedroTest", group = "Auto")
public class PedroTestingGoForward extends LinearOpMode {
    private static final double FLYWHEEL_POWER = 0.65;
    private static final double INTAKE_POWER = -1.0;
    private static final double INDEX_POWER = 1.0;
    private static final long FLYWHEEL_SPINUP_MS = 1700;
    private static final long FEED_TIME_MS = 500;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose startPose = poseFactory.of(56, 8, 90);
    private final Pose endPose = poseFactory.of(57, 83, 270);
    private final Pose returnSidewaysPose = poseFactory.of(56, 8, 0);

    @Override
    public void runOpMode() {
        Follower follower = Constants.create(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);
        intakeindex transfer = new intakeindex(hardwareMap);

        follower.setPose(startPose);
        follower.update();

        Path forwardPath = line(startPose, endPose).linear(startPose, endPose);
        Path returnSidewaysPath = line(endPose, returnSidewaysPose)
                .linear(endPose, returnSidewaysPose);

        telemetry.addData("Status", "Ready");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) {
            return;
        }

        shootPreload(shooter, transfer);

        follower.follow(forwardPath);
        followWhileBusy(follower, "Following forward path");

        follower.follow(returnSidewaysPath);
        followWhileBusy(follower, "Sideways back");

        follower.hold(returnSidewaysPose);

        while (opModeIsActive()) {
            follower.update();

            Pose robotPose = follower.pose();
            telemetry.addData("Status", "Holding final position");
            telemetry.addData("X", robotPose.x());
            telemetry.addData("Y", robotPose.y());
            telemetry.addData("Heading", Math.toDegrees(robotPose.heading()));
            telemetry.update();
        }
    }

    private void shootPreload(Shooter shooter, intakeindex transfer) {
        telemetry.addData("Status", "Spinning up shooter");
        telemetry.update();

        shooter.setFlywheelPower(FLYWHEEL_POWER);
        sleep(FLYWHEEL_SPINUP_MS);

        if (!opModeIsActive()) {
            stopShooter(shooter, transfer);
            return;
        }

        telemetry.addData("Status", "Feeding preload");
        telemetry.update();

        transfer.intake(INTAKE_POWER);
        transfer.index(INDEX_POWER);
        sleep(FEED_TIME_MS);

        stopShooter(shooter, transfer);
    }

    private void stopShooter(Shooter shooter, intakeindex transfer) {
        shooter.setFlywheelPower(0);
        transfer.stopintake();
        transfer.index(0);
    }

    private void followWhileBusy(Follower follower, String statusLabel) {
        while (opModeIsActive() && follower.isBusy()) {
            follower.update();

            Pose robotPose = follower.pose();
            telemetry.addData("Status", statusLabel);
            telemetry.addData("X", robotPose.x());
            telemetry.addData("Y", robotPose.y());
            telemetry.addData("Heading", Math.toDegrees(robotPose.heading()));
            telemetry.addData("Remaining distance", follower.distanceToEndpoint());
            telemetry.update();
        }
    }
}

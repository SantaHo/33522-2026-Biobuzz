package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import static com.pedropathing.api.Paths.line;

@Autonomous(name = "PedroTest", group = "Auto")
public class PedroTestingGoForward extends LinearOpMode {
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose startPose = poseFactory.of(56, 8, 90);
    private final Pose endPose = poseFactory.of(57, 83, 270);
    // Back to (56, 8), facing sideways (0 degrees; change to 180 if facing the opposite way)
    private final Pose returnSidewaysPose = poseFactory.of(56, 8, 0);

    @Override
    public void runOpMode() {
        Follower follower = Constants.create(hardwareMap);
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
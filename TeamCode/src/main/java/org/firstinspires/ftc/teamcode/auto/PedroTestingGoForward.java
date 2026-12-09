package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import static com.pedropathing.api.Paths.line;

@Autonomous(name = "Pedro Testing Go Forward", group = "Auto")
public class PedroTestingGoForward extends LinearOpMode {
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose startPose = poseFactory.of(56, 8, 90);
    private final Pose endPose = poseFactory.of(57, 83, 270);

    @Override
    public void runOpMode() {
        Follower follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();

        Path forwardPath = line(startPose, endPose).linear(startPose, endPose);

        telemetry.addData("Status", "Ready");
        telemetry.addData("Start X", startPose.x());
        telemetry.addData("Start Y", startPose.y());
        telemetry.addData("End X", endPose.x());
        telemetry.addData("End Y", endPose.y());
        telemetry.update();

        waitForStart();

        if (isStopRequested()) {
            return;
        }

        follower.follow(forwardPath);

        while (opModeIsActive() && follower.isBusy()) {
            follower.update();

            Pose robotPose = follower.pose();
            telemetry.addData("Status", "Following path");
            telemetry.addData("X", robotPose.x());
            telemetry.addData("Y", robotPose.y());
            telemetry.addData("Heading", Math.toDegrees(robotPose.heading()));
            telemetry.addData("Remaining distance", follower.distanceToEndpoint());
            telemetry.update();
        }

        follower.hold(endPose);

        while (opModeIsActive()) {
            follower.update();

            Pose robotPose = follower.pose();
            telemetry.addData("Status", "Holding end position");
            telemetry.addData("X", robotPose.x());
            telemetry.addData("Y", robotPose.y());
            telemetry.addData("Heading", Math.toDegrees(robotPose.heading()));
            telemetry.update();
        }
    }
}

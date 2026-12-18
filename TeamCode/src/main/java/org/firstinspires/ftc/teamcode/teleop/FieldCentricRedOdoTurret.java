package org.firstinspires.ftc.teamcode.teleop;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@TeleOp(name = "RED Field Centric Odo Turret", group = "TeleOp")
public class FieldCentricRedOdoTurret extends LinearOpMode {
    private static final int RED_LIMELIGHT_PIPELINE = 1;

    // FTC field center in Pedro field coordinates, in inches.
    private static final double FIELD_CENTER_X = 72.0;
    private static final double FIELD_CENTER_Y = 72.0;

    // goBILDA 6000 RPM motor: 28 encoder counts per motor revolution.
    private static final double TURRET_MOTOR_TICKS_PER_REVOLUTION = 28.0;
    // 37-tooth motor gear drives a 165-tooth turret gear.
    private static final double TURRET_MOTOR_REVS_PER_OUTPUT_REV = 165.0 / 37.0;
    private static final double TURRET_TICKS_PER_DEGREE =
            TURRET_MOTOR_TICKS_PER_REVOLUTION
                    * TURRET_MOTOR_REVS_PER_OUTPUT_REV / 360.0;
    // The turret travels about 62 motor counts over 180 degrees with the 37:165 gearing.
    private static final double TURRET_KP = 0.05;
    private static final double TURRET_MIN_POWER = 0.18;
    private static final double TURRET_MAX_POWER = 0.60;
    private static final double TURRET_POWER_SIGN = -1.0;
    private static final double TURRET_MAX_ANGLE_DEGREES = 220;
    private static final int TURRET_POSITION_DEADBAND = 1;

    private static final double IDLE_FLYWHEEL_RPM = Shooter.MAX_FLYWHEEL_RPM * 0.40;

    private Follower follower;
    private Shooter shooter;
    private DcMotor intake;
    private DcMotor index;
    private DcMotor turret;
    private Limelight3A limelight;
    private Servo hood;
    private Servo intake1;
    private Servo intake2;
    private Servo flower1;
    private Servo flower2;

    private int turretStartEncoder;

    @Override
    public void runOpMode() {
        follower = Constants.create(hardwareMap);
        follower.setPose(Pose.zero());

        intake = hardwareMap.get(DcMotor.class, "intake");
        index = hardwareMap.get(DcMotor.class, "index");
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        index.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        turret = hardwareMap.get(DcMotor.class, "turret");
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        turretStartEncoder = turret.getCurrentPosition();

        shooter = new Shooter(hardwareMap);
        shooter.setLimelightPipeline(RED_LIMELIGHT_PIPELINE);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.start();

        hood = hardwareMap.get(Servo.class, "hood");
        hood.setDirection(Servo.Direction.REVERSE);
        intake1 = hardwareMap.get(Servo.class, "intake1");
        intake2 = hardwareMap.get(Servo.class, "intake2");
        flower1 = hardwareMap.get(Servo.class, "flower1");
        flower2 = hardwareMap.get(Servo.class, "flower2");

        telemetry.addData("Status", "Ready");
        telemetry.addData("Turret start encoder", turretStartEncoder);
        telemetry.update();

        waitForStart();

        if (isStopRequested()) {
            return;
        }

        deployServos();

        while (opModeIsActive()) {
            DrivePowers powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x,
                    follower.pose().heading()
            );
            ManualDrive.driveOrHold(follower, powers);
            follower.update();

            Pose robotPose = follower.pose();
            updateIntake();
            updateIndexer();
            updateFlywheel();
            updateTurret(robotPose);

            telemetry.addData("Status", "Running");
            telemetry.addData("Robot X", robotPose.x());
            telemetry.addData("Robot Y", robotPose.y());
            telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
            telemetry.addData("Turret Encoder", turret.getCurrentPosition());
            telemetry.update();
        }

        turret.setPower(0.0);
        shooter.setFlywheelRPM(0.0);
        intake.setPower(0.0);
        index.setPower(0.0);
    }

    private void deployServos() {
        intake1.setPosition(1.0);
        intake2.setPosition(0.0);
        flower1.setPosition(1.0);
        flower2.setPosition(0.0);
    }

    private void updateIntake() {
        if (gamepad1.b) {
            intake.setPower(-1.0);
        } else if (gamepad1.x) {
            intake.setPower(1.0);
        } else {
            intake.setPower(0.0);
        }
    }

    private void updateIndexer() {
        if (gamepad2.x) {
            index.setPower(1.0);
        } else if (gamepad2.a) {
            index.setPower(-0.5);
        } else {
            index.setPower(0.0);
        }
    }

    private void updateFlywheel() {
        LLResult result = limelight.getLatestResult();
        boolean hasValidTarget = result != null && result.isValid();

        double interpolatedRPM = shooter.flywheelRPMFromLatestTarget();
        double commandedRPM = hasValidTarget && interpolatedRPM >= 0.0
                ? interpolatedRPM
                : IDLE_FLYWHEEL_RPM;

        shooter.setFlywheelRPM(commandedRPM);
        telemetry.addData("Target visible", hasValidTarget);
        telemetry.addData("Flywheel RPM", commandedRPM);
    }

    private void updateTurret(Pose robotPose) {
        // Use Pedro's current x/y position and heading to aim at field center.
        // turretStartEncoder is the encoder-zero reference captured at startup,
        // so this angle is relative to the turret's centered starting direction.
        double angleToFieldCenter = Math.atan2(
                FIELD_CENTER_Y - robotPose.y(),
                FIELD_CENTER_X - robotPose.x()
        );
        double turretAngleFromStart = Math.toDegrees(
                normalizeRadians(angleToFieldCenter - robotPose.heading())
        );
        turretAngleFromStart = clip(
                turretAngleFromStart,
                -TURRET_MAX_ANGLE_DEGREES,
                TURRET_MAX_ANGLE_DEGREES
        );

        int minimumEncoder = (int) Math.round(
                turretStartEncoder - TURRET_MAX_ANGLE_DEGREES * TURRET_TICKS_PER_DEGREE
        );
        int maximumEncoder = (int) Math.round(
                turretStartEncoder + TURRET_MAX_ANGLE_DEGREES * TURRET_TICKS_PER_DEGREE
        );
        int targetEncoder = (int) Math.round(
                turretStartEncoder + turretAngleFromStart * TURRET_TICKS_PER_DEGREE
        );
        // Clamp the target itself so rounding or future changes cannot request
        // a position outside the allowed mechanical range.
        targetEncoder = (int) clip(targetEncoder, minimumEncoder, maximumEncoder);

        int currentEncoder = turret.getCurrentPosition();
        int error = targetEncoder - currentEncoder;
        double power = Math.abs(error) <= TURRET_POSITION_DEADBAND
                ? 0.0
                : clip(error * TURRET_KP, -TURRET_MAX_POWER, TURRET_MAX_POWER);

        // Prevent small errors from producing power too low to overcome friction.
        if (power != 0.0 && Math.abs(power) < TURRET_MIN_POWER) {
            power = Math.copySign(TURRET_MIN_POWER, power);
        }

        // Apply the motor sign before checking the encoder limits. This keeps
        // the safety clamp correct if TURRET_POWER_SIGN is changed to -1.0.
        double commandedPower = power * TURRET_POWER_SIGN;
        if (currentEncoder <= minimumEncoder && commandedPower < 0.0) {
            commandedPower = 0.0;
        }
        if (currentEncoder >= maximumEncoder && commandedPower > 0.0) {
            commandedPower = 0.0;
        }

        turret.setPower(commandedPower);

        telemetry.addData("Field center angle", turretAngleFromStart);
        telemetry.addData("Turret target encoder", targetEncoder);
        telemetry.addData("Turret min/max", minimumEncoder + " / " + maximumEncoder);
        telemetry.addData("Turret error", error);
        telemetry.addData("Turret power", commandedPower);
    }

    private double normalizeRadians(double angle) {
        while (angle > Math.PI) {
            angle -= 2.0 * Math.PI;
        }
        while (angle < -Math.PI) {
            angle += 2.0 * Math.PI;
        }
        return angle;
    }

    private double clip(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}

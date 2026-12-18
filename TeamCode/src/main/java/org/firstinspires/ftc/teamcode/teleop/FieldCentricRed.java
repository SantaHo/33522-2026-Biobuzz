package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
//import org.firstinspirses.ftc.teamcode.subsystems.interpolate;
@TeleOp(name = "RED Field Centric", group = "TeleOp")
public class FieldCentricRed extends LinearOpMode {

    //Hardware declarations
    private Follower follower;
    private DcMotor index, intake;
    private Shooter shooter;
    private Servo hood;
    private DcMotor turret;
    private Limelight3A limelight;
    private Servo intake1, intake2, flower1,flower2;

    //Turret control constants
    private static final double KP = 0.067;
    private static final double DEADZONE = 2.3;
    private static final double MAX_POWER = 0.67;
    private static final double MIN_POWER = 0.03;
    private static final double IDLE_FLYWHEEL_RPM = Shooter.MAX_FLYWHEEL_RPM * 0.40;

    //Toggle states
    private boolean lastA = false;
    private boolean indexOn = false;
    private boolean IntakeOn = false;

    @Override
    public void runOpMode() {
        //Map Drivetrain motors
        /*
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
         */
        // Initialize Pedro Pathing drivetrain and OTOS localization.
        follower = Constants.create(hardwareMap);
        follower.setPose(Pose.zero());

        //Map Intake and Index motors
        intake = hardwareMap.get(DcMotor.class, "intake");
        index = hardwareMap.get(DcMotor.class, "index");
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        index.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intake1 = hardwareMap.get(Servo.class, "intake1");
        intake2 = hardwareMap.get(Servo.class, "intake2");
        flower1 = hardwareMap.get(Servo.class, "flower1");
        flower2 = hardwareMap.get(Servo.class, "flower2");

        // Map shooter hardware and use the red Limelight pipeline.
        shooter = new Shooter(hardwareMap);
        shooter.setLimelightPipeline(1);
        hood = hardwareMap.get(Servo.class, "hood");

        //Map Turret and Limelight
        turret = hardwareMap.get(DcMotor.class, "turret");
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        limelight.start();

        telemetry.addData("Status", "Ready to start");
        telemetry.update();


        hood.setDirection(Servo.Direction.REVERSE);
        waitForStart();

        //double intake1angle = intake1.getPosition();
        //double intake2angle = intake2.getPosition();
        intake1.setPosition(90);
        intake2.setPosition(-90);
        flower1.setPosition(20);
        flower2.setPosition(-20);


        while (opModeIsActive()) {
            // Pedro field-centric drive: joystick direction stays fixed to the field.
            DrivePowers powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x,
                    follower.pose().heading()
            );
            ManualDrive.driveOrHold(follower, powers);
            follower.update();

            Pose robotPose = follower.pose();
            if (gamepad2.dpad_down){
                flower1.setPosition(90);
                flower2.setPosition(- 90);
            }
            if(gamepad2.dpad_up){
                flower1.setPosition(0);
                flower2.setPosition(0);
            }

           /* double fl, bl, fr, br;
            fl = -forward - strafe - rotate;
            bl = +forward - strafe + rotate;
            fr = -forward + strafe + rotate;
            br = +forward + strafe - rotate;

            double max = Math.max(1.0, Math.max(
                    Math.max(Math.abs(fl), Math.abs(fr)),
                    Math.max(Math.abs(bl), Math.abs(br))
            ));

            frontLeft.setPower(fl / max);
            backLeft.setPower(bl / max);
            frontRight.setPower(fr / max);
            backRight.setPower(br / max);

            */

            //Intake control
            if (gamepad1.x){
                IntakeOn = !IntakeOn;
            }
            if (gamepad1.b) {
                intake.setPower(-1.0); //Reverse intake
            } else if (IntakeOn) {
                intake.setPower(1.0); //Intake
            } else {
                intake.setPower(0.0);
            }

            //Index control (toggle with A button)
            if (gamepad2.x) {
                index.setPower(1);

            } else if (gamepad2.a) {
                index.setPower(-0.5);
            } else {
                index.setPower(0);
            }

            boolean rightTriggerPressed = (gamepad1.right_trigger > 0.1);

            /*
            if (indexOn) {
                index.setPower(1.0);
            } else if (rightTriggerPressed) { a
                index.setPower(1.0);
            } else {
                index.setPower(0);
            }
            */

            //Limelight target check for shooter and turret tracking
            LLResult result = limelight.getLatestResult();
            boolean hasValidTarget = result != null && result.isValid();

            // Idle at 40% RPM; use Shooter's interpolation when a target is visible.
            double interpolatedFlywheelRPM = shooter.flywheelRPMFromLatestTarget();
            double commandedFlywheelRPM = hasValidTarget && interpolatedFlywheelRPM >= 0.0
                    ? interpolatedFlywheelRPM
                    : IDLE_FLYWHEEL_RPM;
            shooter.setFlywheelRPM(commandedFlywheelRPM);
            //Turret tracking logic using Limelight tx
            //if (hasValidTarget) {
            double tx = hasValidTarget ? result.getTx() : 0.0;
            double error1 = tx;
            double power = 0;
            if (gamepad2.dpad_right) {
                turret.setPower(-0.7);
            } else if (gamepad2.dpad_left) {
                turret.setPower(0.7);

            }else if (Math.abs(error1) > DEADZONE) {
                power = KP * error1;
                power = Math.max(-MAX_POWER, Math.min(MAX_POWER, power));

                if (Math.abs(power) < MIN_POWER) {
                    power = Math.signum(power) * MIN_POWER;
                }
                if(!(gamepad2.dpad_left || gamepad2.dpad_right)) {
                    turret.setPower(-power);
                }
            }else {
                turret.setPower(0);
            }
            //}
            //}


            //} else {
            //  turret.setPower(0);
            //}


            // ------for hood angle--------

            //hood.setPosition(interpolate.hood(result.getTa()));
            //telemetry.addData("hood angle",interpolate.hood(result.getTa()));


            telemetry.addData("Status", "Running");
            telemetry.addData("Robot X", robotPose.x());
            telemetry.addData("Robot Y", robotPose.y());
            telemetry.addData("Robot Heading", Math.toDegrees(robotPose.heading()));
            telemetry.addData("Valid Target", hasValidTarget);
            telemetry.addData("Turret Power", power);
            telemetry.addData("Flywheel RPM", commandedFlywheelRPM);
            telemetry.addData("ta", hasValidTarget ? result.getTa() : 0.0);
            telemetry.update();
        }
    }
}
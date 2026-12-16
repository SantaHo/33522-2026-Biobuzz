package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Shooter {
    private DcMotorEx flywheel;
    private Servo hood;
    private Limelight3A limelight;

    public Shooter(HardwareMap hardwareMap) {
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        hood = hardwareMap.get(Servo.class, "hood");
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        flywheel.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
    }

    public static final double TICKS_PER_REVOLUTION = 28.0;
    public static final double MAX_FLYWHEEL_RPM = 6000;

    // Legacy power control remains available for compatibility.
    public void setFlywheelPower(double power) {
        flywheel.setPower(power);
    }

    public void setFlywheelRPM(double rpm) {
        double safeRpm = Math.max(-MAX_FLYWHEEL_RPM, Math.min(MAX_FLYWHEEL_RPM, rpm));
        double ticksPerSecond = safeRpm * TICKS_PER_REVOLUTION / 60.0;
        flywheel.setVelocity(ticksPerSecond);
    }

    public void setLimelightPipeline(int pipeline) {
        limelight.pipelineSwitch(pipeline);
        limelight.start();
    }

    public double flywheelRPMFromLatestTarget() {
        double distance = distanceFromTag(limelight.getLatestResult());
        if (!Double.isFinite(distance) || distance < 0) {
            return -1;
        }

        // The interpolation table returns RPM directly.
        return flywheel(distance);
    }

    public double distanceFromTag(LLResult llresult) {
        if (llresult != null && llresult.isValid()) {
            double ty = llresult.getTy();

            double LLAngle = 25.0; //angle
            double tagHeight = 1359.0;
            double LLHeight = 323.0; //Height from floor to limelight
            double LIMELIGHTCONSTANT = 0.0; //idk ben had this

            double theta = Math.toRadians(LLAngle - ty);
            double heightDiff = tagHeight - LLHeight;
            double distMm = heightDiff / Math.tan(theta);

            //Convert to inches
            return (distMm / 25.4) - LIMELIGHTCONSTANT;
        }
        return -1;
    }

    public static double flywheel(double x) {
        // Distance breakpoints in inches.
        double[] preX = new double[]{20.0, 30.0, 44.0, 60.0};
        // Calibrated flywheel targets in actual RPM.
        double[] preY = new double[]{2500, 3000, 4000, 5000};

        if (x <= preX[0]) {
            return preY[0];
        }
        if (x >= preX[preX.length - 1]) {
            return preY[preY.length - 1];
        }

        for (int i = 0; i < preX.length - 1; i++) {
            if (x >= preX[i] && x <= preX[i + 1]) {
                double x0 = preX[i];
                double x1 = preX[i + 1];
                double y0 = preY[i];
                double y1 = preY[i + 1];
                double interpolatedRPM = y0 + (x - x0) * (y1 - y0) / (x1 - x0);

                return Math.max(0.0, Math.min(MAX_FLYWHEEL_RPM, interpolatedRPM));
            }
        }

        return 0.0;
    }
}
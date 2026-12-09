package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.OTOSConfig;
import com.pedropathing.revhub.localizers.OTOSLocalizer;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static Follower create(HardwareMap h) {
        return new Follower(
                new OTOSLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
    public static MecanumConfig drivetrainConfig = new MecanumConfig(
            c -> {
                c.frontLeftName.set("frontLeft");
                c.frontRightName.set("frontRight");
                c.backLeftName.set("backLeft");
                c.backRightName.set("backRight");
                c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
                c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
            }
    );
    public static OTOSConfig localizerConfig = new OTOSConfig(c -> {
        c.name.set("otos");
        c.linearScalar.set(1.0771298355351846);
        c.angularScalar.set(0.9756083037462172);
        c.offset.set(new Pose(-1.273568220964567, 6.007397268700788));
        c.linearUnit.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3788014514538306);
                Controller secondaryTranslationalForward = Controller.proportional(0.1399570145509924);
                Controller primaryTranslationalLateral = Controller.proportional(0.5349734517480856);
                Controller secondaryTranslationalLateral = Controller.proportional(0.19765839566701668);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01935099712286114));
                c.brake.set(Controller.proportionalFeedforward(0.016448347554431968));

                c.headingFeedback.set(Controller.proportional(1.80));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05, -0.005));

                c.linearBrakeCoefficients.set(Matrix.diag(0.0933758323195176, 0.05379582043225238));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0012530452135003914, 0.001888363081824354));

                c.maxAchievableForwardVelocity.set(59.5128360189686);
                c.maxAchievableStrafeVelocity.set(46.327291359056105);
                c.naturalForwardDeceleration.set(28.368170250619553);
                c.naturalStrafeDeceleration.set(64.39176109507056);
            }
    );
}
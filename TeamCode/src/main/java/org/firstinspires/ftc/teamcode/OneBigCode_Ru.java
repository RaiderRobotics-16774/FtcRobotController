package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.mechanisms.Bench;
import org.firstinspires.ftc.teamcode.mechanisms.BigWheel;
import org.firstinspires.ftc.teamcode.mechanisms.UpDownVroom;
import org.firstinspires.ftc.teamcode.mechanisms.noodle_wheels;

@TeleOp(name = "One Big Code", group = "Robot")
public class OneBigCode_Ru extends OpMode {
    // Drivetrain motors
    private DcMotor frontLeftDrive;
    private DcMotor frontRightDrive;
    private DcMotor backLeftDrive;
    private DcMotor backRightDrive;

    // IMU for field-centric driving
    private IMU imu;

    // Mechanisms
    private final Bench bench = new Bench();
    private final UpDownVroom upDown = new UpDownVroom();
    private final BigWheel bigWheel = new BigWheel();
    private final noodle_wheels noodleWheels = new noodle_wheels();

    // BigWheel toggle state tracking
    private boolean bigWheelOn = false;
    private boolean lastGamepad2Y = false;

    // Motor RPM Test settings
    private final double ticksPerRev = 28.0;
    private final double targetRPM = -2400.0;

    @Override
    public void init() {
        // Initialize drivetrain motors with fallbacks for alternative naming conventions
        frontLeftDrive = getDcMotor("frontLeftDrive", "Front_Left", "front_left_motor", "FL");
        frontRightDrive = getDcMotor("frontRightDrive", "Front_Right", "front_right_motor", "FR");
        backLeftDrive = getDcMotor("backLeftDrive", "Back_Left", "back_left_motor", "BL");
        backRightDrive = getDcMotor("backRightDrive", "Back_Right", "back_right_motor", "BR");

        // Reverse left motors and reset drive motor encoders
        if (backLeftDrive != null) {
            backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
            backLeftDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            backLeftDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
        if (frontLeftDrive != null) {
            frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
            frontLeftDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            frontLeftDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
        if (frontRightDrive != null) {
            frontRightDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            frontRightDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
        if (backRightDrive != null) {
            backRightDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            backRightDrive.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }

        // Initialize IMU safely
        try {
            RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                    RevHubOrientationOnRobot.LogoFacingDirection.FORWARD;
            RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                    RevHubOrientationOnRobot.UsbFacingDirection.RIGHT;

            RevHubOrientationOnRobot orientationOnRobot = new
                    RevHubOrientationOnRobot(logoDirection, usbDirection);
            imu.initialize(new IMU.Parameters(orientationOnRobot));
        } catch (Exception e) {
            imu = null;
        }

        // Initialize mechanisms
        bench.init(hardwareMap);
        upDown.init(hardwareMap);
        bigWheel.init(hardwareMap);
        noodleWheels.init(hardwareMap);

        // Reset toggle state
        bigWheelOn = false;
        lastGamepad2Y = false;
        bigWheel.setVelocity(0);
        telemetry.addData("BigWheel", "OFF");
        telemetry.addData("Target RPM", 0.0);
        telemetry.addData("Actual RPM", bigWheel.getRPM(ticksPerRev));

    }

    @Override
    public void loop() {
        // --- Drivetrain Logic (Gamepad 1) ---
        if (gamepad1.a && imu != null) {
            imu.resetYaw();
        }

        double forward = -gamepad1.left_stick_y;
        double right = gamepad1.left_stick_x;
        double rotate = gamepad1.right_stick_x;

        if (gamepad1.left_bumper || imu == null) {
            drive(forward, right, rotate);
        } else {
            driveFieldRelative(forward, right, rotate);
        }

        // --- Mechanism Logic (Gamepad 2) ---
        // CONTROLLER MAP (gamepad 2)
        //   A  = noodle wheels forward    B  = noodle wheels back
        //   Y  = big wheel toggle (ON/OFF) dpad_left = servo_feed
        //   LB = silly forward            RB = silly back
        //   dpad_down = UpAndDown down    dpad_up = UpAndDown up
        // Change this map with the team before changing the code below.

        // Bench Motor ("silly"): LB = forward, RB = back
        if (gamepad2.left_bumper) {
            bench.setMotorSpeed(-0.6);   // reduced speed to run smoothly without shaking
        }
        else if (gamepad2.right_bumper) {
                bench.setMotorSpeed(0.6);
            }
         else {
            bench.setMotorSpeed(0);

            }

        // Noodle Wheels Motor ("NoodleWheels")
        if (gamepad2.a) {
            noodleWheels.setMotorSpeed(1.0);
        } else if (gamepad2.x) {
            noodleWheels.setMotorSpeed(-1.0);
        } else {
            noodleWheels.setMotorSpeed(0);
        }

        // UpDown Motor ("UpAndDown")
        if (gamepad2.dpad_down) {
            upDown.setMotorSpeed(-0.3);
        } else if (gamepad2.dpad_up) {
            upDown.setMotorSpeed(0.3);
        } else {
            upDown.setMotorSpeed(0);
        }

        // BigWheel Motor ("massive_wheel") - RPM target mode from MotorRPMTest
        boolean currentGamepad2Y = gamepad2.y;
        if (currentGamepad2Y && !lastGamepad2Y) {
            bigWheelOn = !bigWheelOn;
        }
        lastGamepad2Y = currentGamepad2Y;

        if (bigWheelOn) {
            bigWheel.setRPM(targetRPM, ticksPerRev);
            telemetry.addData("BigWheel", "ON (Target: %.0f, Actual: %.0f)", targetRPM, bigWheel.getRPM(ticksPerRev));
        } else {
            bigWheel.setVelocity(0);
            telemetry.addData("BigWheel", "OFF");
        }


        // Bench Feed Servo ("servo_feed")
        // Hold X = feed, let go = back to rest. Tune the numbers at the top of Bench.java.
        bench.setServoFeed(gamepad2.dpad_left);
        telemetry.addData("servo_feed", "%s  %s", bench.servoFeedStatus(), gamepad2.dpad_left ? "FEEDING" : "rest");

        // --- Telemetry ---
        telemetry.addData("Status", "Running");
        if (imu != null) {
            telemetry.addData("Heading", imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
        } else {
            telemetry.addData("Heading", "IMU unavailable");
        }
        telemetry.addData("Drive RPM", "FL:%.0f FR:%.0f BL:%.0f BR:%.0f",
                getRPM(frontLeftDrive),
                getRPM(frontRightDrive),
                getRPM(backLeftDrive),
                getRPM(backRightDrive));
        telemetry.addData("Drive Encoders", "FL:%d FR:%d BL:%d BR:%d",
                frontLeftDrive != null ? frontLeftDrive.getCurrentPosition() : 0,
                frontRightDrive != null ? frontRightDrive.getCurrentPosition() : 0,
                backLeftDrive != null ? backLeftDrive.getCurrentPosition() : 0,
                backRightDrive != null ? backRightDrive.getCurrentPosition() : 0);
        telemetry.addData("Mech RPM", "Bench:%.0f UpDown:%.0f BigWheel:%.0f Noodle:%.0f",
                bench.getRPM(),
                upDown.getRPM(),
                bigWheel.getRPM(),
                noodleWheels.getRPM());
        telemetry.addData("Mech Encoders", "Bench:%d UpDown:%d BigWheel:%d Noodle:%d",
                bench.getCurrentPosition(),
                upDown.getCurrentPosition(),
                bigWheel.getCurrentPosition(),
                noodleWheels.getCurrentPosition());
        telemetry.update();
    }

    private void driveFieldRelative(double forward, double right, double rotate) {
        if (imu == null) {
            drive(forward, right, rotate);
            return;
        }

        double heading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        // Rotate the joystick vector by -heading to convert field -> robot coordinates
        double rotRight = right * Math.cos(heading) + forward * Math.sin(heading);
        double rotForward = -right * Math.sin(heading) + forward * Math.cos(heading);

        drive(rotForward, rotRight, rotate);
    }

    public void drive(double forward, double right, double rotate) {
        double Front_LeftPower = forward + right + rotate;
        double Front_RightPower = forward - right - rotate;
        double Back_RightPower = forward + right - rotate;
        double Back_LeftPower = forward - right + rotate;

        double maxPower = 1.0;
        maxPower = Math.max(maxPower, Math.abs(Front_LeftPower));
        maxPower = Math.max(maxPower, Math.abs(Front_RightPower));
        maxPower = Math.max(maxPower, Math.abs(Back_RightPower));
        maxPower = Math.max(maxPower, Math.abs(Back_LeftPower));

        if (frontLeftDrive != null) frontLeftDrive.setPower(Front_LeftPower / maxPower);
        if (frontRightDrive != null) frontRightDrive.setPower(Front_RightPower / maxPower);
        if (backLeftDrive != null) backLeftDrive.setPower(Back_LeftPower / maxPower);
        if (backRightDrive != null) backRightDrive.setPower(Back_RightPower / maxPower);
    }

    private DcMotor getDcMotor(String... names) {
        for (String name : names) {
            try {
                DcMotor motor = hardwareMap.get(DcMotor.class, name);
                if (motor != null) return motor;
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private double getRPM(DcMotor motor) {
        return getRPM(motor, 537.7);
    }

    private double getRPM(DcMotor motor, double cpr) {
        if (motor instanceof DcMotorEx && cpr > 0) {
            return (((DcMotorEx) motor).getVelocity() / cpr) * 60.0;
        }
        return 0.0;
    }
}


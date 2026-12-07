package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Motor RPM Test", group = "Test")
public class MotorRPMTest extends LinearOpMode {
    private DcMotorEx motor;

    @Override
    public void runOpMode() {
        try {
            motor = hardwareMap.get(DcMotorEx.class, "massive_wheel");
        } catch (Exception e) {
            motor = null;
        }

        // Replace with your motor's encoder ticks per output-shaft revolution.
        final double ticksPerRev = 28.0;
        final double targetRPM = -2400.0;
        final double targetTicksPerSecond = targetRPM * ticksPerRev / 60.0;

        if (motor != null) {
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }

        waitForStart();

        while (opModeIsActive()) {
            // Hold gamepad1 A to run motor at target RPM
            if (motor != null) {
                if (gamepad1.a) {
                    motor.setVelocity(targetTicksPerSecond);
                } else {
                    motor.setVelocity(-0);
                }
                double actualRPM = motor.getVelocity() * 60.0 / ticksPerRev;
                telemetry.addData("Target RPM", targetRPM);
                telemetry.addData("Actual RPM", actualRPM);
            } else {
                telemetry.addData("Error", "Motor 'massive_wheel' not found in config");
            }
            telemetry.update();
        }

        if (motor != null) {
            motor.setPower(0);
        }
    }
}

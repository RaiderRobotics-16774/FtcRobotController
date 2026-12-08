package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class BigWheel {

    private DcMotorEx motor;
    public static final double DEFAULT_TICKS_PER_REV = 28.0;

    public void init(HardwareMap hwMap) {
        try {
            // Find the motor in the hardware configuration
            motor = hwMap.get(DcMotorEx.class, "massive_wheel");

            // Reset encoder and set zero power behavior
            if (motor != null) {
                motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            }
        } catch (Exception ignored) {
            motor = null;
        }
    }

    public void setMotorSpeed(double speed) {
        if (motor != null) {
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            motor.setPower(speed);
        }
    }

    public void setVelocity(double ticksPerSecond) {
        if (motor != null) {
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            motor.setVelocity(ticksPerSecond);
        }
    }

    public void setRPM(double targetRPM) {
        setRPM(targetRPM, DEFAULT_TICKS_PER_REV);
    }

    public void setRPM(double targetRPM, double ticksPerRev) {
        if (motor != null) {
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            double targetTicksPerSecond = targetRPM * ticksPerRev / 60.0;
            motor.setVelocity(targetTicksPerSecond);
        }
    }

    public int getCurrentPosition() {
        return motor != null ? motor.getCurrentPosition() : 0;
    }

    public double getRPM() {
        return getRPM(DEFAULT_TICKS_PER_REV);
    }

    public double getRPM(double cpr) {
        if (motor != null && cpr > 0) {
            return (motor.getVelocity() / cpr) * 60.0;
        }
        return 0.0;
    }

    public DcMotorEx getMotor() {
        return motor;
    }
}

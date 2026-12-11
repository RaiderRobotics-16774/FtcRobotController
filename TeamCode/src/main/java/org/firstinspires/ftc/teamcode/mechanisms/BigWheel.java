package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

public class BigWheel {

    private DcMotorEx motor;
    public static final double DEFAULT_TICKS_PER_REV = 28.0;

    // Velocity PIDF coefficients for steady RPM holding on REV Hub.
    // F (feedforward) = 32767 / maxTicksPerSecond.
    // For 28 CPR motor at ~2800 max RPM (~1306 ticks/sec), F ≈ 24.5.
    public static double P = 10.0;
    public static double I = 3.0;
    public static double D = 0.0;
    public static double F = 24.5;

    public void init(HardwareMap hwMap) {
        try {
            // Find the motor in the hardware configuration
            motor = hwMap.get(DcMotorEx.class, "massive_wheel");

            // Reset encoder and set zero power behavior
            if (motor != null) {
                motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
                motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
                setPIDFCoefficients(P, I, D, F);
            }
        } catch (Exception ignored) {
            motor = null;
        }
    }

    public void setPIDFCoefficients(double p, double i, double d, double f) {
        P = p; I = i; D = d; F = f;
        if (motor != null) {
            motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                    new PIDFCoefficients(p, i, d, f));
        }
    }

    public PIDFCoefficients getPIDFCoefficients() {
        if (motor != null) {
            return motor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
        }
        return new PIDFCoefficients(P, I, D, F);
    }

    public void setMotorSpeed(double speed) {
        if (motor != null) {
            if (motor.getMode() != DcMotor.RunMode.RUN_WITHOUT_ENCODER) {
                motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            }
            motor.setPower(speed);
        }
    }

    public void setVelocity(double ticksPerSecond) {
        if (motor != null) {
            if (motor.getMode() != DcMotor.RunMode.RUN_USING_ENCODER) {
                motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            }
            motor.setVelocity(ticksPerSecond);
        }
    }

    public void setRPM(double targetRPM) {
        setRPM(targetRPM, DEFAULT_TICKS_PER_REV);
    }

    public void setRPM(double targetRPM, double ticksPerRev) {
        if (motor != null) {
            if (motor.getMode() != DcMotor.RunMode.RUN_USING_ENCODER) {
                motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            }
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

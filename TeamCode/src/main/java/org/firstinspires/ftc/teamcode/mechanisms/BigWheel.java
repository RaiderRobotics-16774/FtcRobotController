package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class BigWheel {

    private DcMotor motor;

    public void init(HardwareMap hwMap) {
        try {
            // Find the motor in the hardware configuration
            motor = hwMap.get(DcMotor.class, "massive_wheel");

            // Use RUN_WITHOUT_ENCODER in case the encoder cable is not plugged in
            if (motor != null) {
                motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            }
        } catch (Exception ignored) {
            motor = null;
        }
    }

    public void setMotorSpeed(double speed) {
        if (motor != null) {
            motor.setPower(speed);
        }
    }

    public int getCurrentPosition() {
        return motor != null ? motor.getCurrentPosition() : 0;
    }

    public double getRPM() {
        return getRPM(537.7);
    }

    public double getRPM(double cpr) {
        if (motor instanceof DcMotorEx && cpr > 0) {
            return (((DcMotorEx) motor).getVelocity() / cpr) * 60.0;
        }
        return 0.0;
    }

    public DcMotor getMotor() {
        return motor;
    }
}

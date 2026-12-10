package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.HardwareMap;

public class ServoCodeThing {
    private final noodle_wheels noodleWheels = new noodle_wheels();

    public void init(HardwareMap hwMap) {
        noodleWheels.init(hwMap);
    }

    public void setNoodleWheels(double power) {
        noodleWheels.setMotorSpeed(power);
    }

    public void setServoRot(double power) {
        setNoodleWheels(power);
    }
}

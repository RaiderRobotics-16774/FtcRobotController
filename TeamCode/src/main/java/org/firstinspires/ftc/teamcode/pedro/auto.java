package org.firstinspires.ftc.teamcode.pedro;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.Bench;
import org.firstinspires.ftc.teamcode.mechanisms.BigWheel;
import org.firstinspires.ftc.teamcode.mechanisms.UpDownVroom;
import org.firstinspires.ftc.teamcode.mechanisms.noodle_wheels;

@Autonomous(name = "Auto_2", group = "Pedro")
public class auto extends OpMode {

    public static double LOWER_SECONDS = 5;
    public static double LOWER_POWER = -0.4;      // same as teleop UpAndDown down (OneBigCode LT)

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(34.8835, 10.0, -90);
    private final Pose point1 = poseFactory.of(35.04, 10.5844, -90);
    private final Pose point2Start = poseFactory.of(35.04, 10.5844, -90);
    private final Pose point2 = poseFactory.of(60.5398, 10.3718, -90);
    private final Pose point3Start = poseFactory.of(60.5398, 10.3718, -90);
    private final Pose point3 = poseFactory.of(58.8919, 35.7279, -90);
    private final Pose point4Start = poseFactory.of(58.8919, 35.7279, -90);
    private final Pose point4 = poseFactory.of(13.0902, 35.7669, -90);
    private final Pose point5Start = poseFactory.of(13.0902, 35.7669, -90);
    private final Pose point5 = poseFactory.of(14.192, 100.4791, 0);


    private Path path1, path2, path3, path4, path5;

    private Follower follower;
    private final BigWheel bigWheel = new BigWheel();
    private final Bench bench = new Bench();
    private final noodle_wheels noodleWheels = new noodle_wheels();
    private final UpDownVroom upDown = new UpDownVroom();
    private final ElapsedTime timer = new ElapsedTime();
    private final ElapsedTime lowerTimer = new ElapsedTime();
    private boolean lowering = false;

    // Motor RPM Test settings
    private final double ticksPerRev = 28.0;
    private final double targetRPM = -2400.0;

    private enum State {
        PATH1,
        HOLD1,
        PATH2,
        HOLD2,
        PATH3,
        PATH4,
        PATH5,
        DONE
    }

    private State state = State.PATH1;

    private void setBigWheelOnly(boolean active) {
        if (active) {
            bigWheel.setRPM(targetRPM, ticksPerRev);
        } else {
            bigWheel.setVelocity(0);
        }
        noodleWheels.setMotorSpeed(0);
        bench.setServoFeed(false);
    }


    private void setLauncherFull(boolean active) {
        if (active) {
            bigWheel.setRPM(targetRPM, ticksPerRev);
            noodleWheels.setMotorSpeed(-1.0);
            bench.setServoFeed(true);
        } else {
            bigWheel.setVelocity(0);
            noodleWheels.setMotorSpeed(0);
            bench.setServoFeed(false);
        }
    }

    public void buildPaths() {
        path1 = line(start, point1).linear(start.heading(), point1.heading());
        path2 = line(point2Start, point2).linear(point2Start.heading(), point2.heading());
        path3 = line(point3Start, point3).linear(point3Start.heading(), point3.heading());
        path4 = line(point4Start, point4).linear(point4Start.heading(), point4.heading());
        path5 = line(point5Start, point5).linear(point5Start.heading(), point5.heading());
    }

    public Path path1() {
        return path1 != null ? path1 : line(start, point1).linear(start.heading(), point1.heading());
    }

    public Path path2() {
        return path2 != null ? path2 : line(point2Start, point2).linear(point2Start.heading(), point2.heading());
    }

    public Path path3() {
        return path3 != null ? path3 : line(point3Start, point3).linear(point3Start.heading(), point3.heading());
    }

    public Path path4() {
        return path4 != null ? path4 : line(point4Start, point4).linear(point4Start.heading(), point4.heading());
    }

    public Path path5() {
        return path5 != null ? path5 : line(point5Start, point5).linear(point5Start.heading(), point5.heading());
    }

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        bigWheel.init(hardwareMap);
        bench.init(hardwareMap);
        noodleWheels.init(hardwareMap);
        upDown.init(hardwareMap);
        upDown.setMotorSpeed(0);
        buildPaths();
        setLauncherFull(false);
        if (follower != null) {
            follower.setPose(start);
        }
        if (upDown.getMotor() == null) telemetry.addLine("WARNING: UpAndDown not found");
    }

    @Override
    public void start() {
        if (follower != null) {
            follower.setPose(start);
            follower.follow(path1);
            state = State.PATH1;
            timer.reset();
        }
        upDown.setMotorSpeed(LOWER_POWER);   // start lowering right away
        lowering = true;
        lowerTimer.reset();
    }

    @Override
    public void loop() {
        if (follower == null) return;

        follower.update();

        // Lower UpAndDown for LOWER_SECONDS after Start, independent of the state below.
        if (lowering && lowerTimer.seconds() >= LOWER_SECONDS) {
            upDown.setMotorSpeed(0);
            lowering = false;
        }

        switch (state) {
            case PATH1:
                setBigWheelOnly(true);
                if (follower.atParametricEnd()) {
                    state = State.HOLD1;
                    timer.reset();
                }
                break;

            case HOLD1:
                setBigWheelOnly(true);
                if (timer.seconds() >= 10.0) {
                    follower.follow(path2);
                    state = State.PATH2;
                    timer.reset();
                }
                break;

            case PATH2:
                setLauncherFull(true);
                if (follower.atParametricEnd()) {
                    state = State.HOLD2;
                    timer.reset();
                }
                break;

            case HOLD2:
                setLauncherFull(true);
                if (timer.seconds() >= 8.0) {
                    setLauncherFull(false);
                    follower.follow(path3);
                    state = State.PATH3;
                    timer.reset();
                }
                break;

            case PATH3:
                setLauncherFull(false);
                if (follower.atParametricEnd()) {
                    follower.follow(path4);
                    state = State.PATH4;
                    timer.reset();
                }
                break;

            case PATH4:
                setLauncherFull(false);
                if (follower.atParametricEnd()) {
                    follower.follow(path5);
                    state = State.PATH5;
                    timer.reset();
                }
                break;

            case PATH5:
                setLauncherFull(false);
                if (follower.atParametricEnd()) {
                    state = State.DONE;
                    timer.reset();
                }
                break;

            case DONE:
                setLauncherFull(false);
                break;
        }

        Pose pose = follower.pose();
        boolean isActiveState = (state == State.PATH1 || state == State.HOLD1 || state == State.PATH2 || state == State.HOLD2);
        double currentTargetRPM = isActiveState ? targetRPM : 0.0;
        double actualRPM = bigWheel.getRPM(ticksPerRev);

        telemetry.addData("State", state);
        telemetry.addData("UpAndDown", lowering ? "LOWERING" : "stopped");
        telemetry.addData("Timer", "%.1f s", timer.seconds());
        telemetry.addData("Target RPM", "%.1f", currentTargetRPM);
        telemetry.addData("Actual RPM", "%.1f", actualRPM);
        telemetry.addData("X / Y (in)", "%.1f / %.1f", pose.x(), pose.y());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
        telemetry.update();
    }

    @Override
    public void stop() {
        setLauncherFull(false);
        upDown.setMotorSpeed(0);
        if (follower != null) follower.stop();
    }
}

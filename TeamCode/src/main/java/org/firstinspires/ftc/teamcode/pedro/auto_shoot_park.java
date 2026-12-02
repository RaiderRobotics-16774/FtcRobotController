package org.firstinspires.ftc.teamcode.pedro;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.Bench;
import org.firstinspires.ftc.teamcode.mechanisms.BigWheel;

/**
 * auto_shoot_park
 *
 * What it does:
 *   1. SPIN UP (5 s): the launcher ("massive_wheel") gets up to speed.
 *   2. SHOOT  (10 s): servo_rot and servo_feed run to fire the 4 preloaded
 *      pollen. The launcher keeps spinning the whole time.
 *   3. Everything shuts off, then the robot drives the 4 paths drawn in the
 *      Pedro Pathing Visualizer (visualizer.pedropathing.com).
 *
 * Coordinates are the visualizer's field coordinates (inches, 0-144).
 * Start: (56, 8) facing 270 degrees. Every path keeps the robot facing 270.
 *
 * Launcher and servo powers match the teleop (OneBigCode):
 *   gamepad2 Y = massive_wheel 0.7, A = servo_rot 1.0, X = servo_feed on.
 */
@Autonomous(name = "auto_shoot_park", group = "Pedro")
public class auto_shoot_park extends OpMode {

    // ---------------- Things you may want to change ----------------
    public static double SPIN_UP_SECONDS = 5.0;
    public static double SHOOT_SECONDS = 10.0;
    public static double LAUNCHER_POWER = -0.75;   // same as teleop Y button
    public static double SERVO_ROT_POWER = -1.0;  // same as teleop A button

    // ---------------- Path from the visualizer ----------------
    private static final double HEADING = Math.toRadians(270);
    private final Pose startPose = new Pose(56.0, 8.0, HEADING);
    private final Pose p1End     = new Pose(33.38, 15.02, HEADING);  // Path 1
    private final Pose p2End     = new Pose(29.99, 58.15, HEADING);  // Path 2
    private final Pose p3End     = new Pose(10.24, 60.43, HEADING);  // Path 3
    private final Pose p4End     = new Pose(9.75, 97.77, HEADING);   // Path 4 (park)

    private Path path1, path2, path3, path4;

    // ---------------- Internals ----------------
    private enum State { SPIN_UP, SHOOT, PATH1, PATH2, PATH3, PATH4, DONE }

    private State state = State.SPIN_UP;
    private final ElapsedTime stateTimer = new ElapsedTime();

    private Follower follower;
    private final BigWheel launcher = new BigWheel();
    private final Bench bench = new Bench();   // used for servo_feed

    // servo_rot is looked up here (not in Bench) so it works whether the robot
    // config lists it as a "Continuous Rotation Servo" or a regular "Servo".
    private CRServo servoRotCR;
    private Servo servoRotPos;

    private void initServoRot() {
        try { servoRotCR = hardwareMap.get(CRServo.class, "servo_rot"); } catch (Exception e) { servoRotCR = null; }
        if (servoRotCR == null) {
            try { servoRotPos = hardwareMap.get(Servo.class, "servo_rot"); } catch (Exception e) { servoRotPos = null; }
        }
    }

    /** power -1..1. For a CR servo set up as a regular Servo, 0.5 = stop, 1.0 = full one way. */
    private void setServoRot(double power) {
        if (servoRotCR != null) {
            servoRotCR.setPower(power);
        } else if (servoRotPos != null) {
            servoRotPos.setPosition(0.5 + power / 2.0);
        }
    }

    private String servoRotStatus() {
        if (servoRotCR != null) return "CR Servo";
        if (servoRotPos != null) return "Servo (used as CR)";
        return "NOT FOUND (check config name servo_rot)";
    }

    private void setState(State s) {
        state = s;
        stateTimer.reset();
    }

    private void buildPaths() {
        path1 = line(startPose, p1End).constant(HEADING);
        path2 = line(p1End, p2End).constant(HEADING);
        path3 = line(p2End, p3End).constant(HEADING);
        path4 = line(p3End, p4End).constant(HEADING);
    }

    private void shooterOff() {
        launcher.setMotorSpeed(0);
        setServoRot(0);
        bench.setServoFeed(false);
    }

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        launcher.init(hardwareMap);
        bench.init(hardwareMap);
        initServoRot();
        buildPaths();
        follower.setPose(startPose);
        shooterOff();

        if (launcher.getMotor() == null) telemetry.addLine("WARNING: massive_wheel not found");
        telemetry.addData("servo_feed", bench.servoFeedStatus());
        telemetry.addData("servo_rot", servoRotStatus());
        telemetry.addLine("Place robot at (56, 8) facing 270 deg, 4 pollen loaded.");
        telemetry.update();
    }

    @Override
    public void start() {
        follower.setPose(startPose);
        launcher.setMotorSpeed(LAUNCHER_POWER);
        setState(State.SPIN_UP);
    }

    @Override
    public void loop() {
        // Runs every loop so Pedro holds the start spot while shooting.
        follower.update();

        switch (state) {
            case SPIN_UP:
                launcher.setMotorSpeed(LAUNCHER_POWER);
                if (stateTimer.seconds() >= SPIN_UP_SECONDS) {
                    setState(State.SHOOT);
                }
                break;

            case SHOOT:
                launcher.setMotorSpeed(LAUNCHER_POWER);
                setServoRot(SERVO_ROT_POWER);
                bench.setServoFeed(true);
                if (stateTimer.seconds() >= SHOOT_SECONDS) {
                    shooterOff();
                    follower.follow(path1);
                    setState(State.PATH1);
                }
                break;

            case PATH1:
                if (follower.atParametricEnd()) {
                    follower.follow(path2);
                    setState(State.PATH2);
                }
                break;

            case PATH2:
                if (follower.atParametricEnd()) {
                    follower.follow(path3);
                    setState(State.PATH3);
                }
                break;

            case PATH3:
                if (follower.atParametricEnd()) {
                    follower.follow(path4);
                    setState(State.PATH4);
                }
                break;

            case PATH4:
                if (follower.atParametricEnd()) {
                    setState(State.DONE);
                }
                break;

            case DONE:
                // Parked. Pedro holds the final spot until Stop.
                break;
        }

        Pose pose = follower.pose();
        telemetry.addData("State", "%s  (%.1f s)", state, stateTimer.seconds());
        telemetry.addData("Launcher RPM", "%.0f", launcher.getRPM());
        telemetry.addData("servo_rot", "%s  %s", servoRotStatus(), state == State.SHOOT ? "ON" : "off");
        telemetry.addData("X / Y (in)", "%.1f / %.1f", pose.x(), pose.y());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
        telemetry.update();
    }

    @Override
    public void stop() {
        shooterOff();
        if (follower != null) follower.stop();
    }
}

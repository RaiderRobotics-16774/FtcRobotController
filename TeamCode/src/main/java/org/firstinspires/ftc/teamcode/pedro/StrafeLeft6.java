package org.firstinspires.ftc.teamcode.pedro;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Strafes the robot STRAFE_INCHES to its LEFT, keeping the same heading, then
 * holds that spot until Stop.
 *
 * Uses ROBOT-RELATIVE coordinates, so it works from anywhere on the field:
 *   the robot calls wherever it starts (0, 0), facing heading 0.
 *   Robot +X = forward, robot +Y = LEFT  ->  "left" is POSITIVE Y.
 *
 * Uses the same Pinpoint + Foresight tuning as everything else (Constants.java),
 * so the distance is measured by the odometry pods, not by guessing motor time.
 */
@Autonomous(name = "Strafe Left 6in", group = "Pedro")
public class StrafeLeft6 extends OpMode {

    // ---------------- Things you may want to change ----------------

    /** How far to strafe left, in inches. */
    public static double STRAFE_INCHES = 6.0;
    /** Give up and stop if it hasn't arrived after this many seconds. */
    public static double TIMEOUT_S = 4.0;

    // ---------------- Internals ----------------

    private Follower follower;
    private final Pose startPose = new Pose(0, 0, 0);
    private Pose targetPose;
    private boolean done = false;
    private final ElapsedTime timer = new ElapsedTime();

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        targetPose = new Pose(0, STRAFE_INCHES, 0);  // positive Y = robot's left

        telemetry.addLine("STRAFE LEFT " + STRAFE_INCHES + " in");
        telemetry.addLine("Make sure there's clear space to the robot's left.");
        telemetry.update();
    }

    @Override
    public void start() {
        follower.setPose(startPose); // zero out any drift from sitting in init
        follower.follow(line(startPose, targetPose).constant(startPose.heading()));
        timer.reset();
    }

    @Override
    public void loop() {
        follower.update();

        if (!done && (follower.atParametricEnd() || timer.seconds() > TIMEOUT_S)) {
            done = true;
            follower.hold(targetPose); // stay put at the end
        }

        Pose pose = follower.pose();
        telemetry.addData("State", done ? "DONE" : "STRAFING");
        telemetry.addData("Strafed left (in)", "%.2f", pose.y());
        telemetry.addData("Forward drift (in)", "%.2f", pose.x());
        telemetry.addData("Heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
        telemetry.addData("Time (s)", "%.1f", timer.seconds());
        telemetry.update();
    }

    @Override
    public void stop() {
        if (follower != null) follower.stop();
    }
}
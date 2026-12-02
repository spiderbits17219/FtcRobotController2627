package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import java.lang.annotation.Annotation;

@Autonomous(name = "AutoOdometryPods", group = "Autonomous")
public class AutoOdometryPods extends LinearOpMode {

    private DcMotorEx lfDrive = null;
    private DcMotorEx rfDrive = null;
    private DcMotorEx lrDrive = null;
    private DcMotorEx rrDrive = null;

    private DcMotorEx intake = null;
    private DcMotorEx shooter = null;
    private DcMotorEx transfer = null;

    private DcMotorEx leftEncoder = null;
    private DcMotorEx rightEncoder = null;
    private DcMotorEx perpEncoder = null;

    private Servo flower = null;

    static final double COUNTS_PER_REV = 8192.0;    // e.g., REV Through-Bore Encoder in 4x mode
    static final double WHEEL_RADIUS_INCHES = 0.689;  // Radius of your dead wheel (e.g., 35mm / 2 / 25.4)
    static final double COUNTS_PER_INCH = (COUNTS_PER_REV / (2.0 * Math.PI * WHEEL_RADIUS_INCHES));

    @Override
    public void runOpMode() {
        // --- 1. Hardware Mapping (Matches your Driver Hub config names) ---
        lfDrive  = hardwareMap.get(DcMotorEx.class, "lf");
        rfDrive  = hardwareMap.get(DcMotorEx.class, "rf");
        lrDrive  = hardwareMap.get(DcMotorEx.class, "lr");
        rrDrive  = hardwareMap.get(DcMotorEx.class, "rr");

        intake   = hardwareMap.get(DcMotorEx.class, "intake");
        shooter  = hardwareMap.get(DcMotorEx.class, "shooter");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        flower   = hardwareMap.get(Servo.class, "flower");

        leftEncoder  = hardwareMap.get(DcMotorEx.class, "left_enc");
        rightEncoder = hardwareMap.get(DcMotorEx.class, "right_enc");
        perpEncoder  = hardwareMap.get(DcMotorEx.class, "perp_enc");

        // --- 2. Motor Directions ---
        lfDrive.setDirection(DcMotorEx.Direction.REVERSE);
        lrDrive.setDirection(DcMotorEx.Direction.REVERSE);
        rfDrive.setDirection(DcMotorEx.Direction.FORWARD);
        rrDrive.setDirection(DcMotorEx.Direction.FORWARD);

        // Set Zero Power Behavior to Brake
        setMotorBrake(lfDrive, rfDrive, lrDrive, rrDrive);

        // Reset Odometry Encoders at startup
        leftEncoder.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightEncoder.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        perpEncoder.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        leftEncoder.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        rightEncoder.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        perpEncoder.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        telemetry.addData("Status", "Initialized. Ready for Autonomous.");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {

            encoderDrive(0.4, 24.0, 24.0, 5.0);

            sleep(500);

        }
    }

    /**
     * Drives a precise distance in inches using the left and right dead-wheel odometry pods.
     * @param speed Power level for the drive motors (0.0 to 1.0)
     * @param leftInches Target distance for the left side in inches
     * @param rightInches Target distance for the right side in inches
     * @param timeoutS Max time in seconds to prevent the robot from hanging if blocked
     */
    public void encoderDrive(double speed, double leftInches, double rightInches, double timeoutS) {
        int targetLeftTicks, targetRightTicks;

        if (opModeIsActive()) {
            targetLeftTicks = leftEncoder.getCurrentPosition() + (int)(leftInches * COUNTS_PER_INCH);
            targetRightTicks = rightEncoder.getCurrentPosition() + (int)(rightInches * COUNTS_PER_INCH);

            resetDrivePower();

            com.qualcomm.robotcore.util.ElapsedTime runtime = new com.qualcomm.robotcore.util.ElapsedTime();
            runtime.reset();

            while (opModeIsActive() && (runtime.seconds() < timeoutS) &&
                    (Math.abs(leftEncoder.getCurrentPosition()) < Math.abs(targetLeftTicks)) &&
                    (Math.abs(rightEncoder.getCurrentPosition()) < Math.abs(targetRightTicks))) {

                double leftPower = (targetLeftTicks > leftEncoder.getCurrentPosition()) ? speed : -speed;
                double rightPower = (targetRightTicks > rightEncoder.getCurrentPosition()) ? speed : -speed;

                lfDrive.setPower(leftPower);
                lrDrive.setPower(leftPower);
                rfDrive.setPower(rightPower);
                rrDrive.setPower(rightPower);

                telemetry.addData("Path", "Running to target");
                telemetry.addData("Left Ticks", "%d / %d", leftEncoder.getCurrentPosition(), targetLeftTicks);
                telemetry.addData("Right Ticks", "%d / %d", rightEncoder.getCurrentPosition(), targetRightTicks);
                telemetry.update();
            }

            // Stop all drive motors upon completion
            resetDrivePower();
        }
    }

    private void resetDrivePower() {
        lfDrive.setPower(0);
        rfDrive.setPower(0);
        lrDrive.setPower(0);
        rrDrive.setPower(0);
    }

    // Helper to set brake mode
    private void setMotorBrake(DcMotorEx... motors) {
        for (DcMotorEx motor : motors) {
            if (motor != null) {
                motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            }
        }
    }
}
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "PIDWorkingTeleop", group = "Teleop")
public class PIDWorkingTeleop extends LinearOpMode {

    // Encoder ticks per revolution for standard FTC motors (change to match your specific shooter motor spec if different)
    final double SHOOTER_TICKS_PER_REV = 28.0;
    private Servo flower;

    // Optional: Tune these PIDF coefficients if your shooter needs tighter speed regulation under load
    // Default REV coefficients are usually a good starting point, but you can override them here:
    // PIDFCoefficients CUSTOM_SHOOTER_PIDF = new PIDFCoefficients(50, 0.5, 0, 13.5);

    private DcMotorEx lfDrive = null;
    private DcMotorEx rfDrive = null;
    private DcMotorEx lrDrive = null;
    private DcMotorEx rrDrive = null;

    private DcMotorEx intake = null;
    private DcMotorEx shooter = null;
    private DcMotorEx transfer = null;

    static final double MAX_POS = 0.77;
    static final double MIN_POS = 0.35;
    double position = MAX_POS;


    @Override
    public void runOpMode() {
        double drive  = 0;
        double strafe = 0;
        double turn   = 0;

        // Hardware mapping
        lfDrive = hardwareMap.get(DcMotorEx.class, "frontLeft");
        rfDrive = hardwareMap.get(DcMotorEx.class, "frontRight");
        lrDrive = hardwareMap.get(DcMotorEx.class, "backLeft");
        rrDrive = hardwareMap.get(DcMotorEx.class, "backRight");

        intake  = hardwareMap.get(DcMotorEx.class, "intake");
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");
        flower = hardwareMap.get(Servo.class, "flower");

        telemetry.addData(">", "Press Start to control Servo.");
        telemetry.update();
        waitForStart();

        // Motor directions
        lfDrive.setDirection(DcMotorEx.Direction.REVERSE);
        lrDrive.setDirection(DcMotorEx.Direction.FORWARD);
        rfDrive.setDirection(DcMotorEx.Direction.FORWARD);
        rrDrive.setDirection(DcMotorEx.Direction.FORWARD);

        // Configure the shooter motor to use internal encoder PID feedback for steady RPM
        shooter.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Optional: Apply custom PIDF coefficients if desired
        // shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, CUSTOM_SHOOTER_PIDF);

        telemetryInitStatus();

        waitForStart();

        while (opModeIsActive()) {
            // --- Drivetrain Control (Gamepad 1) ---
            drive  = -gamepad1.right_stick_y;
            strafe = -gamepad1.right_stick_x;
            turn   = gamepad1.left_stick_x;

            moveRobot(drive, strafe, turn);

            // --- Intake Control (Gamepad 2) ---
            if (gamepad2.b) {
                intake.setPower(1.0);
            } else if (gamepad2.a) {
                intake.setPower(-1.0);
            } else {
                intake.setPower(0.0);
            }

            if (gamepad2.dpad_up) {
                position = MAX_POS;
            } else if (gamepad2.dpad_down) {
                position = MIN_POS;
            }

            flower.setPosition(position);
            flower.setPosition(position);

            telemetry.addData("Servo Position", "%5.2f", position);
            telemetry.addData(">", "Use Dpad Up (1.0) and Dpad Down (0.0)");
            telemetry.update();

            idle();

            // --- Shooter PID Velocity Control (Gamepad 2 Bumpers) ---
            double targetTicksPerSec = 0.0;
            if (gamepad2.right_bumper) {
                double targetRpmHigh = 2500.0; // Adjust high-speed RPM target as needed
                targetTicksPerSec = (targetRpmHigh * SHOOTER_TICKS_PER_REV) / 60.0;
                shooter.setVelocity(targetTicksPerSec);
            } else if (gamepad2.left_bumper) {
                double targetRpmLow = 1500.0;  // Adjust low-speed RPM target as needed
                targetTicksPerSec = (targetRpmLow * SHOOTER_TICKS_PER_REV) / 60.0;
                shooter.setVelocity(targetTicksPerSec);
            } else {
                shooter.setPower(0.0); // Safely shuts off motor when no bumper is pressed
            }

            // --- Transfer Control (Gamepad 2) ---
            if (gamepad2.x) {
                transfer.setPower(1.0);
            } else if (gamepad2.y) {
                transfer.setPower(-1.0);
            } else {
                transfer.setPower(0.0);
            }

            // --- Live RPM & Power Telemetry ---
            double shooterTicksPerSec = shooter.getVelocity();
            double shooterRpm = (shooterTicksPerSec / SHOOTER_TICKS_PER_REV) * 60.0;

            double intakeTicksPerSec = intake.getVelocity();
            double intakeRpm = (intakeTicksPerSec / SHOOTER_TICKS_PER_REV) * 60.0;

            double transferTicksPerSec = transfer.getVelocity();
            double transferRpm = (transferTicksPerSec / SHOOTER_TICKS_PER_REV) * 60.0;

            telemetry.addData("Intake Power", intake.getPower());
            telemetry.addData("Intake RPM", intakeRpm);
            telemetry.addData("Shooter Target Ticks/Sec", targetTicksPerSec);
            telemetry.addData("Shooter RPM", shooterRpm);
            telemetry.addData("Transfer Power", transfer.getPower());
            telemetry.addData("Transfer RPM", transferRpm);
            telemetry.update();

            sleep(10);
        }
    }


    public void moveRobot(double x, double y, double yaw) {
        double lfPower = x + y + yaw;
        double rfPower = x - y - yaw;
        double lrPower = x - y + yaw;
        double rrPower = x + y - yaw;

        double max = Math.max(Math.abs(lfPower), Math.abs(rfPower));
        max = Math.max(max, Math.abs(lrPower));
        max = Math.max(max, Math.abs(rrPower));

        if (max > 1.0) {
            lfPower /= max;
            rfPower /= max;
            lrPower /= max;
            rrPower /= max;
        }

        lfDrive.setPower(lfPower);
        rfDrive.setPower(rfPower);
        lrDrive.setPower(lrPower);
        rrDrive.setPower(rrPower);
    }

    private void telemetryInitStatus() {
        telemetry.addData("Status", "OpMode Ready. Press START.");
        telemetry.update();
    }
}
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "flowerextruder", group = "Concept")
public class flowerextruder extends LinearOpMode {

    private Servo flower;

    static final double MAX_POS = 0.77;
    static final double MIN_POS = 0.35;
    double position = MAX_POS;

    @Override
    public void runOpMode() {
        flower = hardwareMap.get(Servo.class, "flower");

        telemetry.addData(">", "Press Start to control Servo.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad2.dpad_up) {
                position = MAX_POS;
            } else if (gamepad2.dpad_down) {
                position = MIN_POS;
            }

            flower.setPosition(position);

            telemetry.addData("Servo Position", "%5.2f", position);
            telemetry.addData(">", "Use Dpad Up (1.0) and Dpad Down (0.0)");
            telemetry.update();

            idle();
        }
    }
}
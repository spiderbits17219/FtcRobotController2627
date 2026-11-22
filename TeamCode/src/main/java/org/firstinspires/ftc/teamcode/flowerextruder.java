package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;

@TeleOp(name = "continous flower extruder", group = "Linear Opmode")
public class flowerextruder extends LinearOpMode {

    private CRServo myServo;

    @Override
    public void runOpMode() {
        myServo = hardwareMap.get(CRServo.class, "servo0");

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            if (gamepad2.dpad_up) {
                myServo.setPower(0.5);
            } else if (gamepad2.dpad_down) {
                myServo.setPower(-0.5);
            } else {
                myServo.setPower(0.0);
            }

            telemetry.addData("Servo Power", myServo.getPower());
            telemetry.update();
        }
    }
}

package org.firstinspires.ftc.teamcode;

import android.graphics.Color;

import com.qualcomm.hardware.rev.Rev2mDistanceSensor;
import com.qualcomm.hardware.sparkfun.SparkFunOTOS;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.SwitchableLight;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/*
 * Skeleton TeleOp for the 2026-27 REV DUO FTC Starter Bot.
 *
 * Drivetrain: tank / skid-steer with two motors (HD Hex + UltraPlanetary).
 *   - gamepad1 left stick  -> left side
 *   - gamepad1 right stick -> right side
 *
 * Intake: single Core Hex Motor driving the flap wheels.
 *   - gamepad1 cross (bottom face button on the REV-31-2983) toggles the intake on/off.
 *
 * Configure these names on the Robot Controller (Control Hub):
 *   "left_drive", "right_drive", "intake"
 */
@TeleOp(name = "Starter Bot: Tank Teleop", group = "Starter Bot")
public class StarterBotTeleop extends OpMode {

    private DcMotor leftDrive;
    private DcMotor rightDrive;
    private DcMotor intake;
    private Servo servo;

   private SparkFunOTOS myOtos;

    // private DistanceSensor sensorDistance;

    private NormalizedColorSensor colorSensor;
    private static final double INTAKE_POWER = -1.0;

    private boolean intakeOn = false;
    private boolean lastCrossButton = false;

    static final double INCREMENT   = 0.01;     // amount to slew servo each CYCLE_MS cycle
    static final int    CYCLE_MS    =   50;     // period of each cycle
    static final double MAX_POS     =  1.0;     // Maximum rotational position
    static final double MIN_POS     =  0.0;     // Minimum rotational position

    // Define class members

    double  position = (MAX_POS - MIN_POS) / 2; // Start at halfway position
    boolean rampUp = true;

    @Override
    public void init() {
        leftDrive = hardwareMap.get(DcMotor.class, "leftDrive");
        rightDrive = hardwareMap.get(DcMotor.class, "rightDrive");
        intake = hardwareMap.get(DcMotor.class, "intake");
        servo = hardwareMap.get(Servo.class, "servo");
       // sensorDistance = hardwareMap.get(DistanceSensor.class, "sensor_distance");
        colorSensor = hardwareMap.get(NormalizedColorSensor.class, "colorSensor");

        myOtos = hardwareMap.get(SparkFunOTOS.class, "myOtos");


        //Rev2mDistanceSensor sensorTimeOfFlight = (Rev2mDistanceSensor) sensorDistance;



        // One side is reversed so that pushing both sticks forward drives the robot forward.
        leftDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        rightDrive.setDirection(DcMotorSimple.Direction.FORWARD);

        leftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData(">", "Initialized. Press START.");

         SparkFunOTOS.Pose2D pos  = new SparkFunOTOS.Pose2D(0, 0, 0);

         myOtos.setPosition(pos);

        myOtos.setLinearUnit(DistanceUnit.CM);
        myOtos.setAngularUnit(AngleUnit.DEGREES);

        myOtos.calibrateImu();


        myOtos.setLinearScalar(1.0);
        myOtos.setAngularScalar(0.90);



    }

    @Override
    public void loop() {
        // READ INPUTS.
        double left = -gamepad1.left_stick_y;
        double right = -gamepad1.right_stick_y;
        boolean servoLeft = gamepad1.dpad_left;
        boolean servoRigh = gamepad1.dpad_right;

        NormalizedRGBA colors = colorSensor.getNormalizedColors();

        double redColor = colors.red;
        double blueColor = colors.blue;
        double greenColor = colors.green;

        SparkFunOTOS.Pose2D pos = myOtos.getPosition();


        // Toggle the intake on the rising edge of the cross button.
        if (gamepad1.cross && !lastCrossButton) {
            intakeOn = !intakeOn;
        }

        // NEXT STATE
        lastCrossButton = gamepad1.cross;

        // slew the servo, according to the rampUp (direction) variable.
        if (servoLeft) {
            // Keep stepping up until we hit the max value
            if (position < MAX_POS ) {
                position += INCREMENT ;

            }
        }

        if (servoRigh) {
            // Keep stepping up until we hit the max value
            if (position > MIN_POS ) {
                position -= INCREMENT ;

            }
        }



        // WRITE OUTPUTS
        leftDrive.setPower(left);
        rightDrive.setPower(right);
        intake.setPower(intakeOn ? INTAKE_POWER : 0.0);
        servo.setPosition(position);


        // TELEMETRY
        telemetry.addData("Drive", "L %.2f | R %.2f", left, right);
        telemetry.addData("Intake", intakeOn ? "ON" : "OFF");

        servo.getPosition();
        telemetry.addData("posicao", position);



        telemetry.addLine()
                    .addData("Red", "%.3f", colors.red)
                    .addData("Green", "%.3f", colors.green)
                    .addData("Blue", "%.3f", colors.blue);

        if (colorSensor instanceof DistanceSensor) {
            telemetry.addData("Distance (cm)", "%.3f", ((DistanceSensor) colorSensor).getDistance(DistanceUnit.CM));
        }


        if(redColor >  greenColor && redColor >  blueColor ) {

            telemetry.addLine("the color of the object is red");
        }
        if (greenColor > 0.100 &&  redColor < 0.060  && 0.060 > blueColor ) {

            telemetry.addLine("the color of the object is green");
        }

        if (blueColor> redColor && blueColor> greenColor ) {

            telemetry.addLine("the color of the object is blue");
        }

        if (redColor < 0.003 && greenColor < 0.005 && blueColor < 0.005 ) {

            telemetry.addLine("Color not identified");
        }

        if (greenColor > 0.090 && redColor > 0.050 && blueColor < 0.060 ) {
            telemetry.addLine("the color of the object is Yellow");
        }
        if (redColor > 0.003 && redColor < 0.015 && greenColor > 0.005 && greenColor < 0.020 && blueColor > 0.005 && blueColor < 0.020  ) {

            telemetry.addLine("the color of the object is Black");
        }
        if (greenColor > 0.080 && blueColor > 0.080 && redColor < 0.120 ) {
            telemetry.addLine("the color of the object is White");
        }


        telemetry.addData("X coordinate", pos.x);
        telemetry.addData("Y coordinate", pos.y);
        telemetry.addData("Heading angle", pos.h);


        telemetry.update();

    }

    @Override
    public void stop() {
        leftDrive.setPower(0);
        rightDrive.setPower(0);
        intake.setPower(0);
    }
}

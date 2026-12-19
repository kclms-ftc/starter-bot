package org.firstinspires.ftc.teamcode.opmodes.teleop;

import static org.firstinspires.ftc.teamcode.state.gamepad_combo.*;
import static org.firstinspires.ftc.teamcode.state.gamepad_state.*;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Shooter;
import org.firstinspires.ftc.teamcode.state.gamepad_combo;
import org.firstinspires.ftc.teamcode.state.gamepad_state;

/**
 * @brief The main teleop which brings our subsystems together.
 *  vel - left stick x and y (gamepad1)
 *  rotation - right stick x (gamepad1)
 *  shooting - right bumper (gamepad1)
 *  increase intake - right trigger (gamepad1)
 *  decrease intake - left trigger (gamepad1)
 *  toggle drive mode - a button (gamepad1)
 *  konami code 360 spin - UP UP DOWN DOWN LEFT RIGHT LEFT RIGHT B A (gamepad1)
 */
@TeleOp
public class NovemberScrimmageTeleop extends OpMode {
    private final Intake intake = new Intake();
    private final Shooter shooter = new Shooter();
    private final Drivetrain drivetrain = new Drivetrain();

    // Snapshot of driver gamepad state
    private final gamepad_state g1 = new gamepad_state();
    private final gamepad_combo konami = combo_create(
            1000,
            BTN_DPAD_UP, BTN_DPAD_UP,
            BTN_DPAD_DOWN, BTN_DPAD_DOWN,
            BTN_DPAD_LEFT, BTN_DPAD_RIGHT,
            BTN_DPAD_LEFT, BTN_DPAD_RIGHT,
            BTN_B, BTN_A
    );

    private boolean is_field_oriented = true;
    private double spin_end_time = 0.0;

    /**
     * @brief Initialize our subsystems.
     *
     */
    @Override
    public void init() {
        intake.init(hardwareMap);
        drivetrain.init(hardwareMap);
        shooter.init(hardwareMap);
        telemetry.addLine("Hardware initialised");
    }

    @Override
    public void loop() {
        // update gamepad snapshot for current frame
        gamepad_update(g1, gamepad1);

        // --- Inputs & Combos ---
        if (combo_update(konami, g1, System.nanoTime())) {
            spin_end_time = getRuntime() + 0.8; // spin for 0.8 seconds
        }

        double intakePower = g1.rt - g1.lt;
        boolean shootButton = is_held(g1, BTN_RB);
        if (is_pressed(g1, BTN_A)) {
            is_field_oriented = !is_field_oriented;
        }

        // --- Drivetrain ---
        if (getRuntime() < spin_end_time) {
            drivetrain.robotOrientedDrive(0, 0, 1.0);
        } else if (is_field_oriented) {
            drivetrain.fieldOrientedDrive(-g1.ly, g1.lx, g1.rx);
        } else {
            drivetrain.robotOrientedDrive(-g1.ly, g1.lx, g1.rx);
        }

        // --- Shooter Code ---
        shooter.shooterSequence(shootButton);
        boolean readyToShoot = shooter.isReadyToLaunch(shootButton);

        // --- Intake Code ---
        if (readyToShoot) {
            intakePower += 0.5;
        }
        intake.setPower(intakePower);

        // --- Telemetry ---
        telemetry.addData("drive mode", is_field_oriented ? "field-oriented" : "robot-oriented");
        telemetry.addData("triggers", "left (%.2f), right (%.2f)", g1.lt, g1.rt);
        telemetry.addData("Intake Power", "%.2f", intakePower);
        telemetry.addData("Currently shooting", readyToShoot);
    }
}
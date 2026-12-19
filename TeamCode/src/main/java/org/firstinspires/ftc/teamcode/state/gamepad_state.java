package org.firstinspires.ftc.teamcode.state;

import com.qualcomm.robotcore.hardware.Gamepad;

/**
 * @brief gamepad snapshot with stick deltas, deals with all gamepad stuff
 * @note We use a bitmask here bcause it is incredibly quick to pass integer bitmasks, and easy to
 * detect for the caller the current state of a button.
 * buttons - holds cur active state (1 is held, 0 is rel)
 * prev_buttons - holds state of buttons from the previous tick (loop)
 * pressed - (curr & ~prev) finds bits that went from 0 - 1
 * released - (~curr & prev) finds bits that went from 1 - 0
 * for instance, (state.buttons & BTN_A) != 0 checks if bit 0 is set (if A is being held)
 */
public class gamepad_state {
    public static final double TRIGGER_BTN_THRESHOLD = 0.25;
    private static final double AXIS_EPS = 1e-6;
    public static final int BTN_A = 1 << 0; // bit 0 is A
    public static final int BTN_B = 1 << 1; // bit 1 is B
    public static final int BTN_X = 1 << 2; // bit 2, X
    public static final int BTN_Y = 1 << 3; // bit 3, Y
    public static final int BTN_LB = 1 << 4; // bit 4, LB
    public static final int BTN_RB = 1 << 5; // bit 5, RB
    public static final int BTN_DPAD_UP = 1 << 6; // bit 6, dpad up
    public static final int BTN_DPAD_DOWN = 1 << 7; // bit 7, dpad down
    public static final int BTN_DPAD_LEFT = 1 << 8; // bit 8, dpad left
    public static final int BTN_DPAD_RIGHT = 1 << 9; // bit 9, dpad right
    public static final int BTN_START = 1 << 10; // bit 10, start
    public static final int BTN_BACK = 1 << 11; // bit 11, back
    public static final int BTN_LSTICK = 1 << 12; // bit 12, l3
    public static final int BTN_RSTICK = 1 << 13; // bit 13, r3
    public static final int BTN_LT = 1 << 14; // bit 14, left trigger above threshold
    public static final int BTN_RT = 1 << 15; // bit 15, right trigger above threshold

    // cur analog axes
    public double lx; public double ly;
    public double rx; public double ry;
    public double lt; public double rt;

    public double d_lx; public double d_ly; public double d_rx; public double d_ry;

    // bitmask btn states
    public int buttons; // cur state bitmask where set bit means button is active
    public int prev_buttons; // state bitmask from prev loop
    public int pressed; // curr & ~prev
    public int released; // ~curr & prev

    private static int pack_buttons(Gamepad gp) {
        int mask = 0;
        if (gp.a) {
            mask |= BTN_A;
        }
        if (gp.b) {
            mask |= BTN_B;
        }
        if (gp.x) {
            mask |= BTN_X;
        }
        if (gp.y) {
            mask |= BTN_Y;
        }
        if (gp.left_bumper) {
            mask |= BTN_LB;
        }
        if (gp.right_bumper) {
            mask |= BTN_RB;
        }
        if (gp.dpad_up) {
            mask |= BTN_DPAD_UP;
        }
        if (gp.dpad_down) {
            mask |= BTN_DPAD_DOWN;
        }
        if (gp.dpad_left) {
            mask |= BTN_DPAD_LEFT;
        }
        if (gp.dpad_right) {
            mask |= BTN_DPAD_RIGHT;
        }
        if (gp.start) {
            mask |= BTN_START;
        }
        if (gp.back) {
            mask |= BTN_BACK;
        }
        if (gp.left_stick_button) {
            mask |= BTN_LSTICK;
        }
        if (gp.right_stick_button) {
            mask |= BTN_RSTICK;
        }
        if (gp.left_trigger > TRIGGER_BTN_THRESHOLD) {
            mask |= BTN_LT;
        }
        if (gp.right_trigger > TRIGGER_BTN_THRESHOLD) {
            mask |= BTN_RT;
        }
        return mask;
    }

    /**
     * @brief sample a hardware gamepad into state and compute deltas
     * @return true if any stick moved or any button changed state
     */
    public static boolean gamepad_update(gamepad_state state, Gamepad gp) {
        if (gp == null || state == null) {
            return false;
        }
        double nlx = gp.left_stick_x; double nly = gp.left_stick_y;
        double nrx = gp.right_stick_x; double nry = gp.right_stick_y;
        state.d_lx = nlx - state.lx; state.d_ly = nly - state.ly;
        state.d_rx = nrx - state.rx; state.d_ry = nry - state.ry;
        state.lx = nlx; state.ly = nly;
        state.rx = nrx; state.ry = nry;
        state.lt = gp.left_trigger; state.rt = gp.right_trigger;

        int prev = state.buttons; int curr = pack_buttons(gp);
        state.prev_buttons = prev;
        state.buttons = curr;
        state.pressed = curr & ~prev;
        state.released = ~curr & prev;

        return state.pressed != 0
                || state.released != 0
                || Math.abs(state.d_lx) > AXIS_EPS
                || Math.abs(state.d_ly) > AXIS_EPS
                || Math.abs(state.d_rx) > AXIS_EPS
                || Math.abs(state.d_ry) > AXIS_EPS;
    }

    /**
     * @brief Copy one gamepad_state snap into another w/o any allocation
     */
    public static void gamepad_copy(gamepad_state src, gamepad_state dest) {
        dest.lx = src.lx;
        dest.ly = src.ly;
        dest.rx = src.rx;
        dest.ry = src.ry;
        dest.lt = src.lt;
        dest.rt = src.rt;
        dest.d_lx = src.d_lx;
        dest.d_ly = src.d_ly;
        dest.d_rx = src.d_rx;
        dest.d_ry = src.d_ry;
        dest.buttons = src.buttons;
        dest.prev_buttons = src.prev_buttons;
        dest.pressed = src.pressed;
        dest.released = src.released;
    }

    /**
     * @brief zero all fields because encapsulation or something
     */
    public static void gamepad_reset(gamepad_state state) {
        state.lx = 0.0;
        state.ly = 0.0;
        state.rx = 0.0;
        state.ry = 0.0;
        state.lt = 0.0;
        state.rt = 0.0;
        state.d_lx = 0.0;
        state.d_ly = 0.0;
        state.d_rx = 0.0;
        state.d_ry = 0.0;
        state.buttons = 0;
        state.prev_buttons = 0;
        state.pressed = 0;
        state.released = 0;
    }

    /**
     * @brief check if a button is held
     * @param state gamepad_state to check
     * @param flag the button to check for, using the bitmask flags above
     */
    public static boolean is_held(gamepad_state state, int flag) {
        return (state.buttons & flag) != 0;
    }


    /**
     * @brief check if a button was pressed
     * @param state gamepad_state to check
     * @param flag the button to check for, using the bitmask flags above
     */
    public static boolean is_pressed(gamepad_state state, int flag) {
        return (state.pressed & flag) != 0;
    }

    /**
     * @brief check if a button was released
     * @param state gamepad_state to check
     * @param flag the button to check for, using the bitmask flags above
     */
    public static boolean is_released(gamepad_state state, int flag) {
        return (state.released & flag) != 0;
    }

}


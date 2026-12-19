package org.firstinspires.ftc.teamcode.state;

public class gamepad_combo {
    public int[] steps;
    public long window_ns;
    public int idx;
    public long l_ns; // timestamp of the last combo press
    /**
     * @brief LUT of how many of your most recent button presses match the first n buttons of the combo
     * @note big explanation incoming
     * essentially, if using the konami code as an example (UP UP DOWN DOWN LEFT RIGHT LEFT RIGHT B A START)
     * if i had done UP, UP, fail[0] would be zero (cannot have restarted the combo) and fail[1] would have been 1 since if i had done
     * UP, UP, UP, i could restart from idx 1 (up is equal to up)
     * fail[2] would be zero, since it does not match the start of the combo (down != up) and i could not have restarted the combo
     */
    public int[] fail;
    /**
     * @brief create a combo of buttons, e.g up up down down left right left right ba start
     * @param window_ms max time you want between button presses
     * @param steps the buttons in the combo, varargs so you can pass as many as you want
     */
    public static gamepad_combo combo_create(long window_ms, int... steps) { // varargs, so you can pass multiple bitmasks (your buttons)
        if (steps.length == 0) throw new IllegalArgumentException("combo needs steps");
        gamepad_combo c = new gamepad_combo(); c.steps = steps;
        c.window_ns = window_ms * 1_000_000L; // nanotime is in nanoseconds (shocker)
        // precompute the LUT
        c.fail = new int[steps.length];
        for (int i = 1, k = 0; i < steps.length; i++) {
            while (k > 0 && steps[i] != steps[k]) k = c.fail[k - 1];
            if (steps[i] == steps[k]) k++;
            c.fail[i] = k;
        }
        return c;
    }

    /**
     * @brief update and check if a combo has been pressed
     * @param c the combo to check
     * @param s the gamepad
     * @param now_ns the current time in nanoseconds (js pass System.nanoTime())
     */
    public static boolean combo_update(gamepad_combo c, gamepad_state s, long now_ns) {
        if (s.pressed == 0) return false; // do this first so its fast
        if (c.idx > 0 && now_ns - c.l_ns > c.window_ns) c.idx = 0; // too slow
        while (true) {
            int want = c.steps[c.idx]; // the btn we want
            if (((s.pressed & want) != 0) && (s.pressed & ~want) == 0) {
                c.idx++; // it was successfully pressed !
                c.l_ns = now_ns;
                if (c.idx == c.steps.length) {
                    c.idx = 0;
                    return true;
                }
                return false;
            }
            if (c.idx == 0) return false; // wrong btn and no progress
            c.idx = c.fail[c.idx - 1]; // fall back to the longest still valid start and retry
        }
    }
}

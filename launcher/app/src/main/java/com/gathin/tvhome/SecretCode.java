package com.gathin.tvhome;

import android.view.KeyEvent;

/** Up Up Down Down Left Right Left Right, with no pause longer than two seconds. */
final class SecretCode {
    private static final int[] CODE = {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT};
    private static final long GAP_MS = 2000;

    private int at;
    private long last;

    /** Feed every key press; true on the one that completes the code. */
    boolean press(int key, long time) {
        if (time - last > GAP_MS) at = 0;
        last = time;
        // A third Up still counts as the second one.
        if (key != CODE[at]) at = key != CODE[0] ? 0 : at == 2 ? 2 : 1;
        else at++;
        if (at < CODE.length) return false;
        at = 0;
        return true;
    }
}

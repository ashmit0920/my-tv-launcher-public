package com.gathin.tvhome;

import android.accessibilityservice.AccessibilityService;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * Turns the TV off after a while, whatever is playing. Only an accessibility service may do that, so this one is
 * switched on with a timer and switches itself off with it. It asks for no events, no keys and nothing on the screen.
 */
public final class SleepTimer extends AccessibilityService {
    static final String AT = "sleep_at", ALLOWED = "sleep_allowed";
    static final int[] MINUTES = {30, 60, 90};
    private static final int MORE = 30;
    private static final long MINUTE = 60_000;
    private static SleepTimer running;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private View warning;
    private final BroadcastReceiver screenOff = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            end();   // turned off by hand
        }
    };

    private static SharedPreferences choices(Context context) {
        return context.getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
    }

    /** When the TV turns off, or 0. */
    static long at(Context context) {
        long at = choices(context).getLong(AT, 0);
        return at > System.currentTimeMillis() ? at : 0;
    }

    static String clock(long at) {
        LocalTime time = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).toLocalTime();
        return DayNight.time(time.getHour() * 60 + time.getMinute());
    }

    static boolean isRunning() {
        return running != null;
    }

    /** False when the TV doesn't let the launcher do it. */
    static boolean start(Context context, int minutes) {
        choices(context).edit().putLong(AT, System.currentTimeMillis() + minutes * MINUTE).commit();
        if (running != null) {
            running.plan();
            return true;
        }
        try {
            ContentResolver settings = context.getContentResolver();
            String name = new ComponentName(context, SleepTimer.class).flattenToString();
            String others = without(Settings.Secure.getString(settings, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES), name);
            Settings.Secure.putString(settings, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, others);   // a leftover would not start again
            Settings.Secure.putString(settings, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, others.isEmpty() ? name : others + ":" + name);
            Settings.Secure.putInt(settings, Settings.Secure.ACCESSIBILITY_ENABLED, 1);
            return true;
        } catch (SecurityException e) {
            choices(context).edit().remove(AT).apply();
            return false;
        }
    }

    static void stop(Context context) {
        choices(context).edit().remove(AT).commit();
        if (running != null) running.end();
    }

    /** The list of services without this one; the others stay as they are. */
    static String without(String list, String name) {
        StringBuilder left = new StringBuilder();
        for (String one : (list == null ? "" : list).split(":")) {
            if (!one.isEmpty() && !one.equals(name)) left.append(left.length() == 0 ? "" : ":").append(one);
        }
        return left.toString();
    }

    @Override protected void onServiceConnected() {
        running = this;
        registerReceiver(screenOff, new IntentFilter(Intent.ACTION_SCREEN_OFF));
        plan();
    }

    private void plan() {
        handler.removeCallbacksAndMessages(null);
        hide();
        long left = at(this) - System.currentTimeMillis();
        if (left <= 0) {
            end();
            return;
        }
        handler.postDelayed(this::warn, Math.max(0, left - MINUTE));
        handler.postDelayed(this::sleep, left);
    }

    private void sleep() {
        hide();
        performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
        handler.postDelayed(this::end, 3000);
    }

    /** No timer, no permission. */
    private void end() {
        choices(this).edit().remove(AT).apply();
        handler.removeCallbacksAndMessages(null);
        hide();
        if (running == this) running = null;
        disableSelf();
    }

    @Override public boolean onUnbind(Intent intent) {
        handler.removeCallbacksAndMessages(null);
        hide();
        if (running == this) running = null;
        try {
            unregisterReceiver(screenOff);
        } catch (IllegalArgumentException ignored) {
            // Never connected.
        }
        return super.onUnbind(intent);
    }

    /** Deadpool over whatever is playing, for the last minute. */
    private void warn() {
        float density = getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(this) {
            private boolean pressed;

            @Override public boolean dispatchKeyEvent(KeyEvent event) {
                int key = event.getKeyCode();
                if (key == KeyEvent.KEYCODE_VOLUME_UP || key == KeyEvent.KEYCODE_VOLUME_DOWN || key == KeyEvent.KEYCODE_VOLUME_MUTE) return false;
                if (event.getAction() == KeyEvent.ACTION_DOWN) {
                    pressed = true;
                    return true;
                }
                if (!pressed) return true;   // was down before this came up
                if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) SleepTimer.start(SleepTimer.this, MORE);
                else if (key == KeyEvent.KEYCODE_BACK) SleepTimer.stop(SleepTimer.this);
                else hide();
                return true;
            }
        };
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout bubble = new LinearLayout(this);
        bubble.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable white = new GradientDrawable();
        white.setColor(0xFFFFFFFF);
        white.setCornerRadius(18 * density);
        bubble.setBackground(white);
        bubble.setPadding(Math.round(18 * density), Math.round(10 * density), Math.round(18 * density), Math.round(11 * density));
        bubble.addView(words("Sleep time! TV off in one minute.", 18, 0xFF111111, R.font.outfit_medium));
        bubble.addView(words("OK: " + MORE + " more minutes  \u00B7  Back: keep it on", 14, 0xFF555555, R.font.outfit_regular));
        row.addView(bubble);
        ImageView buddy = new ImageView(this);
        buddy.setImageResource(R.drawable.dock_buddy);
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(Math.round(70 * density), Math.round(100 * density));
        size.setMarginStart(Math.round(8 * density));
        row.addView(buddy, size);
        WindowManager.LayoutParams place = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
        place.gravity = Gravity.BOTTOM | Gravity.END;
        place.x = place.y = Math.round(36 * density);
        row.setFocusableInTouchMode(true);
        getSystemService(WindowManager.class).addView(row, place);
        row.requestFocus();
        warning = row;
    }

    private TextView words(String text, float size, int color, int font) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(getResources().getFont(font));
        return view;
    }

    private void hide() {
        if (warning != null) getSystemService(WindowManager.class).removeView(warning);
        warning = null;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override public void onInterrupt() {
    }
}

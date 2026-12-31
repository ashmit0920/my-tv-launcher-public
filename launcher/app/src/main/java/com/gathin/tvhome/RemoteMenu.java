package com.gathin.tvhome;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** A small glass menu in the middle of the screen for what the remote may change: OK does a row's thing, left and right turn its value. */
final class RemoteMenu extends Dialog {
    private static final List<Dialog> OPEN = new ArrayList<>();
    private final LinearLayout panel;
    private final List<Runnable> values = new ArrayList<>();
    private final float density;

    RemoteMenu(Context context, CharSequence title) {
        super(context, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        density = context.getResources().getDisplayMetrics().density;
        panel = panel(context, density, title);
        android.widget.ScrollView scroll = new android.widget.ScrollView(context);   // for more rows than fit
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFocusable(false);
        panel.setBackground(null);   // the glass stays still while the rows move
        scroll.setBackgroundResource(R.drawable.glass_panel);
        scroll.setClipToOutline(true);
        scroll.addView(panel);
        setContentView(page(context, scroll, density));
        ((FrameLayout.LayoutParams) scroll.getLayoutParams()).setMargins(0, Math.round(30 * density), 0, Math.round(30 * density));
        track(this);
    }

    /** Closes what is still open when Home goes away. */
    static void closeAll() {
        for (Dialog dialog : new ArrayList<>(OPEN)) dialog.dismiss();
    }

    private static void track(Dialog dialog) {
        OPEN.add(dialog);
        dialog.setOnDismissListener(d -> OPEN.remove(dialog));
    }

    /** Also when closing this one; the bookkeeping stays. */
    RemoteMenu onClose(Runnable action) {
        setOnDismissListener(d -> {
            OPEN.remove(this);
            action.run();
        });
        return this;
    }

    /** A row that closes the menu and does this. */
    RemoteMenu row(CharSequence label, Runnable action) {
        return row(label, null, () -> {
            dismiss();
            action.run();
        }, null);
    }

    /**
     * @param value what the row says at its end, asked again after every change; null for nothing
     * @param ok    for OK; null to turn the value one step on
     * @param turn  for left (-1) and right (1); null when there is nothing to turn
     */
    RemoteMenu row(CharSequence label, Supplier<String> value, Runnable ok, IntConsumer turn) {
        line(panel, density, label, value, ok, turn, values, this::refresh);
        return this;
    }

    /** One such row at the end of any list; what keeps its value fresh goes into values. */
    static View line(LinearLayout panel, float density, CharSequence label, Supplier<String> value, Runnable ok, IntConsumer turn,
                     List<Runnable> values, Runnable refresh) {
        View row = android.view.LayoutInflater.from(panel.getContext()).inflate(R.layout.item_input, panel, false);
        row.findViewById(R.id.icon).setVisibility(View.GONE);
        row.findViewById(R.id.dot).setVisibility(View.GONE);
        TextView name = row.findViewById(R.id.title), status = row.findViewById(R.id.status);
        name.setText(label);
        status.setTextSize(14);
        status.setMaxWidth(Math.round(230 * density));
        status.setSingleLine(true);
        status.setEllipsize(android.text.TextUtils.TruncateAt.END);
        status.setVisibility(value == null ? View.GONE : View.VISIBLE);
        if (value != null) values.add(() -> {
            String now = value.get();
            status.setText(turn == null ? now : "\u2039  " + now + "  \u203A");
            row.setContentDescription(label + ", " + now);
        });
        Runnable act = ok != null ? ok : () -> turn.accept(1);
        row.setOnClickListener(v -> {
            act.run();
            refresh.run();
        });
        boolean[] pressed = {false};   // the key that opened the menu may still be down
        row.setOnKeyListener((v, key, event) -> {
            boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
            if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT) {
                if (down && turn != null) {
                    turn.accept(key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                    refresh.run();
                }
                return true;
            }
            if (key != KeyEvent.KEYCODE_DPAD_CENTER && key != KeyEvent.KEYCODE_ENTER && key != KeyEvent.KEYCODE_NUMPAD_ENTER) return false;
            if (down) {
                if (event.getRepeatCount() == 0) pressed[0] = true;
            } else if (pressed[0]) {
                pressed[0] = false;
                v.performClick();
            }
            return true;
        });
        panel.addView(row);
        return row;
    }

    void refresh() {
        for (Runnable value : values) value.run();
    }

    RemoteMenu open() {
        refresh();
        Activity activity = activity(getContext());
        if (activity != null && (activity.isFinishing() || activity.isDestroyed())) return this;
        show();
        if (panel.getChildCount() > 1) panel.getChildAt(1).requestFocus();
        return this;
    }

    /** Something that can't be taken back is asked once more, with No picked. */
    static void sure(Context context, String question, Runnable yes) {
        new RemoteMenu(context, question).row("No", () -> { }).row("Yes", yes).open();
    }

    /** The TV's keyboard for a few words; nothing happens when they are left empty. */
    static void type(Context context, String title, String now, Consumer<String> done) {
        Activity activity = activity(context);
        if (activity != null && (activity.isFinishing() || activity.isDestroyed())) return;
        float density = context.getResources().getDisplayMetrics().density;
        Dialog dialog = new Dialog(context, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        LinearLayout panel = panel(context, density, title);
        EditText field = new EditText(context);
        field.setText(now);
        field.setSelection(field.length());
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        field.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        field.setTextSize(20);
        field.setTextColor(Color.WHITE);
        field.setTypeface(context.getResources().getFont(R.font.outfit_regular));
        GradientDrawable box = new GradientDrawable();
        box.setColor(0x24FFFFFF);
        box.setCornerRadius(12 * density);
        box.setStroke(Math.round(1.5f * density), 0xB3FFFFFF);
        field.setBackground(box);
        int pad = Math.round(12 * density);
        field.setPadding(pad, pad, pad, pad);
        field.setOnEditorActionListener((v, action, event) -> {
            if (event != null && event.getAction() != KeyEvent.ACTION_DOWN) return true;
            String words = clean(field.getText().toString());
            // The keyboard closes itself on its tick but the TV still counts it as open, and would not show it for a
            // next question: put away properly, and what comes next waits until it is gone.
            context.getSystemService(android.view.inputmethod.InputMethodManager.class).hideSoftInputFromWindow(field.getWindowToken(), 0);
            dialog.dismiss();
            if (!words.isEmpty()) new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> done.accept(words), 400);
            return true;
        });
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(Math.round(8 * density), 0, Math.round(8 * density), Math.round(10 * density));
        panel.addView(field, place);
        FrameLayout page = page(context, panel, density);
        ((FrameLayout.LayoutParams) panel.getLayoutParams()).gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;   // the keyboard is below
        ((FrameLayout.LayoutParams) panel.getLayoutParams()).topMargin = Math.round(70 * density);
        dialog.setContentView(page);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        track(dialog);
        dialog.show();
        field.requestFocus();
    }

    /** One line, and without the sign that parts the calendar's own files. */
    static String clean(String words) {
        return words.replaceAll("[|\\r\\n\\t]+", " ").replaceAll(" +", " ").trim();
    }

    private static LinearLayout panel(Context context, float density, CharSequence title) {
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundResource(R.drawable.glass_panel);
        int pad = Math.round(8 * density);
        panel.setPadding(pad, pad, pad, pad);
        TextView head = new TextView(context);
        head.setText(title);
        head.setTextSize(18);
        head.setTextColor(Color.WHITE);
        head.setTypeface(context.getResources().getFont(R.font.outfit_medium));
        head.setPadding(Math.round(12 * density), Math.round(8 * density), Math.round(12 * density), Math.round(10 * density));
        panel.addView(head);
        return panel;
    }

    private static FrameLayout page(Context context, View panel, float density) {
        FrameLayout page = new FrameLayout(context);
        page.setBackgroundColor(0x80000000);
        page.addView(panel, new FrameLayout.LayoutParams(Math.round(440 * density), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        return page;
    }

    private static Activity activity(Context context) {
        for (Context c = context; c instanceof ContextWrapper; c = ((ContextWrapper) c).getBaseContext()) if (c instanceof Activity) return (Activity) c;
        return null;
    }
}

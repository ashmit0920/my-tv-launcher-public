package com.gathin.tvhome;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** Remote-friendly settings owned by the launcher; system settings stay one row away. */
public final class LauncherSettingsActivity extends Activity {
    @Override
    protected void attachBaseContext(android.content.Context base) {
        super.attachBaseContext(LauncherLocale.wrap(base));   // locale
    }

    static final String EXTRA_REORDER = "com.gathin.tvhome.extra.REORDER_FROM_SETTINGS";
    private static final int[] DOCK_OPACITIES = {100, 70, 50, 30};
    private static final String[] CLOCK_FORMATS = {"system", "12", "24"};
    private final List<Runnable> values = new ArrayList<>();
    private SharedPreferences choices;
    private float density;
    private LinearLayout panel;
    private ScrollView scroll;
    private TextView hint;
    private int columns, rowsBelowDock, dockOpacity;
    private String clockFormat, name;
    private boolean animations, advancedEffects;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        choices = getSharedPreferences(Config.SETTINGS_NAME, MODE_PRIVATE);
        density = getResources().getDisplayMetrics().density;
        Config config = Config.load(this);
        read(config);
        setContentView(page());

        head("Look");
        row(getString(R.string.wallpaper_label), this::wallpaper, this::showWallpaperPicker, null, "The picture behind Home");
        row("Cards", () -> GlassTint.solid(choices) ? "Solid" : "Glass", null, by -> {
            choices.edit().putBoolean(GlassTint.KEY, !GlassTint.solid(choices)).apply();
            changed();
        }, "Glass lets the picture show through");
        row("Tonight card", () -> Tonight.name(Tonight.from(choices)), null, by -> {
            int at = 0;
            for (int i = 0; i < Tonight.HOURS.length; i++) if (Tonight.HOURS[i] == Tonight.from(choices)) at = i;
            choices.edit().putInt(Tonight.KEY, Tonight.HOURS[step(at, by, Tonight.HOURS.length)]).apply();
            changed();
        }, "What you left half watched");
        row("Dock glass", () -> dockOpacity + "%", null, by -> {
            dockOpacity = DOCK_OPACITIES[step(indexOf(DOCK_OPACITIES, dockOpacity), by, DOCK_OPACITIES.length)];
            choices.edit().putInt(Config.DOCK_OPACITY_KEY, dockOpacity).apply();
            changed();
        }, "How solid the band behind the apps is");
        row(getString(R.string.dream_name), this::clock, null, by -> {
            clockFormat = CLOCK_FORMATS[step(java.util.Arrays.asList(CLOCK_FORMATS).indexOf(clockFormat), by, CLOCK_FORMATS.length)];
            choices.edit().putString(Config.CLOCK_FORMAT_KEY, clockFormat).apply();
            changed();
        }, "System follows the TV's own clock");

        head("You");
        row("Your name", () -> name, () -> RemoteMenu.type(this, "Your name in the greeting", name, words -> {
            name = words;
            choices.edit().putString(Config.NAME_KEY, words).apply();
            changed();
            refresh();
        }), null, "Good evening, and then this");
        row("Weather city", () -> Config.weatherCity, () -> RemoteMenu.type(this, "Which city?", Config.weatherCity, this::findCity), null, "The weather and air on the first card");
        if (Roast.on) row("Deadpool talks", () -> Roast.often(Roast.every), null, by -> {
            int at = 2;
            for (int i = 0; i < Roast.MINUTES.length; i++) if (Roast.MINUTES[i] == Roast.every) at = i;
            Roast.every = Roast.MINUTES[step(at, by, Roast.MINUTES.length)];
            choices.edit().putInt(Roast.EVERY, Roast.every).apply();
            changed();
        }, "While Home shows, and each time you come back");

        head("Apps");
        if (config.launcherSettingsButton) row(getString(R.string.reorder), null, () -> {
            setResult(RESULT_OK, new Intent().putExtra(EXTRA_REORDER, true));
            finish();
        }, null, "Move, add or take away the apps on Home");
        row(getString(R.string.columns_label), () -> "" + columns, null, by -> {
            columns = 4 + step(columns - 4, by, 4);
            choices.edit().putInt("columns", columns).apply();
            changed();
        }, "Fewer apps are larger");
        row(getString(R.string.rows_below_dock_label), () -> "" + rowsBelowDock, null, by -> {
            rowsBelowDock = step(rowsBelowDock, by, 4);
            choices.edit().putInt(Config.ROWS_BELOW_DOCK_KEY, rowsBelowDock).apply();
            changed();
        }, "More apps under the dock");
        if (Config.continueRow) row("Continue Watching", this::continueApps, this::showContinueApps, null, "Which apps may show their films and series on Home");
        if (config.openOnStartChoice) row(getString(R.string.open_on_start_label), this::openOnStartLabel, this::showOpenOnStartPicker, null, "An app that opens by itself when the TV starts");

        head("Motion");
        row("Animations", () -> getString(animations ? R.string.on : R.string.off), null, by -> {
            animations = !animations;
            if (!animations) advancedEffects = false;
            choices.edit().putBoolean("animations", animations).putBoolean("advanced_effects", advancedEffects).apply();
            changed();
        }, "Smooth moves; off is the quickest");
        row(getString(R.string.advanced_effects), () -> getString(advancedEffects ? R.string.on : R.string.off), null, by -> {
            if (!animations) {
                Toast.makeText(this, "Turn Animations on first", Toast.LENGTH_SHORT).show();
                return;
            }
            advancedEffects = !advancedEffects;
            choices.edit().putBoolean("advanced_effects", advancedEffects).apply();
            changed();
        }, "A lifted app, icon zoom and soft colours; needs a little more memory");

        head("TV");
        row("Back to My Theme", () -> hasOnTvChoices() ? "" : "Nothing changed", () -> {
            if (hasOnTvChoices()) RemoteMenu.sure(this, "Undo what was changed on this page?", this::followTheme);
        }, null, "Undoes the choices made here; jokes and the calendar stay");
        row(getString(R.string.home_settings), null, () -> open(new Intent(this, HomeSettingsActivity.class)), null, "What the Home button opens");
        row(getString(R.string.tv_settings), null, () -> open(SystemSettings.intent(this, Settings.ACTION_SETTINGS)), null, "Network, sound, picture and the rest");
        refresh();
        panel.getChildAt(1).requestFocus();
    }

    private void read(Config config) {
        columns = config.columns;
        rowsBelowDock = config.rowsBelowDock;
        dockOpacity = config.dockOpacity;
        clockFormat = config.clockFormat;
        name = config.greetingName;
        animations = config.animations;
        advancedEffects = config.animations && config.advancedEffects;
    }

    // ---- the page: a glass panel over Home -------------------------------------------------------

    private View page() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.glass_panel);
        card.setPadding(px(10), px(14), px(10), px(12));
        if (getResources().getBoolean(R.bool.rtl_menu_bar)) card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView title = words(getString(R.string.launcher_settings), 24, 0xFFFFFFFF, R.font.outfit_light);
        title.setPadding(px(12), 0, px(12), px(4));
        card.addView(title);
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFocusable(false);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(px(26));
        scroll.addView(panel);
        card.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        View line = new View(this);
        line.setBackgroundColor(0x22FFFFFF);
        LinearLayout.LayoutParams thin = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, px(1)));
        thin.setMargins(px(12), px(6), px(12), px(8));
        card.addView(line, thin);
        hint = words("", 13, 0xB3FFFFFF, R.font.outfit_regular);
        hint.setSingleLine(true);
        hint.setPadding(px(12), 0, px(12), 0);
        card.addView(hint);
        FrameLayout page = new FrameLayout(this);
        page.setBackgroundColor(0xA6000000);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(px(560), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER);
        place.setMargins(0, px(34), 0, px(34));
        page.addView(card, place);
        return page;
    }

    private void head(String name) {
        TextView head = words(name, 12, 0x99FFFFFF, R.font.outfit_medium);
        head.setLetterSpacing(0.06f);
        head.setPadding(px(12), px(panel.getChildCount() == 0 ? 8 : 16), px(12), px(4));
        panel.addView(head);
    }

    private void row(String label, Supplier<String> value, Runnable ok, IntConsumer turn, String about) {
        View row = RemoteMenu.line(panel, density, label, value, ok, turn, values, this::refresh);
        boolean first = panel.getChildCount() == 2;
        row.setOnFocusChangeListener((v, focused) -> {
            if (!focused) return;
            hint.setText(turn != null ? about + "  \u00B7  left and right change it" : about);
            if (first) scroll.post(() -> scroll.smoothScrollTo(0, 0));   // its heading too
        });
    }

    private TextView words(String text, float size, int color, int font) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(getResources().getFont(font));
        return view;
    }

    private int px(float dp) {
        return Math.round(dp * density);
    }

    private void refresh() {
        for (Runnable value : values) value.run();
    }

    /** The next or the one before, round and round; a value that is not in the list starts at its first. */
    static int step(int at, int by, int count) {
        return at < 0 ? 0 : Math.floorMod(at + by, count);
    }

    private static int indexOf(int[] all, int value) {
        for (int i = 0; i < all.length; i++) if (all[i] == value) return i;
        return -1;
    }

    // ---- what the rows say and open --------------------------------------------------------------

    private String clock() {
        return getString("12".equals(clockFormat) ? R.string.clock_format_12 : "24".equals(clockFormat) ? R.string.clock_format_24 : R.string.clock_format_system);
    }

    private String wallpaper() {
        if (choices.getBoolean(DayNight.ON, false)) return "Day and night";
        String current = choices.getString(Config.WALLPAPER_CHOICE_KEY, null);
        return current == null ? getString(R.string.wallpaper_theme_default) : "none".equals(current) ? getString(R.string.wallpaper_none) : tidy(current);
    }

    /** "04-misty-lake_2.jpg" as "Misty Lake 2". */
    static String tidy(String file) {
        String name = file.replaceFirst("\\.[A-Za-z0-9]+$", "").replaceAll("[-_]+", " ").replaceFirst("^\\d+ +", "").trim();
        StringBuilder words = new StringBuilder();
        for (String word : name.split(" +")) if (!word.isEmpty()) words.append(words.length() == 0 ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        return words.length() == 0 ? file : words.toString();
    }

    private void findCity(String words) {
        new Thread(() -> {
            List<Place> found = Place.find(words);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (found == null || found.isEmpty()) {
                    Toast.makeText(this, found == null ? "No answer. Is the TV online?" : "No city called " + words, Toast.LENGTH_LONG).show();
                    return;
                }
                RemoteMenu menu = new RemoteMenu(this, "Which one?");
                for (Place place : found) menu.row(place.label, () -> {
                    Config.weatherCity = place.name;
                    choices.edit().putString(Config.CITY_KEY, place.name).putFloat(Config.LATITUDE_KEY, (float) place.latitude)
                            .putFloat(Config.LONGITUDE_KEY, (float) place.longitude).apply();
                    changed();
                    refresh();
                });
                menu.open();
            });
        }, "FindCity").start();
    }

    private void showWallpaperPicker() {
        File dir = Config.dir(this);
        List<File> images = new ArrayList<>(WallpaperRotation.images(dir == null ? null : new File(dir, "wallpapers")));
        // A theme with a single wallpaper.jpg offers that picture too (Config maps the choice back to it).
        File single = dir == null ? null : new File(dir, Config.WALLPAPER_NAME);
        if (single != null && single.isFile()) images.add(0, single);
        RemoteMenu menu = new RemoteMenu(this, getString(R.string.wallpaper_label));
        picture(menu, getString(R.string.wallpaper_theme_default), null);
        for (File image : images) picture(menu, tidy(image.getName()), image.getName());
        picture(menu, getString(R.string.wallpaper_none), "none");
        menu.open();
    }

    private void picture(RemoteMenu menu, String label, String choice) {
        boolean now = !choices.getBoolean(DayNight.ON, false) && java.util.Objects.equals(choice, choices.getString(Config.WALLPAPER_CHOICE_KEY, null));
        menu.row(label, () -> now ? "\u2713" : "", () -> {
            menu.dismiss();
            SharedPreferences.Editor edit = DayNight.clear(choices.edit()).putBoolean(DayNight.ON, false);   // one picture for all day
            if (choice == null) edit.remove(Config.WALLPAPER_CHOICE_KEY);
            else edit.putString(Config.WALLPAPER_CHOICE_KEY, choice);
            edit.apply();
            changed();
            Toast.makeText(this, R.string.wallpaper_applied, Toast.LENGTH_SHORT).show();
            refresh();
        }, null);
    }

    private String continueApps() {
        java.util.Set<String> off = ContinueApps.off(this);
        int on = 0, all = 0;
        for (String app : ContinueApps.publishers(this).values()) {
            all++;
            if (!off.contains(app)) on++;
        }
        return on == 0 ? getString(R.string.off) : on == all ? "All apps" : on + " of " + all + " apps";
    }

    /** On or off for every app that can fill the row, with what it shares at the moment. */
    private void showContinueApps() {
        new Thread(() -> {
            java.util.Map<String, String> apps = ContinueApps.publishers(this);
            List<WatchNextItem> all;
            try {
                all = ContinueApps.everything(this);
            } catch (RuntimeException e) {
                all = new ArrayList<>();
            }
            java.util.Map<String, String> labels = new java.util.LinkedHashMap<>();
            for (java.util.Map.Entry<String, String> app : apps.entrySet()) labels.put(app.getValue(), app.getKey() + "  \u00B7  " + ContinueApps.status(all, app.getValue()));
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                java.util.Set<String> off = ContinueApps.off(this);
                RemoteMenu menu = new RemoteMenu(this, "Continue Watching");
                for (java.util.Map.Entry<String, String> app : labels.entrySet()) {
                    menu.row(app.getValue(), () -> getString(off.contains(app.getKey()) ? R.string.off : R.string.on), null, by -> {
                        if (!off.remove(app.getKey())) off.add(app.getKey());
                        ContinueApps.setOff(this, off);
                        refresh();
                    });
                }
                menu.open();
            });
        }, "ContinueApps").start();
    }

    /** Off, then every app with a TV entry point by name. Saved at once; it is read on the next boot. */
    private void showOpenOnStartPicker() {
        PackageManager pm = getPackageManager();
        List<String[]> apps = new ArrayList<>();
        Intent tv = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        for (ResolveInfo r : pm.queryIntentActivities(tv, 0)) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(getPackageName())) continue;
            boolean seen = false;
            for (String[] a : apps) seen |= a[1].equals(pkg);
            if (!seen) apps.add(new String[]{r.loadLabel(pm).toString(), pkg});
        }
        Collections.sort(apps, (a, b) -> a[0].compareToIgnoreCase(b[0]));
        apps.add(0, new String[]{getString(R.string.off), ""});
        String current = choices.getString(OpenOnStart.KEY, "");
        RemoteMenu menu = new RemoteMenu(this, getString(R.string.open_on_start_label));
        for (String[] app : apps) menu.row(app[0], () -> app[1].equals(current) ? "\u2713" : "", () -> {
            menu.dismiss();
            if (app[1].isEmpty()) choices.edit().remove(OpenOnStart.KEY).apply();
            else {
                OpenOnStart.skipThisBoot(this);
                choices.edit().putString(OpenOnStart.KEY, app[1]).apply();
            }
            refresh();
        }, null);
        menu.open();
    }

    /** The picked app's name, its package when it is gone, or Off. */
    private String openOnStartLabel() {
        String pkg = choices.getString(OpenOnStart.KEY, "");
        if (pkg.isEmpty()) return getString(R.string.off);
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return pkg;
        }
    }

    private void followTheme() {
        DayNight.clear(choices.edit()).remove("columns").remove(Config.ROWS_BELOW_DOCK_KEY).remove("animations")
                .remove("advanced_effects").remove(Config.WALLPAPER_CHOICE_KEY).remove(DayNight.ON)
                .remove(Config.DOCK_OPACITY_KEY).remove(Config.CLOCK_FORMAT_KEY).remove(OpenOnStart.KEY).remove(GlassTint.KEY).remove(Tonight.KEY)
                .remove(Config.NAME_KEY).remove(Config.CITY_KEY).remove(Config.LATITUDE_KEY).remove(Config.LONGITUDE_KEY).remove(Roast.EVERY).commit();
        read(Config.load(this));
        changed();
        refresh();
    }

    /**
     * A choice was saved. Home rebuilds when it next resumes because the change count moved, whether these
     * settings are left with Back or with the remote's Home button (which cancels the activity result).
     */
    private void changed() {
        setResult(RESULT_OK);
        choices.edit().putLong(Config.SETTINGS_REVISION_KEY,
                choices.getLong(Config.SETTINGS_REVISION_KEY, 0) + 1).apply();
    }

    private boolean hasOnTvChoices() {
        return choices.contains("columns") || choices.contains(Config.ROWS_BELOW_DOCK_KEY)
                || choices.contains("animations") || choices.contains("advanced_effects")
                || choices.contains(Config.WALLPAPER_CHOICE_KEY) || choices.contains(Config.DOCK_OPACITY_KEY)
                || choices.contains(Config.CLOCK_FORMAT_KEY) || choices.contains(OpenOnStart.KEY) || choices.contains(GlassTint.KEY) || choices.contains(Tonight.KEY)
                || choices.contains(Config.NAME_KEY) || choices.contains(Config.CITY_KEY) || choices.contains(Roast.EVERY);
    }

    private void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, R.string.not_available, Toast.LENGTH_LONG).show();
        }
    }
}

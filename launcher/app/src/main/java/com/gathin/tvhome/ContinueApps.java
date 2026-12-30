package com.gathin.tvhome;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.database.Cursor;
import android.media.tv.TvContract;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Which apps fill the Continue Watching row, and with what. */
final class ContinueApps {
    /** Launcher settings: packages switched off. Everything else is on, apps installed later included. */
    private static final String OFF_KEY = "continue_apps_off";
    private static final String PUBLISH = "com.android.providers.tv.permission.WRITE_EPG_DATA";
    private static final int CONTINUE_MAX = 15, SUGGESTED_PER_APP = 5;

    private ContinueApps() {
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(Config.SETTINGS_NAME, Context.MODE_PRIVATE);
    }

    static Set<String> off(Context ctx) {
        return new HashSet<>(prefs(ctx).getStringSet(OFF_KEY, new HashSet<>()));
    }

    static void setOff(Context ctx, Set<String> packages) {
        prefs(ctx).edit().putStringSet(OFF_KEY, new HashSet<>(packages)).apply();
    }

    /** TV apps that may publish titles, name to package, in alphabetical order. */
    static Map<String, String> publishers(Context ctx) {
        PackageManager pm = ctx.getPackageManager();
        Map<String, String> found = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0)) {
            String pkg = r.activityInfo.packageName;
            try {
                PackageInfo info = pm.getPackageInfo(pkg, PackageManager.GET_PERMISSIONS);
                if (info.requestedPermissions != null && Arrays.asList(info.requestedPermissions).contains(PUBLISH)) {
                    found.put(pm.getApplicationLabel(info.applicationInfo).toString(), pkg);
                }
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        return found;
    }

    /** The two rows. */
    static final class Rows {
        final List<WatchNextItem> started = new ArrayList<>(), suggested = new ArrayList<>();
        /** Every film and series suggested, for the roulette. */
        final List<WatchNextItem> pool = new ArrayList<>();
    }

    /** Off the main thread. */
    static Rows load(Context ctx) {
        return arrange(everything(ctx), off(ctx));
    }

    /** Started: only what is part way through. Suggested: one from each app in turn, so none crowds out the others. */
    static Rows arrange(Collection<WatchNextItem> all, Set<String> off) {
        Rows rows = new Rows();
        Set<String> started = new HashSet<>();
        Map<String, List<WatchNextItem>> ideas = new LinkedHashMap<>();
        for (WatchNextItem item : all) {
            if (off.contains(item.packageName)) continue;
            if (item.suggested && !item.clip && !videoSite(item.packageName)) rows.pool.add(item);
            if (item.suggested) ideas.computeIfAbsent(item.packageName, k -> new ArrayList<>()).add(item);
            else if (item.isInProgress() && rows.started.size() < CONTINUE_MAX && started.add(item.packageName + '\n' + item.title)) rows.started.add(item);
        }
        for (int i = 0; i < SUGGESTED_PER_APP; i++) {
            for (List<WatchNextItem> app : ideas.values()) {
                if (i < app.size() && !started.contains(app.get(i).packageName + '\n' + app.get(i).title)) rows.suggested.add(app.get(i));
            }
        }
        return rows;
    }

    /** YouTube and its other players: videos, not films or series. */
    private static boolean videoSite(String pkg) {
        return pkg.contains("youtube") || pkg.contains("smarttube") || pkg.contains("teamsmart") || pkg.contains("liskovsoft");
    }

    private static List<WatchNextItem> suggestions(Context ctx) {
        List<WatchNextItem> found = new ArrayList<>();
        PackageManager pm = ctx.getPackageManager();
        String[] columns = {"_id", "package_name", TvContract.PreviewPrograms.COLUMN_TITLE, TvContract.PreviewPrograms.COLUMN_INTENT_URI,
                TvContract.PreviewPrograms.COLUMN_POSTER_ART_URI, TvContract.PreviewPrograms.COLUMN_WEIGHT,
                TvContract.PreviewPrograms.COLUMN_LAST_PLAYBACK_POSITION_MILLIS, TvContract.PreviewPrograms.COLUMN_DURATION_MILLIS,
                TvContract.PreviewPrograms.COLUMN_TYPE};
        try (Cursor c = ctx.getContentResolver().query(TvContract.PreviewPrograms.CONTENT_URI, columns, null, null, null)) {
            Map<Long, List<WatchNextItem>> byWeight = new TreeMap<>(java.util.Comparator.reverseOrder());
            Set<String> seen = new HashSet<>();
            while (c != null && c.moveToNext()) {
                String pkg = c.getString(1), title = c.getString(2);
                if (pkg == null || title == null || title.trim().isEmpty() || !seen.add(pkg + '\n' + title.trim())) continue;
                String label;
                try {
                    label = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
                } catch (PackageManager.NameNotFoundException e) {
                    continue;   // disabled or gone
                }
                WatchNextItem item = new WatchNextItem(c.getLong(0), title.trim(), null, pkg, label, c.getString(3), c.getString(4), 0, c.getLong(6), c.getLong(7), -1);
                // An app may mark its place here instead: then it is something to continue.
                item.suggested = !item.isInProgress();
                item.clip = !c.isNull(8) && c.getInt(8) >= TvContract.PreviewPrograms.TYPE_CLIP;   // after film, series, season, episode
                byWeight.computeIfAbsent(c.getLong(5), k -> new ArrayList<>()).add(item);
            }
            for (List<WatchNextItem> items : byWeight.values()) found.addAll(items);
        } catch (RuntimeException ignored) {
            // This TV keeps no such list: the half-watched titles stand alone.
        }
        return found;
    }

    /** For the settings list: what each app is sharing right now. */
    static String status(Collection<WatchNextItem> all, String pkg) {
        int half = 0, ideas = 0;
        for (WatchNextItem item : all) {
            if (!item.packageName.equals(pkg)) continue;
            if (item.suggested) ideas++;
            else if (item.isInProgress()) half++;
        }
        return half > 0 ? half + " to continue" : ideas > 0 ? "suggestions only" : "shares nothing yet";
    }

    static List<WatchNextItem> everything(Context ctx) {
        List<WatchNextItem> all = new ArrayList<>(new WatchNextRepository(ctx).query());
        all.addAll(suggestions(ctx));
        return all;
    }
}

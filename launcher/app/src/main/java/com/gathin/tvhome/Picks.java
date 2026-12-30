package com.gathin.tvhome;

import android.content.Context;
import android.content.pm.PackageManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Popular films and series of India's streaming apps (assets/picks.json, from JustWatch), each with a one-word mood. */
final class Picks {
    private Picks() {
    }

    /** One list for each of these apps that is on the TV. */
    static List<List<WatchNextItem>> load(Context context) {
        Map<String, List<WatchNextItem>> apps = new LinkedHashMap<>();
        PackageManager pm = context.getPackageManager();
        try (InputStream in = context.getAssets().open("picks.json")) {
            byte[] bytes = new byte[in.available()];
            int n = 0;
            for (int part; n < bytes.length && (part = in.read(bytes, n, bytes.length - n)) > 0; ) n += part;
            JSONArray all = new JSONArray(new String(bytes, 0, n, StandardCharsets.UTF_8));
            for (int i = 0; i < all.length(); i++) {
                JSONObject one = all.getJSONObject(i);
                String app = one.getString("app"), label;
                try {
                    label = pm.getApplicationLabel(pm.getApplicationInfo(app, 0)).toString();
                } catch (PackageManager.NameNotFoundException e) {
                    continue;
                }
                WatchNextItem item = new WatchNextItem(i, one.getString("title"), null, app, label, one.getString("url"),
                        one.getString("picture"), 0, 0, 0, -1);
                item.mood = one.getString("mood");
                apps.computeIfAbsent(app, k -> new ArrayList<>()).add(item);
            }
        } catch (Exception ignored) {
            // The card says that it found nothing.
        }
        return new ArrayList<>(apps.values());
    }
}

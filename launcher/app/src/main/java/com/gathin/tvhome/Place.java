package com.gathin.tvhome;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/** A city for the weather, looked up by name at Open-Meteo, where the forecast comes from too. */
final class Place {
    final String name, label;
    final double latitude, longitude;

    Place(String name, String region, String country, double latitude, double longitude) {
        this.name = name;
        this.label = name + (region.isEmpty() || region.equals(name) ? "" : ", " + region) + (country.isEmpty() ? "" : ", " + country);
        this.latitude = latitude;
        this.longitude = longitude;
    }

    static String address(String words) {
        try {
            return "https://geocoding-api.open-meteo.com/v1/search?count=6&language=en&format=json&name=" + URLEncoder.encode(words, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Null without an answer, empty when there is no such city. */
    static List<Place> find(String words) {
        String text = WeatherStrip.fetch(address(words));
        if (text.isEmpty()) return null;
        List<Place> found = new ArrayList<>();
        try {
            JSONArray all = new JSONObject(text).optJSONArray("results");
            for (int i = 0; all != null && i < all.length(); i++) {
                JSONObject one = all.getJSONObject(i);
                found.add(new Place(one.getString("name"), one.optString("admin1", ""), one.optString("country", ""),
                        one.getDouble("latitude"), one.getDouble("longitude")));
            }
        } catch (org.json.JSONException e) {
            return null;
        }
        return found;
    }
}

package com.example.mueckenfang;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HighscoreStore {
    private static final String PREFS = "highscores_prefs";
    private static final String KEY = "entries";
    private final SharedPreferences sp;

    public HighscoreStore(Context ctx) {
        sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void addScore(String name, int score) {
        try {
            JSONArray arr = readArray();
            JSONObject obj = new JSONObject();
            obj.put("name", name);
            obj.put("score", score);
            obj.put("ts", System.currentTimeMillis());
            arr.put(obj);

            // sort desc by score, then oldest first
            List<JSONObject> list = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) list.add(arr.getJSONObject(i));
            Collections.sort(list, (a, b) -> {
                int s = Integer.compare(b.optInt("score"), a.optInt("score"));
                if (s != 0) return s;
                return Long.compare(a.optLong("ts"), b.optLong("ts"));
            });

            // keep top 50
            JSONArray out = new JSONArray();
            for (int i = 0; i < Math.min(50, list.size()); i++) out.put(list.get(i));
            sp.edit().putString(KEY, out.toString()).apply();
        } catch (Exception ignored) {}
    }

    public List<ScoreEntry> getTop(int n) {
        List<ScoreEntry> out = new ArrayList<>();
        try {
            JSONArray arr = readArray();
            for (int i = 0; i < arr.length() && i < n; i++) {
                JSONObject o = arr.getJSONObject(i);
                out.add(new ScoreEntry(o.optString("name"), o.optInt("score"), o.optLong("ts")));
            }
        } catch (Exception ignored) {}
        return out;
    }

    public void clear() { sp.edit().remove(KEY).apply(); }

    private JSONArray readArray() {
        String raw = sp.getString(KEY, "[]");
        try { return new JSONArray(raw); } catch (Exception e) { return new JSONArray(); }
    }
}

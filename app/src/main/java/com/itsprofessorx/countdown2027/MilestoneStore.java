package com.itsprofessorx.countdown2027;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Local JSON-backed store for personal custom countdown milestones.
 * Zero database/library dependencies.
 */
public final class MilestoneStore {
    private static final String PREFS = "countdown_2028_amoled";
    private static final String KEY_ITEMS = "custom_milestones";

    public static final class Milestone {
        public final String id;
        public final String title;
        public final LocalDate date;

        public Milestone(String id, String title, LocalDate date) {
            this.id = id;
            this.title = title;
            this.date = date;
        }
    }

    public static List<Milestone> load(Context context) {
        List<Milestone> list = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_ITEMS, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new Milestone(
                        o.getString("id"),
                        o.getString("title"),
                        LocalDate.parse(o.getString("date"))));
            }
        } catch (Exception ignored) {
        }
        list.sort(Comparator.comparing(m -> m.date));
        return list;
    }

    public static void add(Context context, String title, LocalDate date) {
        List<Milestone> list = load(context);
        String id = String.valueOf(System.currentTimeMillis());
        list.add(new Milestone(id, title.trim(), date));
        list.sort(Comparator.comparing(m -> m.date));
        save(context, list);
    }

    public static void remove(Context context, String id) {
        List<Milestone> list = load(context);
        list.removeIf(m -> m.id.equals(id));
        save(context, list);
    }

    private static void save(Context context, List<Milestone> list) {
        JSONArray arr = new JSONArray();
        try {
            for (Milestone m : list) {
                JSONObject o = new JSONObject();
                o.put("id", m.id);
                o.put("title", m.title);
                o.put("date", m.date.toString());
                arr.put(o);
            }
        } catch (Exception ignored) {
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_ITEMS, arr.toString()).apply();
    }

    private MilestoneStore() {
    }
}

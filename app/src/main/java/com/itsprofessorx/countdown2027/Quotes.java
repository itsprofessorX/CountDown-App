package com.itsprofessorx.countdown2027;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.util.Random;

/**
 * Fetches crisp daily/random quotes from free zero-key APIs (zenquotes.io with
 * dummyjson.com fallback), caches them locally, and falls back gracefully offline.
 */
public final class Quotes {
    public interface QuoteCallback {
        void onQuote(String text);
    }

    private static final String PREFS = "countdown_2028_amoled";
    private static final String KEY_QUOTE = "cached_quote_text";
    private static final String KEY_DATE = "cached_quote_date";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Random RNG = new Random();

    private static final String[] OFFLINE = {
            "365 blank pages. Make each one count.",
            "Small daily steps beat giant someday plans.",
            "Time is quiet, but it never stops moving.",
            "Focus on what matters. Ignore the noise.",
            "Yesterday is done. Today is yours.",
            "Consistency builds what motivation starts.",
            "Protect your peace. Guard your hours.",
            "Progress feels slow until you look back.",
            "Do the hard thing first.",
            "One focused hour changes a whole day.",
            "Live less on autopilot, more on purpose.",
            "Keep showing up — the calendar rewards it.",
            "Simplicity is the highest form of focus.",
            "A year is just 52 chances to restart.",
            "Rest when tired. Don't quit when bored.",
            "Make your future self proud tonight.",
            "Less clutter. More momentum.",
            "Every sunrise resets the score.",
            "Trade scrolling for building.",
            "Own this year before it slips away."
    };

    public static String getCachedOrDefault(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String saved = prefs.getString(KEY_QUOTE, null);
        if (saved != null && !saved.trim().isEmpty()) {
            return saved;
        }
        return forDate(LocalDate.now());
    }

    public static void fetchDailyIfNeeded(Context context, QuoteCallback callback) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String today = LocalDate.now().toString();
        if (today.equals(prefs.getString(KEY_DATE, null)) && prefs.contains(KEY_QUOTE)) {
            return;
        }
        fetchLiveQuote(context, false, callback);
    }

    public static void fetchLiveQuote(Context context, boolean forceShuffleFallback, QuoteCallback callback) {
        final String current = getCachedOrDefault(context);
        new Thread(() -> {
            String fetched = tryZenQuotes();
            if (fetched == null) {
                fetched = tryDummyJson();
            }
            if (fetched == null && forceShuffleFallback) {
                fetched = randomDifferent(current);
            }
            if (fetched != null && !fetched.trim().isEmpty()) {
                final String finalQuote = fetched.trim();
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                        .edit()
                        .putString(KEY_QUOTE, finalQuote)
                        .putString(KEY_DATE, LocalDate.now().toString())
                        .apply();
                MAIN.post(() -> {
                    if (callback != null) callback.onQuote(finalQuote);
                });
            }
        }, "QuoteFetcher").start();
    }

    private static String tryZenQuotes() {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL("https://zenquotes.io/api/random").openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            conn.setRequestProperty("User-Agent", "Countdown2028-Android");
            if (conn.getResponseCode() != 200) return null;

            String body = readStream(conn);
            JSONArray arr = new JSONArray(body);
            if (arr.length() == 0) return null;
            JSONObject obj = arr.getJSONObject(0);
            String q = obj.optString("q", "").trim();
            if (q.isEmpty() || q.length() > 140) return null;
            return q;
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String tryDummyJson() {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL("https://dummyjson.com/quotes/random").openConnection();
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            conn.setRequestProperty("User-Agent", "Countdown2028-Android");
            if (conn.getResponseCode() != 200) return null;

            String body = readStream(conn);
            JSONObject obj = new JSONObject(body);
            String q = obj.optString("quote", "").trim();
            if (q.isEmpty() || q.length() > 140) return null;
            return q;
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String readStream(HttpURLConnection conn) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    public static String forDate(LocalDate date) {
        int idx = Math.floorMod(date.getDayOfYear() + date.getYear(), OFFLINE.length);
        return OFFLINE[idx];
    }

    public static String randomDifferent(String current) {
        if (OFFLINE.length <= 1) return OFFLINE[0];
        String next;
        do {
            next = OFFLINE[RNG.nextInt(OFFLINE.length)];
        } while (next.equals(current));
        return next;
    }

    private Quotes() {
    }
}

package com.itsprofessorx.countdown2027;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

/**
 * Minimal accent theme switcher. Background is ALWAYS true #000000 AMOLED.
 */
public final class ThemePalette {
    private static final String PREFS = "countdown_2028_amoled";
    private static final String KEY_ACCENT = "accent_index";

    public static final class Theme {
        public final String name;
        public final int accent;
        public final int accentSoft;
        public final int accentDim;

        Theme(String name, int accent, int accentSoft, int accentDim) {
            this.name = name;
            this.accent = accent;
            this.accentSoft = accentSoft;
            this.accentDim = accentDim;
        }
    }

    public static final Theme[] THEMES = {
            new Theme("Cyan", Color.parseColor("#38BDF8"), Color.parseColor("#7DD3FC"), Color.argb(38, 56, 189, 248)),
            new Theme("Mono", Color.parseColor("#F4F4F5"), Color.parseColor("#D4D4D8"), Color.argb(34, 244, 244, 245)),
            new Theme("Gold", Color.parseColor("#FBBF24"), Color.parseColor("#FDE68A"), Color.argb(38, 251, 191, 36)),
            new Theme("Emerald", Color.parseColor("#34D399"), Color.parseColor("#6EE7B7"), Color.argb(38, 52, 211, 153)),
            new Theme("Crimson", Color.parseColor("#FB7185"), Color.parseColor("#FDA4AF"), Color.argb(38, 251, 113, 133))
    };

    public static int getIndex(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int idx = prefs.getInt(KEY_ACCENT, 0);
        return (idx >= 0 && idx < THEMES.length) ? idx : 0;
    }

    public static void setIndex(Context context, int index) {
        int safe = (index >= 0 && index < THEMES.length) ? index : 0;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putInt(KEY_ACCENT, safe).apply();
    }

    public static Theme current(Context context) {
        return THEMES[getIndex(context)];
    }

    private ThemePalette() {
    }
}

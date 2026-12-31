package com.itsprofessorx.countdown2027;

import java.time.LocalDate;
import java.util.Random;

/**
 * Curated 1-line minimalist daily reflections.
 */
public final class Quotes {
    private static final String[] LIST = {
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

    private static final Random RNG = new Random();

    public static String forDate(LocalDate date) {
        int idx = Math.floorMod(date.getDayOfYear() + date.getYear(), LIST.length);
        return LIST[idx];
    }

    public static String randomDifferent(String current) {
        if (LIST.length <= 1) return LIST[0];
        String next;
        do {
            next = LIST[RNG.nextInt(LIST.length)];
        } while (next.equals(current));
        return next;
    }

    private Quotes() {
    }
}

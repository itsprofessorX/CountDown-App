package com.itsprofessorx.countdown2027;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.view.HapticFeedbackConstants;
import android.view.View;

/**
 * Zero-asset subtle haptic + system click sound feedback toggle.
 */
public final class TickFeedback {
    private static final String PREFS = "countdown_2028_amoled";
    private static final String KEY_SOUND = "tick_sound_enabled";

    public static boolean isSoundEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_SOUND, false);
    }

    public static void setSoundEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_SOUND, enabled).apply();
    }

    public static void tap(View view) {
        if (view == null) return;
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        if (isSoundEnabled(view.getContext())) {
            AudioManager am = (AudioManager) view.getContext().getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.45f);
            }
        }
    }

    public static void subtleTick(Context context) {
        if (!isSoundEnabled(context)) return;
        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (am != null) {
            am.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.25f);
        }
    }

    private TickFeedback() {
    }
}

package com.itsprofessorx.countdown2027;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Fires daily festival reminder checks and restores alarms after device reboot or app update.
 */
public final class FestivalAlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String action = intent.getAction();
        if (action == null) return;

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            if (FestivalNotifier.isEnabled(context)) {
                FestivalNotifier.scheduleNextDailyCheck(context);
            }
            return;
        }

        if (FestivalNotifier.ACTION_ALERT.equals(action)) {
            if (FestivalNotifier.isEnabled(context)) {
                FestivalNotifier.checkAndNotify(context);
                FestivalNotifier.scheduleNextDailyCheck(context);
            }
        }
    }
}

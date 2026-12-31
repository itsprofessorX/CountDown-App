package com.itsprofessorx.countdown2027;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.TextUtils;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight native festival notification scheduler.
 * Checks upcoming festivals daily at 08:00 AM IST using AlarmManager.setAndAllowWhileIdle
 * (zero external libraries, no exact-alarm permission required, survives reboots).
 */
public final class FestivalNotifier {
    public static final String PREFS = "countdown_2028_amoled";
    public static final String KEY_ENABLED = "festival_notifications_enabled";
    public static final String CHANNEL_ID = "festival_alerts";
    public static final String ACTION_ALERT = "com.itsprofessorx.countdown2027.ACTION_FESTIVAL_ALERT";

    private static final int ALARM_REQUEST_CODE = 2028;
    private static final int NOTIF_TODAY_ID = 2801;
    private static final int NOTIF_TOMORROW_ID = 2802;
    private static final int NOTIF_TEST_ID = 2899;

    public static boolean isEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ENABLED, enabled)
                .apply();
        ensureChannel(context);
        if (enabled) {
            scheduleNextDailyCheck(context);
        } else {
            cancelScheduledCheck(context);
        }
    }

    public static boolean hasPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    public static void ensureChannel(Context context) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(context.getString(R.string.notif_channel_desc));
        channel.enableLights(true);
        channel.enableVibration(true);
        nm.createNotificationChannel(channel);
    }

    public static void scheduleNextDailyCheck(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        ZonedDateTime nowIST = ZonedDateTime.now(FestivalData.IST);
        ZonedDateTime nextRun = nowIST.withHour(8).withMinute(0).withSecond(0).withNano(0);
        if (!nextRun.isAfter(nowIST.plusSeconds(30))) {
            nextRun = nextRun.plusDays(1);
        }

        long triggerAtMs = nextRun.toInstant().toEpochMilli();
        PendingIntent pi = alarmPendingIntent(context);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
    }

    public static void cancelScheduledCheck(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            am.cancel(alarmPendingIntent(context));
        }
    }

    public static void checkAndNotify(Context context) {
        if (!isEnabled(context) || !hasPermission(context)) return;
        ensureChannel(context);

        LocalDate today = FestivalData.todayIST();
        List<FestivalData.UpcomingFestival> upcoming = FestivalData.getUpcoming(today);

        List<String> todayNames = new ArrayList<>();
        List<String> tomorrowNames = new ArrayList<>();
        boolean todayTentative = false;
        boolean tomorrowTentative = false;

        for (FestivalData.UpcomingFestival uf : upcoming) {
            if (uf.diffDays == 0) {
                todayNames.add(uf.festival.name);
                if (uf.festival.tentative) todayTentative = true;
            } else if (uf.diffDays == 1) {
                tomorrowNames.add(uf.festival.name);
                if (uf.festival.tentative) tomorrowTentative = true;
            } else {
                break;
            }
        }

        if (!todayNames.isEmpty()) {
            String title = "Today: " + TextUtils.join(", ", todayNames);
            String body = todayTentative
                    ? "Celebrating today · some dates depend on moon sighting"
                    : "Wishing you a joyful celebration today!";
            postNotification(context, NOTIF_TODAY_ID, title, body);
        }

        if (!tomorrowNames.isEmpty()) {
            String title = "Tomorrow: " + TextUtils.join(", ", tomorrowNames);
            String body = tomorrowTentative
                    ? "Coming up tomorrow · subject to moon sighting"
                    : "Reminder from Countdown 2028";
            postNotification(context, NOTIF_TOMORROW_ID, title, body);
        }
    }

    public static void sendTestNotification(Context context) {
        if (!hasPermission(context)) return;
        ensureChannel(context);

        List<FestivalData.UpcomingFestival> upcoming = FestivalData.getUpcoming(FestivalData.todayIST());
        String title = "Festival alerts are active";
        String body;
        if (!upcoming.isEmpty()) {
            FestivalData.UpcomingFestival next = upcoming.get(0);
            String when = next.diffDays == 0 ? "today"
                    : (next.diffDays == 1 ? "tomorrow" : "in " + next.diffDays + " days");
            body = "Next: " + next.festival.name + " (" + when + ")";
        } else {
            body = "You'll be notified at 8:00 AM IST before upcoming festivals.";
        }
        postNotification(context, NOTIF_TEST_ID, title, body);
    }

    private static void postNotification(Context context, int id, String title, String body) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        Intent openApp = new Intent(context, MainActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                id,
                openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notif = new Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_sparkles)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setContentIntent(contentIntent)
                .setColor(0xFF38BDF8)
                .build();

        nm.notify(id, notif);
    }

    private static PendingIntent alarmPendingIntent(Context context) {
        Intent intent = new Intent(context, FestivalAlarmReceiver.class);
        intent.setAction(ACTION_ALERT);
        return PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private FestivalNotifier() {
    }
}

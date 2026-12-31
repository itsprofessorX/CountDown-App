package com.itsprofessorx.countdown2027;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Build;
import android.widget.RemoteViews;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Premium box-to-box AMOLED home screen widget for Countdown 2028.
 * One-tap opens the app cleanly.
 */
public final class CountdownWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, manager, id);
        }
    }

    public static void refreshAll(Context context) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(context, CountdownWidgetProvider.class));
        for (int id : ids) {
            updateWidget(context, mgr, id);
        }
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        ThemePalette.Theme theme = ThemePalette.current(context);
        ZoneId zone = ZoneId.systemDefault();
        ZonedDateTime now = ZonedDateTime.now(zone);
        ZonedDateTime start = LocalDateTime.of(2027, 1, 1, 0, 0, 0).atZone(zone);
        ZonedDateTime target = LocalDateTime.of(2028, 1, 1, 0, 0, 0).atZone(zone);

        long totalMs = Math.max(1L, target.toInstant().toEpochMilli() - start.toInstant().toEpochMilli());
        long diffMs = Math.max(0L, target.toInstant().toEpochMilli() - now.toInstant().toEpochMilli());
        long elapsedMs = Math.max(0L, Math.min(totalMs, now.toInstant().toEpochMilli() - start.toInstant().toEpochMilli()));

        long days = diffMs / 86_400_000L;
        long hours = (diffMs / 3_600_000L) % 24L;
        long minutes = (diffMs / 60_000L) % 60L;
        double pctDone = (elapsedMs * 100.0) / totalMs;

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_countdown);
        if (diffMs <= 0L) {
            views.setTextViewText(R.id.widget_days, "2028");
            views.setTextViewText(R.id.widget_time, "NEW YEAR");
            views.setTextViewText(R.id.widget_pct, "100%");
        } else {
            views.setTextViewText(R.id.widget_days, String.format(Locale.US, "%02d", days));
            views.setTextViewText(R.id.widget_time, String.format(Locale.US, "%02dh %02dm", hours, minutes));
            views.setTextViewText(R.id.widget_pct, String.format(Locale.US, "%.1f%%", pctDone));
        }

        views.setTextColor(R.id.widget_pct, theme.accent);
        views.setTextColor(R.id.widget_time, theme.accentSoft);
        views.setProgressBar(R.id.widget_progress, 1000, (int) Math.round(pctDone * 10.0), false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            views.setColorStateList(R.id.widget_progress, "setProgressTintList", ColorStateList.valueOf(theme.accent));
        }

        List<FestivalData.UpcomingFestival> upcoming = FestivalData.getUpcoming(FestivalData.todayIST());
        if (!upcoming.isEmpty()) {
            FestivalData.UpcomingFestival f = upcoming.get(0);
            views.setTextViewText(R.id.widget_festival, f.festival.name);
            views.setTextViewText(R.id.widget_fest_days, f.diffDays == 0 ? "TODAY" : f.diffDays + "d");
        } else {
            views.setTextViewText(R.id.widget_festival, "Countdown 2028");
            views.setTextViewText(R.id.widget_fest_days, "LIVE");
        }

        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(
                context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.widget_root, pi);

        manager.updateAppWidget(widgetId, views);
    }
}

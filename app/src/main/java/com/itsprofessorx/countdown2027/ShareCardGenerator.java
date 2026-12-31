package com.itsprofessorx.countdown2027;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.net.Uri;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Generates a crisp 1080x1920 AMOLED 9:16 story/status share card using native Canvas.
 * Zero external image libraries — shared cleanly via ApkProvider.
 */
public final class ShareCardGenerator {
    public static void shareStoryCard(Activity activity) {
        try {
            ThemePalette.Theme theme = ThemePalette.current(activity);
            int w = 1080;
            int h = 1920;
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);

            // Pure AMOLED black background
            canvas.drawColor(Color.BLACK);

            ZoneId zone = ZoneId.systemDefault();
            ZonedDateTime now = ZonedDateTime.now(zone);
            ZonedDateTime start = LocalDateTime.of(2027, 1, 1, 0, 0, 0).atZone(zone);
            ZonedDateTime target = LocalDateTime.of(2028, 1, 1, 0, 0, 0).atZone(zone);
            long totalMs = Math.max(1L, target.toInstant().toEpochMilli() - start.toInstant().toEpochMilli());
            long diffMs = Math.max(0L, target.toInstant().toEpochMilli() - now.toInstant().toEpochMilli());
            long elapsedMs = Math.max(0L, Math.min(totalMs, now.toInstant().toEpochMilli() - start.toInstant().toEpochMilli()));

            double pctDone = (elapsedMs * 100.0) / totalMs;
            double pctLeft = 100.0 - pctDone;
            long days = diffMs / 86_400_000L;
            long hours = (diffMs / 3_600_000L) % 24L;
            long minutes = (diffMs / 60_000L) % 60L;

            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setTextAlign(Paint.Align.CENTER);

            // Top brand
            p.setColor(Color.parseColor("#71717A"));
            p.setTextSize(32f);
            p.setLetterSpacing(0.24f);
            p.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            canvas.drawText("COUNTDOWN 2028", w * 0.5f, 260f, p);

            // Dial
            float cx = w * 0.5f;
            float cy = 790f;
            float r = 340f;
            RectF oval = new RectF(cx - r, cy - r, cx + r, cy + r);

            // Radial ticks
            Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);
            tick.setStrokeCap(Paint.Cap.ROUND);
            for (int i = 0; i < 60; i++) {
                boolean major = (i % 5 == 0);
                tick.setColor(major ? Color.parseColor("#52525B") : Color.parseColor("#22222A"));
                tick.setStrokeWidth(major ? 5f : 2.5f);
                double a = Math.toRadians(i * 6.0 - 90.0);
                float outR = r + 42f;
                float inR = outR - (major ? 20f : 10f);
                canvas.drawLine(
                        cx + inR * (float) Math.cos(a), cy + inR * (float) Math.sin(a),
                        cx + outR * (float) Math.cos(a), cy + outR * (float) Math.sin(a),
                        tick);
            }

            // Track ring
            Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(18f);
            ring.setStrokeCap(Paint.Cap.ROUND);
            ring.setColor(Color.parseColor("#18181F"));
            canvas.drawOval(oval, ring);

            // Progress arc
            ring.setShader(new SweepGradient(cx, cy,
                    new int[]{theme.accent, theme.accentSoft, Color.WHITE, theme.accent}, null));
            canvas.save();
            canvas.rotate(-90f, cx, cy);
            canvas.drawArc(oval, 0f, (float) (pctDone * 3.6), false, ring);
            canvas.restore();

            // Center numbers
            p.setLetterSpacing(0.18f);
            p.setColor(Color.parseColor("#71717A"));
            p.setTextSize(30f);
            canvas.drawText(diffMs <= 0L ? "HAPPY NEW YEAR" : "DAYS LEFT", cx, cy - 115f, p);

            p.setLetterSpacing(-0.03f);
            p.setColor(Color.WHITE);
            p.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            p.setTextSize(190f);
            canvas.drawText(diffMs <= 0L ? "2028" : String.format(Locale.US, "%02d", days), cx, cy + 55f, p);

            p.setColor(theme.accentSoft);
            p.setTextSize(46f);
            p.setLetterSpacing(0.08f);
            canvas.drawText(String.format(Locale.US, "%02dh %02dm left", hours, minutes), cx, cy + 135f, p);

            p.setColor(Color.parseColor("#A1A1AA"));
            p.setTextSize(32f);
            p.setLetterSpacing(0.1f);
            canvas.drawText(String.format(Locale.US, "%.2f%% LEFT · %.2f%% DONE", pctLeft, pctDone), cx, cy + 205f, p);

            // Quote
            p.setLetterSpacing(0f);
            p.setTypeface(Typeface.create("sans-serif", Typeface.ITALIC));
            p.setColor(Color.parseColor("#D4D4D8"));
            p.setTextSize(36f);
            canvas.drawText("\"" + Quotes.getCachedOrDefault(activity) + "\"", cx, 1340f, p);

            // Next festival pill
            List<FestivalData.UpcomingFestival> upcoming = FestivalData.getUpcoming(FestivalData.todayIST());
            if (!upcoming.isEmpty()) {
                FestivalData.UpcomingFestival next = upcoming.get(0);
                p.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                p.setColor(Color.parseColor("#FBBF24"));
                p.setTextSize(32f);
                String when = next.diffDays == 0 ? "Today!" : "in " + next.diffDays + "d";
                canvas.drawText("Next: " + next.festival.name + " · " + when, cx, 1465f, p);
            }

            // Footer
            p.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            p.setColor(Color.parseColor("#52525B"));
            p.setTextSize(28f);
            canvas.drawText("Built by ProFessor · Countdown 2028", cx, 1780f, p);

            File dir = new File(activity.getCacheDir(), "updates");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, "countdown2028_story.png");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 95, fos);
            }
            bmp.recycle();

            Uri uri = Uri.parse("content://" + activity.getPackageName() + ".apkprovider/" + out.getName());
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("image/png");
            share.putExtra(Intent.EXTRA_STREAM, uri);
            share.putExtra(Intent.EXTRA_TEXT, "Countdown 2028 — " + days + " days left!");
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(Intent.createChooser(share, "Share 2028 Story Card"));
        } catch (Exception e) {
            Toast.makeText(activity, "Unable to generate card", Toast.LENGTH_SHORT).show();
        }
    }

    private ShareCardGenerator() {
    }
}

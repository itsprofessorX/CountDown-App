package com.itsprofessorx.countdown2027;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

/**
 * Fullscreen AMOLED Zen / Desk Clock mode with gentle pixel-shifting
 * every 45 seconds to prevent AMOLED burn-in.
 */
public final class ZenClockActivity extends Activity {
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("EEEE · d MMM yyyy", Locale.US);

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random rng = new Random();
    private LinearLayout container;
    private YearRingView ringView;
    private TextView clockView;
    private TextView daysView;
    private TextView dateView;
    private TextView hintView;
    private int shiftTick = 0;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateClock();
            shiftTick++;
            if (shiftTick >= 45) {
                shiftTick = 0;
                applyBurnInShift();
            }
            handler.postDelayed(this, 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        w.setStatusBarColor(Color.BLACK);
        w.setNavigationBarColor(Color.BLACK);
        hideSystemBars();

        ThemePalette.Theme theme = ThemePalette.current(this);
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int minSide = Math.min(dm.widthPixels, dm.heightPixels);
        int dialSize = Math.min(Math.round(minSide * 0.72f), dp(340));

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);

        FrameLayout dialBox = new FrameLayout(this);
        ringView = new YearRingView(this);
        ringView.setAccentColors(theme.accent, theme.accentSoft);
        dialBox.addView(ringView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);

        clockView = new TextView(this);
        clockView.setTextColor(Color.WHITE);
        clockView.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(26f, dialSize / dm.density * 0.145f));
        clockView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        clockView.setFontFeatureSettings("tnum");
        center.addView(clockView);

        daysView = new TextView(this);
        daysView.setTextColor(theme.accentSoft);
        daysView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        daysView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        daysView.setLetterSpacing(0.14f);
        daysView.setPadding(0, dp(8), 0, 0);
        center.addView(daysView);

        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.gravity = Gravity.CENTER;
        dialBox.addView(center, cLp);

        container.addView(dialBox, new LinearLayout.LayoutParams(dialSize, dialSize));

        dateView = new TextView(this);
        dateView.setTextColor(Color.parseColor("#71717A"));
        dateView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        dateView.setLetterSpacing(0.1f);
        dateView.setPadding(0, dp(22), 0, 0);
        container.addView(dateView);

        hintView = new TextView(this);
        hintView.setText("Tap screen to exit Zen mode");
        hintView.setTextColor(Color.parseColor("#3F3F46"));
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        hintView.setPadding(0, dp(10), 0, 0);
        container.addView(hintView);

        FrameLayout.LayoutParams wrapLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wrapLp.gravity = Gravity.CENTER;
        root.addView(container, wrapLp);

        root.setOnClickListener(v -> finish());
        setContentView(root);
        updateClock();

        // Fade hint softly after 3s for true distraction-free OLED nightstand look
        handler.postDelayed(() -> hintView.animate().alpha(0.18f).setDuration(900L).start(), 3000L);
    }

    private void hideSystemBars() {
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
    }

    private void applyBurnInShift() {
        float sx = (rng.nextInt(15) - 7) * getResources().getDisplayMetrics().density;
        float sy = (rng.nextInt(15) - 7) * getResources().getDisplayMetrics().density;
        container.animate().translationX(sx).translationY(sy).setDuration(1200L).start();
    }

    private void updateClock() {
        ZoneId zone = ZoneId.systemDefault();
        ZonedDateTime now = ZonedDateTime.now(zone);
        ZonedDateTime start = LocalDateTime.of(2027, 1, 1, 0, 0, 0).atZone(zone);
        ZonedDateTime target = LocalDateTime.of(2028, 1, 1, 0, 0, 0).atZone(zone);
        long totalMs = Math.max(1L, target.toInstant().toEpochMilli() - start.toInstant().toEpochMilli());
        long diffMs = Math.max(0L, target.toInstant().toEpochMilli() - now.toInstant().toEpochMilli());
        long elapsedMs = Math.max(0L, Math.min(totalMs, now.toInstant().toEpochMilli() - start.toInstant().toEpochMilli()));

        long days = diffMs / 86_400_000L;
        clockView.setText(now.format(CLOCK_FMT));
        daysView.setText(diffMs <= 0L ? "HAPPY 2028" : days + " DAYS TO 2028");
        dateView.setText(now.format(DATE_FMT).toUpperCase(Locale.US));
        ringView.setProgress((float) elapsedMs / totalMs, diffMs <= 0L);
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemBars();
        ringView.resume();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
        ringView.pause();
    }
}

package com.itsprofessorx.countdown2027;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

/**
 * Minimalist AMOLED circular chronometer dial.
 * Renders 60 precision radial ticks, a thin track ring, a smoothly animated
 * progress arc, and a pulsing live endpoint dot on pure #000000 black.
 */
public final class YearRingView extends View {
    private float targetProgress = 0f;
    private float displayProgress = 0f;
    private float pulsePhase = 0f;
    private boolean celebrateMode = false;
    private boolean darkMode = true;
    private int accentColor = Color.parseColor("#38BDF8");
    private int accentSoftColor = Color.parseColor("#7DD3FC");

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickMinorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickMajorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcRect = new RectF();

    private ValueAnimator sweepAnimator;
    private ValueAnimator pulseAnimator;
    private float dp;

    public YearRingView(Context context) {
        super(context);
        dp = context.getResources().getDisplayMetrics().density;

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(4.5f * dp);
        trackPaint.setColor(Color.parseColor("#18181F"));
        trackPaint.setStrokeCap(Paint.Cap.ROUND);

        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(4.5f * dp);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);

        tickMinorPaint.setStyle(Paint.Style.STROKE);
        tickMinorPaint.setStrokeWidth(1.0f * dp);
        tickMinorPaint.setColor(Color.parseColor("#24242C"));
        tickMinorPaint.setStrokeCap(Paint.Cap.ROUND);

        tickMajorPaint.setStyle(Paint.Style.STROKE);
        tickMajorPaint.setStrokeWidth(1.6f * dp);
        tickMajorPaint.setColor(Color.parseColor("#52525B"));
        tickMajorPaint.setStrokeCap(Paint.Cap.ROUND);

        dotGlowPaint.setStyle(Paint.Style.FILL);
        dotCorePaint.setStyle(Paint.Style.FILL);
        dotCorePaint.setColor(Color.WHITE);

        pulseAnimator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
        pulseAnimator.setDuration(2200L);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setInterpolator(new LinearInterpolator());
        pulseAnimator.addUpdateListener(a -> {
            pulsePhase = (float) a.getAnimatedValue();
            invalidate();
        });
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        trackPaint.setColor(darkMode ? Color.parseColor("#18181F") : Color.parseColor("#E2E8F0"));
        tickMinorPaint.setColor(darkMode ? Color.parseColor("#24242C") : Color.parseColor("#CBD5E1"));
        tickMajorPaint.setColor(darkMode ? Color.parseColor("#52525B") : Color.parseColor("#64748B"));
        dotCorePaint.setColor(darkMode ? Color.WHITE : Color.parseColor("#0F172A"));
        rebuildShader();
        invalidate();
    }

    public void setAccentColors(int accent, int accentSoft) {
        this.accentColor = accent;
        this.accentSoftColor = accentSoft;
        rebuildShader();
        invalidate();
    }

    public void setProgress(float fraction, boolean celebrate) {
        float clamped = Math.max(0f, Math.min(1f, fraction));
        boolean modeChanged = this.celebrateMode != celebrate;
        this.celebrateMode = celebrate;
        if (modeChanged) {
            rebuildShader();
        }
        if (Math.abs(clamped - targetProgress) < 0.0005f && !modeChanged) {
            return;
        }
        targetProgress = clamped;
        animateTo(displayProgress, targetProgress, 720L);
    }

    public void replaySweep() {
        animateTo(0f, targetProgress, 880L);
    }

    private void animateTo(float from, float to, long durationMs) {
        if (sweepAnimator != null) sweepAnimator.cancel();
        sweepAnimator = ValueAnimator.ofFloat(from, to);
        sweepAnimator.setDuration(durationMs);
        sweepAnimator.setInterpolator(new DecelerateInterpolator(2.6f));
        sweepAnimator.addUpdateListener(a -> {
            displayProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        sweepAnimator.start();
    }

    public void resume() {
        if (pulseAnimator != null) {
            if (pulseAnimator.isPaused()) {
                pulseAnimator.resume();
            } else if (!pulseAnimator.isRunning()) {
                pulseAnimator.start();
            }
        }
    }

    public void pause() {
        if (pulseAnimator != null && pulseAnimator.isRunning()) {
            pulseAnimator.pause();
        }
    }

    private void rebuildShader() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        int[] colors = celebrateMode
                ? new int[]{Color.parseColor("#FDE68A"), Color.parseColor("#FBBF24"), Color.parseColor("#34D399"), Color.parseColor("#FDE68A")}
                : new int[]{accentColor, accentSoftColor, darkMode ? Color.WHITE : accentColor, accentColor};
        arcPaint.setShader(new SweepGradient(cx, cy, colors, null));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float size = Math.min(w, h);
        float pad = 18f * dp;
        float left = (w - size) * 0.5f + pad;
        float top = (h - size) * 0.5f + pad;
        arcRect.set(left, top, left + size - pad * 2f, top + size - pad * 2f);
        rebuildShader();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float ringRadius = arcRect.width() * 0.5f;
        float tickOuter = ringRadius + 13f * dp;

        // 60 minimalist radial dial ticks
        for (int i = 0; i < 60; i++) {
            double angle = Math.toRadians(i * 6.0 - 90.0);
            boolean major = (i % 5 == 0);
            float inner = tickOuter - (major ? 6.5f : 3.5f) * dp;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            canvas.drawLine(
                    cx + inner * cos, cy + inner * sin,
                    cx + tickOuter * cos, cy + tickOuter * sin,
                    major ? tickMajorPaint : tickMinorPaint);
        }

        // Base track ring
        canvas.drawOval(arcRect, trackPaint);

        // Progress arc rotated so 0% starts at 12 o'clock
        float sweep = Math.max(0f, displayProgress * 360f);
        if (sweep > 0.2f) {
            canvas.save();
            canvas.rotate(-90f, cx, cy);
            canvas.drawArc(arcRect, 0f, sweep, false, arcPaint);
            canvas.restore();
        }

        // Pulsing endpoint dot at arc head
        double tipAngle = Math.toRadians(sweep - 90.0);
        float tipX = cx + ringRadius * (float) Math.cos(tipAngle);
        float tipY = cy + ringRadius * (float) Math.sin(tipAngle);
        float pulse = 0.5f + 0.5f * (float) Math.sin(pulsePhase);

        int accent = celebrateMode ? Color.rgb(251, 191, 36) : accentColor;
        dotGlowPaint.setColor(Color.argb((int) (45 + pulse * 65), Color.red(accent), Color.green(accent), Color.blue(accent)));
        canvas.drawCircle(tipX, tipY, (7f + pulse * 4f) * dp, dotGlowPaint);
        canvas.drawCircle(tipX, tipY, 3.2f * dp, dotCorePaint);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (sweepAnimator != null) sweepAnimator.cancel();
        if (pulseAnimator != null) pulseAnimator.cancel();
    }
}

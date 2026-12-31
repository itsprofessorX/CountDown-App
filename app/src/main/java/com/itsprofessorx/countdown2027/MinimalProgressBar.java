package com.itsprofessorx.countdown2027;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * Ultra-minimal AMOLED hairline progress bar with smooth animated sweep.
 */
public final class MinimalProgressBar extends View {
    private float target = 0f;
    private float display = 0f;
    private int startColor;
    private int endColor;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint headPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final RectF fillRect = new RectF();
    private ValueAnimator animator;

    public MinimalProgressBar(Context context, int startColor, int endColor) {
        super(context);
        this.startColor = startColor;
        this.endColor = endColor;
        trackPaint.setColor(Color.parseColor("#18181F"));
        headPaint.setColor(Color.WHITE);
    }

    public void setDarkMode(boolean darkMode) {
        trackPaint.setColor(darkMode ? Color.parseColor("#18181F") : Color.parseColor("#E2E8F0"));
        headPaint.setColor(darkMode ? Color.WHITE : Color.parseColor("#0F172A"));
        invalidate();
    }

    public void setColors(int startColor, int endColor) {
        this.startColor = startColor;
        this.endColor = endColor;
        if (getWidth() > 0) {
            fillPaint.setShader(new LinearGradient(0, 0, getWidth(), 0, startColor, endColor, Shader.TileMode.CLAMP));
        }
        invalidate();
    }

    public void setProgress(float fraction) {
        float clamped = Math.max(0f, Math.min(1f, fraction));
        if (Math.abs(clamped - target) < 0.0005f) return;
        target = clamped;
        animateTo(display, target, 650L);
    }

    public void replay() {
        animateTo(0f, target, 760L);
    }

    private void animateTo(float from, float to, long durationMs) {
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(from, to);
        animator.setDuration(durationMs);
        animator.setInterpolator(new DecelerateInterpolator(2.4f));
        animator.addUpdateListener(a -> {
            display = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        trackRect.set(0, 0, w, h);
        fillPaint.setShader(new LinearGradient(0, 0, w, 0, startColor, endColor, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float r = h * 0.5f;

        canvas.drawRoundRect(trackRect, r, r, trackPaint);

        float fw = Math.max(display > 0f ? h : 0f, w * display);
        if (fw <= 0f) return;

        fillRect.set(0, 0, fw, h);
        canvas.drawRoundRect(fillRect, r, r, fillPaint);

        // Minimal bright tip cap
        canvas.drawCircle(Math.max(r, fw - r), r, r * 0.72f, headPaint);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) animator.cancel();
    }
}

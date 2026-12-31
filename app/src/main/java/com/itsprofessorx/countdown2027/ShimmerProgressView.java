package com.itsprofessorx.countdown2027;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

/**
 * Precision glass capsule progress bar with dual-tone gradient fill
 * and an animated shimmering highlight sweep.
 */
public final class ShimmerProgressView extends View {
    private float targetProgress = 0f;
    private float displayProgress = 0f;
    private float shimmerPhase = 0f;
    private int startColor;
    private int endColor;
    private int trackColor;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shimmerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF trackRect = new RectF();
    private final RectF fillRect = new RectF();
    private final Path clipPath = new Path();

    private ValueAnimator progressAnimator;
    private ValueAnimator shimmerAnimator;

    public ShimmerProgressView(Context context, int startColor, int endColor, int trackColor) {
        super(context);
        this.startColor = startColor;
        this.endColor = endColor;
        this.trackColor = trackColor;
        trackPaint.setColor(trackColor);
        initShimmer();
    }

    private void initShimmer() {
        shimmerAnimator = ValueAnimator.ofFloat(-0.3f, 1.3f);
        shimmerAnimator.setDuration(2400L);
        shimmerAnimator.setRepeatCount(ValueAnimator.INFINITE);
        shimmerAnimator.setInterpolator(new LinearInterpolator());
        shimmerAnimator.addUpdateListener(a -> {
            shimmerPhase = (float) a.getAnimatedValue();
            if (displayProgress > 0.01f) {
                invalidate();
            }
        });
    }

    public void setColors(int startColor, int endColor, int trackColor) {
        this.startColor = startColor;
        this.endColor = endColor;
        this.trackColor = trackColor;
        trackPaint.setColor(trackColor);
        rebuildFillShader();
        invalidate();
    }

    public void setProgress(float fraction) {
        float clamped = Math.max(0f, Math.min(1f, fraction));
        if (Math.abs(clamped - targetProgress) < 0.0005f) return;
        targetProgress = clamped;

        if (progressAnimator != null) progressAnimator.cancel();
        progressAnimator = ValueAnimator.ofFloat(displayProgress, targetProgress);
        progressAnimator.setDuration(750L);
        progressAnimator.setInterpolator(new DecelerateInterpolator(2.2f));
        progressAnimator.addUpdateListener(a -> {
            displayProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        progressAnimator.start();
    }

    public void startShimmer() {
        if (shimmerAnimator != null && !shimmerAnimator.isRunning()) {
            shimmerAnimator.start();
        }
    }

    public void pauseShimmer() {
        if (shimmerAnimator != null && shimmerAnimator.isRunning()) {
            shimmerAnimator.pause();
        }
    }

    public void resumeShimmer() {
        if (shimmerAnimator != null) {
            if (shimmerAnimator.isPaused()) {
                shimmerAnimator.resume();
            } else if (!shimmerAnimator.isRunning()) {
                shimmerAnimator.start();
            }
        }
    }

    private void rebuildFillShader() {
        int w = getWidth();
        if (w <= 0) return;
        fillPaint.setShader(new LinearGradient(
                0, 0, w, 0, startColor, endColor, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        trackRect.set(0, 0, w, h);
        rebuildFillShader();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float radius = h * 0.5f;

        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        float fillW = Math.max(displayProgress > 0f ? h : 0f, w * displayProgress);
        if (fillW <= 0f) return;

        fillRect.set(0, 0, fillW, h);
        canvas.drawRoundRect(fillRect, radius, radius, fillPaint);

        // Clip and draw glowing shimmer sweep
        clipPath.reset();
        clipPath.addRoundRect(fillRect, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);

        float sweepW = Math.max(h * 8f, fillW * 0.35f);
        float sweepX = shimmerPhase * fillW;
        shimmerPaint.setShader(new LinearGradient(
                sweepX - sweepW, 0, sweepX + sweepW, 0,
                new int[]{Color.TRANSPARENT, Color.argb(115, 255, 255, 255), Color.TRANSPARENT},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(sweepX - sweepW, 0, sweepX + sweepW, h, shimmerPaint);
        canvas.restore();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (progressAnimator != null) progressAnimator.cancel();
        if (shimmerAnimator != null) shimmerAnimator.cancel();
    }
}

package com.itsprofessorx.countdown2027;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * True AMOLED black (#000000) background with gently drifting translucent
 * glass-refraction orbs and a subtle hairline perspective grid.
 */
public final class AmbientBackgroundView extends View {
    private boolean darkMode = true;
    private float phase = 0f;
    private ValueAnimator animator;

    private final Paint orbPaint1 = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint orbPaint2 = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint orbPaint3 = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int cachedW = 0;
    private int cachedH = 0;
    private float r1 = 1f, r2 = 1f, r3 = 1f;

    public AmbientBackgroundView(Context context) {
        super(context);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(Math.max(1f, context.getResources().getDisplayMetrics().density * 0.6f));
        initAnimator();
    }

    private void initAnimator() {
        animator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
        animator.setDuration(20000L);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            phase = (float) a.getAnimatedValue();
            invalidate();
        });
    }

    public void setDarkMode(boolean darkMode) {
        if (this.darkMode == darkMode) return;
        this.darkMode = darkMode;
        rebuildShaders(getWidth(), getHeight());
        invalidate();
    }

    public void start() {
        if (animator != null && !animator.isRunning()) {
            animator.start();
        }
    }

    public void pause() {
        if (animator != null && animator.isRunning()) {
            animator.pause();
        }
    }

    public void resume() {
        if (animator != null) {
            if (animator.isPaused()) {
                animator.resume();
            } else if (!animator.isRunning()) {
                animator.start();
            }
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        rebuildShaders(w, h);
    }

    private void rebuildShaders(int w, int h) {
        if (w <= 0 || h <= 0) return;
        cachedW = w;
        cachedH = h;
        float minDim = Math.min(w, h);
        r1 = minDim * 0.85f;
        r2 = minDim * 0.78f;
        r3 = minDim * 0.62f;

        if (darkMode) {
            orbPaint1.setShader(new RadialGradient(0, 0, r1,
                    Color.argb(46, 56, 189, 248), Color.TRANSPARENT, Shader.TileMode.CLAMP));
            orbPaint2.setShader(new RadialGradient(0, 0, r2,
                    Color.argb(42, 168, 85, 247), Color.TRANSPARENT, Shader.TileMode.CLAMP));
            orbPaint3.setShader(new RadialGradient(0, 0, r3,
                    Color.argb(24, 244, 114, 182), Color.TRANSPARENT, Shader.TileMode.CLAMP));
            gridPaint.setColor(Color.argb(12, 255, 255, 255));
        } else {
            orbPaint1.setShader(new RadialGradient(0, 0, r1,
                    Color.argb(38, 14, 165, 233), Color.TRANSPARENT, Shader.TileMode.CLAMP));
            orbPaint2.setShader(new RadialGradient(0, 0, r2,
                    Color.argb(32, 147, 51, 234), Color.TRANSPARENT, Shader.TileMode.CLAMP));
            orbPaint3.setShader(new RadialGradient(0, 0, r3,
                    Color.argb(22, 219, 39, 119), Color.TRANSPARENT, Shader.TileMode.CLAMP));
            gridPaint.setColor(Color.argb(12, 15, 23, 42));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (w != cachedW || h != cachedH) rebuildShaders(w, h);

        // True #000000 AMOLED black in dark mode; crisp cool-white in light mode
        canvas.drawColor(darkMode ? Color.BLACK : Color.rgb(244, 246, 251));

        // Drifting orbs
        float ox1 = w * 0.14f + (float) Math.sin(phase) * (w * 0.10f);
        float oy1 = h * 0.12f + (float) Math.cos(phase) * (h * 0.06f);
        canvas.save();
        canvas.translate(ox1, oy1);
        canvas.drawCircle(0, 0, r1, orbPaint1);
        canvas.restore();

        float ox2 = w * 0.88f + (float) Math.cos(phase + 1.4f) * (w * 0.11f);
        float oy2 = h * 0.72f + (float) Math.sin(phase + 1.1f) * (h * 0.07f);
        canvas.save();
        canvas.translate(ox2, oy2);
        canvas.drawCircle(0, 0, r2, orbPaint2);
        canvas.restore();

        float ox3 = w * 0.52f + (float) Math.sin(phase * 2f) * (w * 0.12f);
        float oy3 = h * 0.44f + (float) Math.cos(phase * 2f) * (h * 0.05f);
        canvas.save();
        canvas.translate(ox3, oy3);
        canvas.drawCircle(0, 0, r3, orbPaint3);
        canvas.restore();

        // Ultra-subtle hairline grid
        float step = Math.max(48f, w / 8f);
        for (float x = step * 0.5f; x < w; x += step) {
            canvas.drawLine(x, 0, x, h, gridPaint);
        }
        for (float y = step * 0.5f; y < h; y += step) {
            canvas.drawLine(0, y, w, y, gridPaint);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
        }
    }
}

package com.itsprofessorx.countdown2027;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * Lightweight iOS-inspired glassmorphism card drawable:
 * translucent frosted fill, top specular highlight sheen, and a crisp
 * directional hairline refraction border — zero bitmap memory overhead.
 */
public final class GlassDrawable extends Drawable {
    private final float radius;
    private final float strokeWidth;
    private final int fillTop;
    private final int fillBottom;
    private final int borderTop;
    private final int borderBottom;
    private final int sheenTop;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final RectF sheenRect = new RectF();

    public GlassDrawable(float radiusPx, float strokeWidthPx, boolean darkMode, boolean elevated) {
        this.radius = radiusPx;
        this.strokeWidth = strokeWidthPx;
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(strokeWidthPx);

        if (darkMode) {
            if (elevated) {
                fillTop = Color.argb(34, 255, 255, 255);
                fillBottom = Color.argb(14, 255, 255, 255);
                borderTop = Color.argb(66, 255, 255, 255);
                borderBottom = Color.argb(18, 255, 255, 255);
                sheenTop = Color.argb(26, 255, 255, 255);
            } else {
                fillTop = Color.argb(22, 255, 255, 255);
                fillBottom = Color.argb(10, 18, 22, 32);
                borderTop = Color.argb(56, 255, 255, 255);
                borderBottom = Color.argb(16, 255, 255, 255);
                sheenTop = Color.argb(20, 255, 255, 255);
            }
        } else {
            if (elevated) {
                fillTop = Color.argb(235, 255, 255, 255);
                fillBottom = Color.argb(210, 245, 248, 255);
                borderTop = Color.argb(255, 255, 255, 255);
                borderBottom = Color.argb(28, 15, 23, 42);
                sheenTop = Color.argb(120, 255, 255, 255);
            } else {
                fillTop = Color.argb(210, 255, 255, 255);
                fillBottom = Color.argb(182, 248, 250, 255);
                borderTop = Color.argb(245, 255, 255, 255);
                borderBottom = Color.argb(24, 15, 23, 42);
                sheenTop = Color.argb(95, 255, 255, 255);
            }
        }
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        float half = strokeWidth * 0.5f;
        rect.set(bounds.left + half, bounds.top + half, bounds.right - half, bounds.bottom - half);
        sheenRect.set(rect.left, rect.top, rect.right, rect.top + Math.min(rect.height() * 0.42f, radius * 2.2f));

        fillPaint.setShader(new LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                fillTop, fillBottom, Shader.TileMode.CLAMP));

        borderPaint.setShader(new LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                borderTop, borderBottom, Shader.TileMode.CLAMP));

        sheenPaint.setShader(new LinearGradient(
                sheenRect.left, sheenRect.top, sheenRect.left, sheenRect.bottom,
                sheenTop, Color.TRANSPARENT, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(Canvas canvas) {
        if (rect.isEmpty()) return;
        canvas.drawRoundRect(rect, radius, radius, fillPaint);
        canvas.save();
        canvas.clipRect(sheenRect.left, sheenRect.top, sheenRect.right, sheenRect.bottom);
        canvas.drawRoundRect(rect, radius, radius, sheenPaint);
        canvas.restore();
        canvas.drawRoundRect(rect, radius, radius, borderPaint);
    }

    @Override
    public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
        sheenPaint.setAlpha(alpha);
        borderPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}

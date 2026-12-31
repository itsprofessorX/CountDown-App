package com.itsprofessorx.countdown2027;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Minimalist AMOLED fireworks/spark overlay for New Year 2027 celebration.
 */
public final class ConfettiOverlayView extends View {
    private static final int[] PALETTE = {
            Color.rgb(255, 255, 255),  // pure white
            Color.rgb(56, 189, 248),   // electric cyan
            Color.rgb(125, 211, 252),  // ice blue
            Color.rgb(251, 191, 36),   // warm gold
            Color.rgb(52, 211, 153)    // emerald
    };

    private static final class Spark {
        float x, y, vx, vy, size, life, maxLife;
        int color;
    }

    private final List<Spark> sparks = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private boolean animating = false;
    private long burstEndMs = 0L;
    private long nextBurstMs = 0L;
    private long lastFrameMs = 0L;

    public ConfettiOverlayView(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
    }

    public void launch(long durationMs) {
        long now = SystemClock.uptimeMillis();
        burstEndMs = now + durationMs;
        nextBurstMs = now;
        lastFrameMs = now;
        if (!animating) {
            animating = true;
            postInvalidateOnAnimation();
        }
    }

    private void spawnBurst() {
        int w = Math.max(1, getWidth());
        int h = Math.max(1, getHeight());
        float cx = w * (0.20f + random.nextFloat() * 0.60f);
        float cy = h * (0.14f + random.nextFloat() * 0.34f);
        float d = getResources().getDisplayMetrics().density;

        for (int i = 0; i < 38; i++) {
            Spark s = new Spark();
            double angle = random.nextDouble() * Math.PI * 2.0;
            float speed = (90f + random.nextFloat() * 260f) * d;
            s.x = cx;
            s.y = cy;
            s.vx = (float) (Math.cos(angle) * speed);
            s.vy = (float) (Math.sin(angle) * speed) - 45f * d;
            s.size = (2.0f + random.nextFloat() * 3.0f) * d;
            s.life = 0f;
            s.maxLife = 0.9f + random.nextFloat() * 0.8f;
            s.color = PALETTE[random.nextInt(PALETTE.length)];
            sparks.add(s);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!animating) return;

        long now = SystemClock.uptimeMillis();
        float dt = Math.min(0.05f, Math.max(0.001f, (now - lastFrameMs) / 1000f));
        lastFrameMs = now;

        if (now < burstEndMs && now >= nextBurstMs) {
            spawnBurst();
            nextBurstMs = now + 260L + random.nextInt(180);
        }

        float gravity = 280f * getResources().getDisplayMetrics().density;
        Iterator<Spark> it = sparks.iterator();
        while (it.hasNext()) {
            Spark s = it.next();
            s.life += dt;
            if (s.life >= s.maxLife) {
                it.remove();
                continue;
            }
            s.vx *= 0.98f;
            s.vy += gravity * dt;
            s.x += s.vx * dt;
            s.y += s.vy * dt;

            float alpha = Math.max(0f, 1f - (s.life / s.maxLife));
            paint.setColor(s.color);
            paint.setAlpha((int) (alpha * 255));
            canvas.drawCircle(s.x, s.y, s.size, paint);
        }

        if (now < burstEndMs || !sparks.isEmpty()) {
            postInvalidateOnAnimation();
        } else {
            animating = false;
        }
    }
}

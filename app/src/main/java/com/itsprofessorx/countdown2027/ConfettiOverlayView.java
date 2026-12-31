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
 * Hardware-accelerated native fireworks & confetti burst overlay for 2027 New Year.
 * Zero external libraries — runs at full display refresh rate and stops cleanly when done.
 */
public final class ConfettiOverlayView extends View {
    private static final int[] PALETTE = {
            Color.rgb(56, 189, 248),   // cyan
            Color.rgb(168, 85, 247),   // violet
            Color.rgb(244, 114, 182),  // pink
            Color.rgb(52, 211, 153),   // emerald
            Color.rgb(251, 191, 36),   // amber
            Color.rgb(255, 255, 255)   // white sparkle
    };

    private static final class Particle {
        float x, y, vx, vy, size, life, maxLife, rot, vRot;
        int color;
        boolean circle;
    }

    private final List<Particle> particles = new ArrayList<>();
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
        float cx = w * (0.15f + random.nextFloat() * 0.70f);
        float cy = h * (0.14f + random.nextFloat() * 0.42f);
        float density = getResources().getDisplayMetrics().density;

        int count = 42;
        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            double angle = random.nextDouble() * Math.PI * 2.0;
            float speed = (110f + random.nextFloat() * 290f) * density;
            p.x = cx;
            p.y = cy;
            p.vx = (float) (Math.cos(angle) * speed);
            p.vy = (float) (Math.sin(angle) * speed) - 65f * density;
            p.size = (3.5f + random.nextFloat() * 5.0f) * density;
            p.life = 0f;
            p.maxLife = 1.0f + random.nextFloat() * 0.9f;
            p.rot = random.nextFloat() * 360f;
            p.vRot = (random.nextFloat() - 0.5f) * 420f;
            p.color = PALETTE[random.nextInt(PALETTE.length)];
            p.circle = random.nextBoolean();
            particles.add(p);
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
            nextBurstMs = now + 280L + random.nextInt(160);
        }

        float gravity = 320f * getResources().getDisplayMetrics().density;
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.life += dt;
            if (p.life >= p.maxLife) {
                it.remove();
                continue;
            }
            p.vx *= 0.985f;
            p.vy += gravity * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.rot += p.vRot * dt;

            float alphaFrac = 1f - (p.life / p.maxLife);
            paint.setColor(p.color);
            paint.setAlpha((int) (Math.max(0f, Math.min(1f, alphaFrac)) * 255));

            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rot);
            if (p.circle) {
                canvas.drawCircle(0, 0, p.size * 0.5f, paint);
            } else {
                canvas.drawRect(-p.size * 0.6f, -p.size * 0.35f, p.size * 0.6f, p.size * 0.35f, paint);
            }
            canvas.restore();
        }

        if (now < burstEndMs || !particles.isEmpty()) {
            postInvalidateOnAnimation();
        } else {
            animating = false;
        }
    }
}

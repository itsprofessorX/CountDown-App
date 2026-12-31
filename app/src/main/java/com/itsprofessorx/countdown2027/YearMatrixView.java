package com.itsprofessorx.countdown2027;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

import java.time.LocalDate;

/**
 * Interactive responsive 365-dot year matrix for 2027.
 * Elapsed days are muted white, today uses the active accent,
 * future festival days glow soft gold, and tapping any dot reports its date & festival.
 */
public final class YearMatrixView extends View {
    public interface OnDaySelectedListener {
        void onDaySelected(LocalDate date, String festivalName);
    }

    private static final int TOTAL_DAYS = 365;
    private static final int COLS = 25; // clean 25 x 15 grid that scales on every phone width
    private static final int ROWS = (TOTAL_DAYS + COLS - 1) / COLS;

    private final Paint paintElapsed = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintFuture = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintFestival = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintToday = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintSelected = new Paint(Paint.ANTI_ALIAS_FLAG);

    private LocalDate today = LocalDate.of(2027, 1, 1);
    private int selectedIndex = -1;
    private float cell = 10f;
    private float offsetX = 0f;
    private float offsetY = 0f;
    private final boolean[] isFestival = new boolean[TOTAL_DAYS];
    private OnDaySelectedListener listener;

    public YearMatrixView(Context context) {
        super(context);
        paintElapsed.setColor(Color.parseColor("#52525B"));
        paintFuture.setColor(Color.parseColor("#1A1A22"));
        paintFestival.setColor(Color.parseColor("#FBBF24"));
        paintToday.setColor(Color.parseColor("#38BDF8"));

        paintSelected.setStyle(Paint.Style.STROKE);
        paintSelected.setColor(Color.WHITE);
        paintSelected.setStrokeWidth(Math.max(1.5f, context.getResources().getDisplayMetrics().density * 1.3f));

        LocalDate base = LocalDate.of(2027, 1, 1);
        for (int i = 0; i < TOTAL_DAYS; i++) {
            isFestival[i] = FestivalData.hasFestivalOn(base.plusDays(i));
        }
    }

    public void setDarkMode(boolean darkMode) {
        paintElapsed.setColor(darkMode ? Color.parseColor("#52525B") : Color.parseColor("#94A3B8"));
        paintFuture.setColor(darkMode ? Color.parseColor("#1A1A22") : Color.parseColor("#E2E8F0"));
        paintSelected.setColor(darkMode ? Color.WHITE : Color.parseColor("#0F172A"));
        invalidate();
    }

    public void setAccentColor(int color) {
        paintToday.setColor(color);
        invalidate();
    }

    public void setToday(LocalDate todayIST) {
        this.today = todayIST;
        invalidate();
    }

    public void setOnDaySelectedListener(OnDaySelectedListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        if (w <= 0) w = Math.round(300 * getResources().getDisplayMetrics().density);
        float c = w / (float) COLS;
        int h = Math.round(c * ROWS + getPaddingTop() + getPaddingBottom());
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth() - getPaddingLeft() - getPaddingRight();
        int h = getHeight() - getPaddingTop() - getPaddingBottom();
        if (w <= 0 || h <= 0) return;

        cell = Math.min(w / (float) COLS, h / (float) ROWS);
        offsetX = getPaddingLeft() + (w - cell * COLS) * 0.5f;
        offsetY = getPaddingTop() + (h - cell * ROWS) * 0.5f;
        float radius = cell * 0.30f;

        int todayIndex = -1;
        if (today.getYear() == 2027) {
            todayIndex = today.getDayOfYear() - 1;
        } else if (today.getYear() > 2027) {
            todayIndex = TOTAL_DAYS;
        }

        for (int i = 0; i < TOTAL_DAYS; i++) {
            int r = i / COLS;
            int c = i % COLS;
            float cx = offsetX + (c + 0.5f) * cell;
            float cy = offsetY + (r + 0.5f) * cell;

            if (i == todayIndex) {
                canvas.drawCircle(cx, cy, radius * 1.32f, paintToday);
            } else if (i < todayIndex) {
                canvas.drawCircle(cx, cy, isFestival[i] ? radius * 1.05f : radius,
                        isFestival[i] ? paintFestival : paintElapsed);
            } else if (isFestival[i]) {
                canvas.drawCircle(cx, cy, radius * 1.05f, paintFestival);
            } else {
                canvas.drawCircle(cx, cy, radius * 0.88f, paintFuture);
            }

            if (i == selectedIndex) {
                canvas.drawCircle(cx, cy, radius * 1.6f, paintSelected);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP && cell > 0f) {
            int c = (int) ((event.getX() - offsetX) / cell);
            int r = (int) ((event.getY() - offsetY) / cell);
            int idx = r * COLS + c;
            if (c >= 0 && c < COLS && r >= 0 && r < ROWS && idx >= 0 && idx < TOTAL_DAYS) {
                selectedIndex = idx;
                invalidate();
                TickFeedback.tap(this);
                if (listener != null) {
                    LocalDate date = LocalDate.of(2027, 1, 1).plusDays(idx);
                    listener.onDaySelected(date, FestivalData.getFestivalNameOn(date));
                }
                return true;
            }
        }
        return true;
    }
}

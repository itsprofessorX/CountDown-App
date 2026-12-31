package com.itsprofessorx.countdown2027;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Countdown 2027 — Modern Minimalist Full-AMOLED Edition.
 * Pure #000000 canvas, Swiss-inspired precision dial, hairline cards,
 * animated refresh button, and zero external dependencies.
 */
public final class MainActivity extends Activity {
    private static final String PREFS = "countdown_2028_amoled";
    private static final String KEY_TZ_IST = "tz_ist";
    private static final int REQ_POST_NOTIF = 1028;

    // Full AMOLED Palette
    private static final int AMOLED_BLACK = Color.BLACK;
    private static final int SURFACE = Color.parseColor("#0B0B0F");
    private static final int SURFACE_ALT = Color.parseColor("#111117");
    private static final int BORDER = Color.parseColor("#1D1D24");
    private static final int BORDER_STRONG = Color.parseColor("#2A2A34");
    private static final int TEXT_PRIMARY = Color.WHITE;
    private static final int TEXT_SECONDARY = Color.parseColor("#A1A1AA");
    private static final int TEXT_MUTED = Color.parseColor("#5C5C66");
    private static final int ACCENT = Color.parseColor("#38BDF8");
    private static final int ACCENT_SOFT = Color.parseColor("#7DD3FC");
    private static final int GREEN = Color.parseColor("#34D399");
    private static final int AMBER = Color.parseColor("#FBBF24");

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US);
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US);
    private static final DateTimeFormatter FEST_HERO_FMT =
            DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.US);
    private static final DateTimeFormatter FEST_ROW_FMT =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US);

    private SharedPreferences prefs;
    private boolean useIST = true;
    private boolean upcomingOpen = false;
    private boolean fireworksLaunched = false;
    private LocalDate lastFestivalDate = null;
    private float refreshSpinDeg = 0f;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, String> lastValues = new HashMap<>();
    private final List<View> entranceViews = new ArrayList<>();

    // UI references
    private LinearLayout contentColumn;
    private View liveDot;
    private ObjectAnimator livePulseAnim;
    private ImageView refreshIcon;
    private ImageView bellHeaderIcon;
    private LinearLayout notifToggleRow;
    private ImageView notifRowIcon;
    private TextView notifRowTitle;
    private TextView notifRowSub;
    private TextView notifRowPill;
    private TextView currentDateView;
    private TextView currentTimeView;
    private TextView tzIstBtn;
    private TextView tzLocalBtn;

    private YearRingView yearRing;
    private TextView heroDaysView;
    private TextView heroDaysLabel;
    private TextView heroClockView;
    private TextView heroPctView;
    private TextView heroSubMsg;

    private final LinearLayout[] statCards = new LinearLayout[3];
    private final TextView[] statVals = new TextView[3];

    private TextView elapsedPctView;
    private TextView elapsedDigitsView;
    private MinimalProgressBar elapsedBar;
    private TextView elapsedMsgView;

    private LinearLayout festivalHero;
    private LinearLayout upcomingToggle;
    private TextView upcomingToggleLabel;
    private ImageView upcomingChevron;
    private LinearLayout upcomingList;

    private ConfettiOverlayView confettiOverlay;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            updateAll();
            handler.postDelayed(this, 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        useIST = prefs.getBoolean(KEY_TZ_IST, true);

        configureAmoledWindow();
        buildUI();
        updateAll();
        playEntrance();
        AppUpdater.checkForUpdate(this, false);
    }

    private void configureAmoledWindow() {
        Window w = getWindow();
        w.setStatusBarColor(AMOLED_BLACK);
        w.setNavigationBarColor(AMOLED_BLACK);
        w.getDecorView().setBackgroundColor(AMOLED_BLACK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            w.setDecorFitsSystemWindows(false);
        } else {
            w.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    private void buildUI() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(AMOLED_BLACK);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(AMOLED_BLACK);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        scroll.setClipToPadding(false);

        contentColumn = new LinearLayout(this);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        int side = dp(20);
        contentColumn.setPadding(side, dp(24), side, dp(36));

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bottom = insets.getSystemWindowInsetBottom();
            int left = insets.getSystemWindowInsetLeft();
            int right = insets.getSystemWindowInsetRight();
            contentColumn.setPadding(side + left, top + dp(16), side + right, bottom + dp(30));
            return insets;
        });

        addBlock(buildTopBar(), dp(12));
        addBlock(buildClockStrip(), dp(18));
        addBlock(buildHeroDial(), dp(18));
        addBlock(buildStatRow(), dp(14));
        addBlock(buildElapsedCard(), dp(14));
        addBlock(buildFestivalCard(), dp(20));
        addBlock(buildFooter(), 0);

        scroll.addView(contentColumn, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, matchParent());

        confettiOverlay = new ConfettiOverlayView(this);
        root.addView(confettiOverlay, matchParent());

        setContentView(root);
    }

    private void addBlock(View view, int bottomMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = bottomMarginPx;
        contentColumn.addView(view, lp);
        entranceViews.add(view);
    }

    private View buildTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout liveRow = new LinearLayout(this);
        liveRow.setOrientation(LinearLayout.HORIZONTAL);
        liveRow.setGravity(Gravity.CENTER_VERTICAL);

        liveDot = new View(this);
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(GREEN);
        liveDot.setBackground(dot);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(dp(6), dp(6));
        dLp.rightMargin = dp(6);
        liveRow.addView(liveDot, dLp);

        TextView liveText = new TextView(this);
        liveText.setText(R.string.eyebrow_live);
        liveText.setTextColor(TEXT_MUTED);
        liveText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        liveText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        liveText.setLetterSpacing(0.18f);
        liveRow.addView(liveText);
        titleCol.addView(liveRow);

        TextView title = new TextView(this);
        title.setText(R.string.title_brand);
        title.setTextColor(TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        title.setLetterSpacing(-0.03f);
        title.setPadding(0, dp(2), 0, 0);
        titleCol.addView(title);

        bar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Animated Refresh button
        FrameLayout refreshBtn = iconCircleButton(R.drawable.ic_refresh, "Refresh countdown");
        refreshIcon = (ImageView) refreshBtn.getChildAt(0);
        refreshBtn.setOnClickListener(v -> performRefresh());
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        rLp.rightMargin = dp(8);
        bar.addView(refreshBtn, rLp);

        // Festival notification bell button
        FrameLayout bellBtn = iconCircleButton(R.drawable.ic_bell_off, "Festival alerts");
        bellHeaderIcon = (ImageView) bellBtn.getChildAt(0);
        bellBtn.setOnClickListener(v -> toggleNotifications());
        bellBtn.setOnLongClickListener(v -> {
            sendTestNotif();
            return true;
        });
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        bLp.rightMargin = dp(8);
        bar.addView(bellBtn, bLp);

        // Minimal Share button (tap copies, long-press opens Share Sheet)
        FrameLayout shareBtn = iconCircleButton(R.drawable.ic_copy, "Share countdown");
        shareBtn.setOnClickListener(v -> copySummary());
        shareBtn.setOnLongClickListener(v -> {
            openShareSheet();
            return true;
        });
        bar.addView(shareBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));

        return bar;
    }

    private FrameLayout iconCircleButton(int iconRes, String desc) {
        FrameLayout wrap = new FrameLayout(this);
        wrap.setBackground(pillDrawable(SURFACE_ALT, BORDER_STRONG, 1));
        wrap.setContentDescription(desc);

        ImageView iv = new ImageView(this);
        iv.setImageResource(iconRes);
        iv.setColorFilter(TEXT_PRIMARY);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(18), dp(18));
        lp.gravity = Gravity.CENTER;
        wrap.addView(iv, lp);
        return wrap;
    }

    private View buildClockStrip() {
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(dp(14), dp(10), dp(10), dp(10));
        strip.setBackground(cardDrawable(dp(14), SURFACE, BORDER));

        LinearLayout dateCol = new LinearLayout(this);
        dateCol.setOrientation(LinearLayout.VERTICAL);

        currentDateView = new TextView(this);
        currentDateView.setTextColor(TEXT_PRIMARY);
        currentDateView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        currentDateView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        currentDateView.setSingleLine(true);
        currentDateView.setEllipsize(TextUtils.TruncateAt.END);
        dateCol.addView(currentDateView);

        currentTimeView = new TextView(this);
        currentTimeView.setTextColor(TEXT_SECONDARY);
        currentTimeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        currentTimeView.setTypeface(Typeface.MONOSPACE);
        currentTimeView.setFontFeatureSettings("tnum");
        currentTimeView.setPadding(0, dp(2), 0, 0);
        dateCol.addView(currentTimeView);

        strip.addView(dateCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Minimal IST / LOCAL switcher
        LinearLayout tzWrap = new LinearLayout(this);
        tzWrap.setOrientation(LinearLayout.HORIZONTAL);
        tzWrap.setPadding(dp(3), dp(3), dp(3), dp(3));
        tzWrap.setBackground(pillDrawable(AMOLED_BLACK, BORDER, 1));

        tzIstBtn = buildTzBtn(getString(R.string.tz_ist), true);
        tzLocalBtn = buildTzBtn(getString(R.string.tz_local), false);
        tzWrap.addView(tzIstBtn);
        tzWrap.addView(tzLocalBtn);
        strip.addView(tzWrap);

        syncTzButtons();
        return strip;
    }

    private TextView buildTzBtn(String text, boolean isIst) {
        TextView btn = new TextView(this);
        btn.setText(text);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setLetterSpacing(0.08f);
        btn.setPadding(dp(11), dp(5), dp(11), dp(5));
        btn.setOnClickListener(v -> {
            if (useIST == isIst) return;
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            useIST = isIst;
            prefs.edit().putBoolean(KEY_TZ_IST, useIST).apply();
            syncTzButtons();
            updateDateTime();
        });
        return btn;
    }

    private void syncTzButtons() {
        GradientDrawable active = pillDrawable(TEXT_PRIMARY, TEXT_PRIMARY, 0);
        tzIstBtn.setBackground(useIST ? active : null);
        tzIstBtn.setTextColor(useIST ? AMOLED_BLACK : TEXT_MUTED);
        tzLocalBtn.setBackground(!useIST ? active : null);
        tzLocalBtn.setTextColor(!useIST ? AMOLED_BLACK : TEXT_MUTED);
    }

    private View buildHeroDial() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);
        wrap.setPadding(0, dp(4), 0, dp(4));

        int dialSize = dp(268);
        FrameLayout dialBox = new FrameLayout(this);
        dialBox.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            yearRing.replaySweep();
            confettiOverlay.launch(2600L);
        });

        yearRing = new YearRingView(this);
        dialBox.addView(yearRing, matchParent());

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);

        heroDaysLabel = new TextView(this);
        heroDaysLabel.setText(R.string.label_days_left);
        heroDaysLabel.setTextColor(TEXT_MUTED);
        heroDaysLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        heroDaysLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        heroDaysLabel.setLetterSpacing(0.20f);
        center.addView(heroDaysLabel);

        heroDaysView = new TextView(this);
        heroDaysView.setText("00");
        heroDaysView.setTextColor(TEXT_PRIMARY);
        heroDaysView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 62f);
        heroDaysView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        heroDaysView.setFontFeatureSettings("tnum");
        heroDaysView.setLetterSpacing(-0.04f);
        heroDaysView.setIncludeFontPadding(false);
        center.addView(heroDaysView);

        heroClockView = new TextView(this);
        heroClockView.setText("00 : 00 : 00");
        heroClockView.setTextColor(ACCENT_SOFT);
        heroClockView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        heroClockView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        heroClockView.setFontFeatureSettings("tnum");
        heroClockView.setLetterSpacing(0.06f);
        heroClockView.setPadding(0, dp(4), 0, 0);
        center.addView(heroClockView);

        heroPctView = new TextView(this);
        heroPctView.setText("0.0000% LEFT");
        heroPctView.setTextColor(TEXT_SECONDARY);
        heroPctView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        heroPctView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL));
        heroPctView.setFontFeatureSettings("tnum");
        heroPctView.setLetterSpacing(0.08f);
        heroPctView.setPadding(0, dp(8), 0, 0);
        center.addView(heroPctView);

        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.gravity = Gravity.CENTER;
        dialBox.addView(center, cLp);

        wrap.addView(dialBox, new LinearLayout.LayoutParams(dialSize, dialSize));

        heroSubMsg = new TextView(this);
        heroSubMsg.setTextColor(TEXT_SECONDARY);
        heroSubMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        heroSubMsg.setGravity(Gravity.CENTER);
        heroSubMsg.setPadding(dp(12), dp(8), dp(12), 0);
        wrap.addView(heroSubMsg);

        return wrap;
    }

    private View buildStatRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int[] labels = {R.string.stat_weeks, R.string.stat_weekends, R.string.stat_hours};

        for (int i = 0; i < 3; i++) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(8), dp(14), dp(8), dp(14));
            card.setBackground(cardDrawable(dp(16), SURFACE, BORDER));

            TextView val = new TextView(this);
            val.setText("0");
            val.setTextColor(TEXT_PRIMARY);
            val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
            val.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            val.setFontFeatureSettings("tnum");
            card.addView(val);

            TextView lbl = new TextView(this);
            lbl.setText(labels[i]);
            lbl.setTextColor(TEXT_MUTED);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            lbl.setLetterSpacing(0.14f);
            lbl.setPadding(0, dp(4), 0, 0);
            card.addView(lbl);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) lp.rightMargin = dp(10);
            row.addView(card, lp);

            statCards[i] = card;
            statVals[i] = val;
        }
        return row;
    }

    private View buildElapsedCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackground(cardDrawable(dp(18), SURFACE, BORDER));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText(R.string.label_elapsed);
        title.setTextColor(TEXT_MUTED);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLetterSpacing(0.16f);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        elapsedPctView = new TextView(this);
        elapsedPctView.setText("0.0000%");
        elapsedPctView.setTextColor(ACCENT);
        elapsedPctView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        elapsedPctView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        elapsedPctView.setFontFeatureSettings("tnum");
        head.addView(elapsedPctView);
        card.addView(head);

        elapsedDigitsView = new TextView(this);
        elapsedDigitsView.setText("00d 00h 00m 00s");
        elapsedDigitsView.setTextColor(TEXT_PRIMARY);
        elapsedDigitsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f);
        elapsedDigitsView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        elapsedDigitsView.setFontFeatureSettings("tnum");
        elapsedDigitsView.setLetterSpacing(-0.02f);
        elapsedDigitsView.setPadding(0, dp(8), 0, dp(12));
        card.addView(elapsedDigitsView);

        elapsedBar = new MinimalProgressBar(this, ACCENT, TEXT_PRIMARY);
        card.addView(elapsedBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(5)));

        elapsedMsgView = new TextView(this);
        elapsedMsgView.setTextColor(TEXT_SECONDARY);
        elapsedMsgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        elapsedMsgView.setPadding(0, dp(9), 0, 0);
        card.addView(elapsedMsgView);

        return card;
    }

    private View buildFestivalCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(15), dp(16), dp(15));
        card.setBackground(cardDrawable(dp(18), SURFACE, BORDER));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, dp(12));

        ImageView spark = new ImageView(this);
        spark.setImageResource(R.drawable.ic_sparkles);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(15), dp(15));
        spLp.rightMargin = dp(7);
        head.addView(spark, spLp);

        TextView title = new TextView(this);
        title.setText(R.string.label_festivals);
        title.setTextColor(TEXT_MUTED);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLetterSpacing(0.16f);
        head.addView(title);
        card.addView(head);

        festivalHero = new LinearLayout(this);
        festivalHero.setOrientation(LinearLayout.HORIZONTAL);
        festivalHero.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(festivalHero);

        upcomingToggle = new LinearLayout(this);
        upcomingToggle.setOrientation(LinearLayout.HORIZONTAL);
        upcomingToggle.setGravity(Gravity.CENTER_VERTICAL);
        upcomingToggle.setPadding(dp(12), dp(10), dp(12), dp(10));
        upcomingToggle.setBackground(cardDrawable(dp(11), SURFACE_ALT, BORDER));

        upcomingToggleLabel = new TextView(this);
        upcomingToggleLabel.setText(R.string.view_upcoming);
        upcomingToggleLabel.setTextColor(TEXT_SECONDARY);
        upcomingToggleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        upcomingToggleLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        upcomingToggle.addView(upcomingToggleLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        upcomingChevron = new ImageView(this);
        upcomingChevron.setImageResource(R.drawable.ic_chevron_down);
        upcomingChevron.setColorFilter(TEXT_SECONDARY);
        upcomingToggle.addView(upcomingChevron, new LinearLayout.LayoutParams(dp(16), dp(16)));

        LinearLayout.LayoutParams tgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tgLp.topMargin = dp(12);
        card.addView(upcomingToggle, tgLp);

        upcomingList = new LinearLayout(this);
        upcomingList.setOrientation(LinearLayout.VERTICAL);
        upcomingList.setVisibility(View.GONE);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = dp(8);
        card.addView(upcomingList, listLp);

        upcomingToggle.setOnClickListener(v -> toggleUpcoming());

        // Festival notification toggle row
        notifToggleRow = new LinearLayout(this);
        notifToggleRow.setOrientation(LinearLayout.HORIZONTAL);
        notifToggleRow.setGravity(Gravity.CENTER_VERTICAL);
        notifToggleRow.setPadding(dp(12), dp(11), dp(12), dp(11));
        notifToggleRow.setBackground(cardDrawable(dp(11), SURFACE_ALT, BORDER));

        notifRowIcon = new ImageView(this);
        notifRowIcon.setImageResource(R.drawable.ic_bell_off);
        LinearLayout.LayoutParams nIcLp = new LinearLayout.LayoutParams(dp(16), dp(16));
        nIcLp.rightMargin = dp(10);
        notifToggleRow.addView(notifRowIcon, nIcLp);

        LinearLayout nTextCol = new LinearLayout(this);
        nTextCol.setOrientation(LinearLayout.VERTICAL);

        notifRowTitle = new TextView(this);
        notifRowTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        notifRowTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        nTextCol.addView(notifRowTitle);

        notifRowSub = new TextView(this);
        notifRowSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        notifRowSub.setTextColor(TEXT_MUTED);
        notifRowSub.setPadding(0, dp(1), 0, 0);
        nTextCol.addView(notifRowSub);

        notifToggleRow.addView(nTextCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        notifRowPill = new TextView(this);
        notifRowPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        notifRowPill.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        notifRowPill.setPadding(dp(10), dp(4), dp(10), dp(4));
        notifToggleRow.addView(notifRowPill);

        LinearLayout.LayoutParams ntLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ntLp.topMargin = dp(10);
        card.addView(notifToggleRow, ntLp);

        notifToggleRow.setOnClickListener(v -> toggleNotifications());
        notifToggleRow.setOnLongClickListener(v -> {
            sendTestNotif();
            return true;
        });

        syncNotificationUI();
        return card;
    }

    private View buildFooter() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(2), dp(6), dp(2), dp(8));

        // Left side: very small Update & GitHub controls
        LinearLayout leftActions = new LinearLayout(this);
        leftActions.setOrientation(LinearLayout.HORIZONTAL);
        leftActions.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout updateLink = smallFooterAction(R.drawable.ic_download, R.string.footer_update);
        updateLink.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            AppUpdater.checkForUpdate(this, true);
        });
        leftActions.addView(updateLink);

        TextView dot = new TextView(this);
        dot.setText("·");
        dot.setTextColor(TEXT_MUTED);
        dot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        dot.setPadding(dp(8), 0, dp(8), 0);
        leftActions.addView(dot);

        LinearLayout githubLink = smallFooterAction(R.drawable.ic_github, R.string.footer_github);
        githubLink.setOnClickListener(v -> openUrl(getString(R.string.github_url)));
        leftActions.addView(githubLink);

        bar.addView(leftActions, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Right side: static "Built by ProFessor" (no underline, not clickable)
        TextView credit = new TextView(this);
        String prefix = "Built by ";
        String author = getString(R.string.author_name);
        SpannableString ss = new SpannableString(prefix + author);
        ss.setSpan(new ForegroundColorSpan(TEXT_MUTED), 0, prefix.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(TEXT_SECONDARY), prefix.length(), ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        credit.setText(ss);
        credit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        credit.setClickable(false);
        credit.setFocusable(false);
        bar.addView(credit, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        return bar;
    }

    private LinearLayout smallFooterAction(int iconRes, int labelRes) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(0, dp(4), 0, dp(4));

        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        icon.setColorFilter(TEXT_SECONDARY);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(12), dp(12));
        icLp.rightMargin = dp(4);
        item.addView(icon, icLp);

        TextView label = new TextView(this);
        label.setText(labelRes);
        label.setTextColor(TEXT_SECONDARY);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        item.addView(label);
        return item;
    }

    private void performRefresh() {
        refreshIcon.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        refreshSpinDeg += 360f;
        refreshIcon.animate()
                .rotation(refreshSpinDeg)
                .setDuration(580L)
                .setInterpolator(new OvershootInterpolator(1.1f))
                .start();

        // Force fresh recalculation & replay animations
        lastValues.clear();
        lastFestivalDate = null;
        updateAll();
        yearRing.replaySweep();
        elapsedBar.replay();

        for (int i = 0; i < statCards.length; i++) {
            View c = statCards[i];
            c.setScaleX(0.95f);
            c.setScaleY(0.95f);
            c.setAlpha(0.65f);
            c.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(320L)
                    .setStartDelay(i * 45L)
                    .setInterpolator(new DecelerateInterpolator(2f))
                    .start();
        }

        Toast.makeText(this, R.string.toast_refreshed, Toast.LENGTH_SHORT).show();
    }

    private void playEntrance() {
        DecelerateInterpolator ease = new DecelerateInterpolator(2.3f);
        for (int i = 0; i < entranceViews.size(); i++) {
            View v = entranceViews.get(i);
            v.setAlpha(0f);
            v.setTranslationY(dp(18));
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(560L)
                    .setStartDelay(i * 50L)
                    .setInterpolator(ease)
                    .start();
        }
    }

    private void startLivePulse() {
        if (livePulseAnim != null) livePulseAnim.cancel();
        livePulseAnim = ObjectAnimator.ofFloat(liveDot, View.ALPHA, 1f, 0.25f, 1f);
        livePulseAnim.setDuration(1800L);
        livePulseAnim.setRepeatCount(ValueAnimator.INFINITE);
        livePulseAnim.start();
    }

    private void updateAll() {
        updateDateTime();
        updateCountdown();
    }

    private void updateDateTime() {
        ZoneId zone = useIST ? FestivalData.IST : ZoneId.systemDefault();
        ZonedDateTime now = ZonedDateTime.now(zone);
        currentDateView.setText(now.format(DATE_FMT));
        currentTimeView.setText(now.format(TIME_FMT) + (useIST ? " IST" : " LOCAL"));
    }

    private void updateCountdown() {
        ZoneId localZone = ZoneId.systemDefault();
        ZonedDateTime now = ZonedDateTime.now(localZone);
        ZonedDateTime startYear = LocalDateTime.of(2027, 1, 1, 0, 0, 0).atZone(localZone);
        ZonedDateTime targetYear = LocalDateTime.of(2028, 1, 1, 0, 0, 0).atZone(localZone);

        long totalMs = Math.max(1L, targetYear.toInstant().toEpochMilli() - startYear.toInstant().toEpochMilli());
        long diffMs = Math.max(0L, targetYear.toInstant().toEpochMilli() - now.toInstant().toEpochMilli());
        long elapsedMs = Math.max(0L, Math.min(totalMs, now.toInstant().toEpochMilli() - startYear.toInstant().toEpochMilli()));

        double pctDone = (elapsedMs * 100.0) / totalMs;
        double pctLeft = 100.0 - pctDone;

        elapsedBar.setProgress((float) (pctDone / 100.0));
        elapsedPctView.setText(String.format(Locale.US, "%.4f%%", pctDone));

        if (diffMs <= 0L) {
            yearRing.setProgress(1f, true);
            heroDaysLabel.setText(R.string.happy_new_year);
            heroDaysLabel.setTextColor(AMBER);
            animateText("days", heroDaysView, "2028");
            heroDaysView.setTextColor(AMBER);
            heroClockView.setText("00 : 00 : 00");
            heroClockView.setTextColor(GREEN);
            heroPctView.setText("100.0000% COMPLETE");
            heroSubMsg.setText(R.string.happy_new_year_sub);
            heroSubMsg.setTextColor(TEXT_SECONDARY);
            statVals[0].setText("0");
            statVals[1].setText("0");
            statVals[2].setText("0");

            if (!fireworksLaunched) {
                fireworksLaunched = true;
                confettiOverlay.launch(5200L);
            }
        } else {
            long days = diffMs / 86_400_000L;
            long hours = (diffMs / 3_600_000L) % 24L;
            long minutes = (diffMs / 60_000L) % 60L;
            long seconds = (diffMs / 1000L) % 60L;

            yearRing.setProgress((float) (pctDone / 100.0), false);
            heroDaysLabel.setText(R.string.label_days_left);
            heroDaysLabel.setTextColor(TEXT_MUTED);
            heroDaysView.setTextColor(TEXT_PRIMARY);
            animateText("days", heroDaysView, String.format(Locale.US, "%02d", days));

            heroClockView.setTextColor(ACCENT_SOFT);
            heroClockView.setText(String.format(Locale.US, "%02d : %02d : %02d", hours, minutes, seconds));
            heroPctView.setText(String.format(Locale.US, "%.4f%% LEFT", pctLeft));
            heroSubMsg.setText(formatHumanTime(days, hours, minutes, seconds) + " until 2028");

            statVals[0].setText(String.valueOf(days / 7L));
            statVals[1].setText(String.valueOf(countWeekendsLeft(now.toLocalDate(), LocalDate.of(2028, 1, 1))));
            statVals[2].setText(NumberFormat.getIntegerInstance(Locale.US).format(diffMs / 3_600_000L));
        }

        long wDays = elapsedMs / 86_400_000L;
        long wHours = (elapsedMs / 3_600_000L) % 24L;
        long wMinutes = (elapsedMs / 60_000L) % 60L;
        long wSeconds = (elapsedMs / 1000L) % 60L;
        elapsedDigitsView.setText(String.format(Locale.US, "%02dd %02dh %02dm %02ds", wDays, wHours, wMinutes, wSeconds));
        elapsedMsgView.setText(formatHumanTime(wDays, wHours, wMinutes, wSeconds) + " passed in 2027");

        LocalDate todayIST = FestivalData.todayIST();
        if (!todayIST.equals(lastFestivalDate)) {
            lastFestivalDate = todayIST;
            renderFestivals();
        }
    }

    private void animateText(String key, TextView tv, String next) {
        if (next.equals(lastValues.get(key))) return;
        lastValues.put(key, next);
        tv.animate().cancel();
        tv.setText(next);
        tv.setAlpha(0.35f);
        tv.setScaleX(0.94f);
        tv.setScaleY(0.94f);
        tv.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(280L)
                .setInterpolator(new DecelerateInterpolator(2.2f))
                .start();
    }

    private void renderFestivals() {
        List<FestivalData.UpcomingFestival> upcoming = FestivalData.getUpcoming(FestivalData.todayIST());
        festivalHero.removeAllViews();
        upcomingList.removeAllViews();

        if (upcoming.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_upcoming_title);
            empty.setTextColor(TEXT_PRIMARY);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            festivalHero.addView(empty);
            upcomingToggleLabel.setText(R.string.no_upcoming);
            upcomingToggle.setEnabled(false);
            upcomingToggle.setAlpha(0.5f);
            return;
        }

        upcomingToggle.setEnabled(true);
        upcomingToggle.setAlpha(1f);
        upcomingToggleLabel.setText(upcomingOpen ? R.string.hide_upcoming : R.string.view_upcoming);

        FestivalData.UpcomingFestival next = upcoming.get(0);
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);

        TextView name = new TextView(this);
        name.setText(next.festival.name);
        name.setTextColor(TEXT_PRIMARY);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        name.setLetterSpacing(-0.02f);
        info.addView(name);

        TextView date = new TextView(this);
        date.setText(next.festival.date.format(FEST_HERO_FMT));
        date.setTextColor(TEXT_SECONDARY);
        date.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        date.setPadding(0, dp(3), 0, 0);
        info.addView(date);

        if (next.festival.region != null) {
            TextView reg = new TextView(this);
            reg.setText(next.festival.region);
            reg.setTextColor(TEXT_MUTED);
            reg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            reg.setPadding(0, dp(2), 0, 0);
            info.addView(reg);
        }
        if (next.festival.tentative) {
            TextView tent = new TextView(this);
            tent.setText(R.string.tentative_note);
            tent.setTextColor(AMBER);
            tent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            tent.setPadding(0, dp(3), 0, 0);
            info.addView(tent);
        }
        festivalHero.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        boolean isToday = next.diffDays == 0;
        TextView badge = new TextView(this);
        badge.setText(isToday ? "TODAY" : next.diffDays + "D LEFT");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        badge.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        badge.setTextColor(isToday ? AMBER : GREEN);
        badge.setPadding(dp(11), dp(6), dp(11), dp(6));
        badge.setBackground(pillDrawable(
                isToday ? Color.argb(30, 251, 191, 36) : Color.argb(26, 52, 211, 153),
                isToday ? Color.argb(90, 251, 191, 36) : Color.argb(72, 52, 211, 153),
                1));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.leftMargin = dp(10);
        festivalHero.addView(badge, bLp);

        int limit = Math.min(5, upcoming.size());
        for (int i = 0; i < limit; i++) {
            FestivalData.UpcomingFestival item = upcoming.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            row.setBackground(cardDrawable(dp(10), SURFACE_ALT, BORDER));

            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);

            TextView rName = new TextView(this);
            rName.setText(item.festival.name);
            rName.setTextColor(TEXT_PRIMARY);
            rName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            rName.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            left.addView(rName);

            if (item.festival.region != null) {
                TextView rReg = new TextView(this);
                rReg.setText(item.festival.region);
                rReg.setTextColor(TEXT_MUTED);
                rReg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                left.addView(rReg);
            }
            if (item.festival.tentative) {
                TextView rTent = new TextView(this);
                rTent.setText(R.string.tentative_note);
                rTent.setTextColor(AMBER);
                rTent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
                left.addView(rTent);
            }
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView rDate = new TextView(this);
            rDate.setText(item.festival.date.format(FEST_ROW_FMT));
            rDate.setTextColor(TEXT_MUTED);
            rDate.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dLp.rightMargin = dp(10);
            row.addView(rDate, dLp);

            TextView rDays = new TextView(this);
            rDays.setText(item.diffDays == 0 ? "TODAY" : item.diffDays + "d");
            rDays.setTextColor(ACCENT);
            rDays.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            rDays.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            row.addView(rDays);

            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < limit - 1) rowLp.bottomMargin = dp(6);
            upcomingList.addView(row, rowLp);
        }
    }

    private void toggleUpcoming() {
        upcomingOpen = !upcomingOpen;
        upcomingToggleLabel.setText(upcomingOpen ? R.string.hide_upcoming : R.string.view_upcoming);
        upcomingChevron.animate().rotation(upcomingOpen ? 180f : 0f).setDuration(240L).start();

        if (upcomingOpen) {
            upcomingList.setAlpha(0f);
            upcomingList.setTranslationY(-dp(6));
            upcomingList.setVisibility(View.VISIBLE);
            upcomingList.animate().alpha(1f).translationY(0f).setDuration(260L)
                    .setInterpolator(new DecelerateInterpolator(2f)).setListener(null).start();
        } else {
            upcomingList.animate().alpha(0f).translationY(-dp(6)).setDuration(180L)
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            upcomingList.setVisibility(View.GONE);
                        }
                    }).start();
        }
    }

    private void toggleNotifications() {
        notifToggleRow.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        boolean currentlyOn = FestivalNotifier.isEnabled(this);
        if (currentlyOn) {
            FestivalNotifier.setEnabled(this, false);
            syncNotificationUI();
            Toast.makeText(this, R.string.toast_notif_off, Toast.LENGTH_SHORT).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !FestivalNotifier.hasPermission(this)) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, REQ_POST_NOTIF);
            return;
        }

        enableFestivalNotifications();
    }

    private void enableFestivalNotifications() {
        FestivalNotifier.setEnabled(this, true);
        syncNotificationUI();
        FestivalNotifier.sendTestNotification(this);
        Toast.makeText(this, R.string.toast_notif_on, Toast.LENGTH_SHORT).show();
    }

    private void sendTestNotif() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !FestivalNotifier.hasPermission(this)) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, REQ_POST_NOTIF);
            return;
        }
        FestivalNotifier.sendTestNotification(this);
        Toast.makeText(this, R.string.toast_notif_test, Toast.LENGTH_SHORT).show();
    }

    private void syncNotificationUI() {
        boolean on = FestivalNotifier.isEnabled(this) && FestivalNotifier.hasPermission(this);
        if (bellHeaderIcon != null) {
            bellHeaderIcon.setImageResource(on ? R.drawable.ic_bell : R.drawable.ic_bell_off);
            bellHeaderIcon.setColorFilter(on ? ACCENT : TEXT_MUTED);
        }
        if (notifRowIcon != null) {
            notifRowIcon.setImageResource(on ? R.drawable.ic_bell : R.drawable.ic_bell_off);
            notifRowIcon.setColorFilter(on ? ACCENT : TEXT_MUTED);
        }
        if (notifRowTitle != null) {
            notifRowTitle.setText(on ? R.string.notif_title_on : R.string.notif_title_off);
            notifRowTitle.setTextColor(on ? TEXT_PRIMARY : TEXT_SECONDARY);
        }
        if (notifRowSub != null) {
            notifRowSub.setText(on ? R.string.notif_sub_on : R.string.notif_sub_off);
        }
        if (notifRowPill != null) {
            notifRowPill.setText(on ? "ON" : "OFF");
            notifRowPill.setTextColor(on ? AMOLED_BLACK : TEXT_MUTED);
            notifRowPill.setBackground(pillDrawable(
                    on ? ACCENT : AMOLED_BLACK,
                    on ? ACCENT : BORDER_STRONG,
                    on ? 0 : 1));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_POST_NOTIF) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableFestivalNotifications();
            } else {
                FestivalNotifier.setEnabled(this, false);
                syncNotificationUI();
                Toast.makeText(this, R.string.toast_notif_denied, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String buildShareText() {
        return "Countdown 2028: " + heroSubMsg.getText()
                + " (" + elapsedPctView.getText() + " of 2027 elapsed)";
    }

    private void copySummary() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Countdown 2028", buildShareText()));
                Toast.makeText(this, R.string.toast_copied, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, R.string.toast_copy_fail, Toast.LENGTH_SHORT).show();
        }
    }

    private void openShareSheet() {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, buildShareText());
        startActivity(Intent.createChooser(send, getString(R.string.app_name)));
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) {
        }
    }

    private static long countWeekendsLeft(LocalDate start, LocalDate targetExclusive) {
        long count = 0;
        LocalDate cursor = start;
        while (cursor.isBefore(targetExclusive)) {
            if (cursor.getDayOfWeek() == DayOfWeek.SATURDAY) count++;
            cursor = cursor.plusDays(1);
        }
        return count;
    }

    private static String formatHumanTime(long days, long hours, long minutes, long seconds) {
        List<String> parts = new ArrayList<>();
        if (days > 0) parts.add(days + "d");
        if (hours > 0) parts.add(hours + "h");
        if (minutes > 0) parts.add(minutes + "m");
        if (seconds > 0 || parts.isEmpty()) parts.add(seconds + "s");
        return TextUtils.join(" ", parts);
    }

    private GradientDrawable cardDrawable(float radiusPx, int fillColor, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(radiusPx);
        d.setColor(fillColor);
        d.setStroke(Math.max(1, dp(1)), strokeColor);
        return d;
    }

    private GradientDrawable pillDrawable(int fillColor, int strokeColor, int strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(999));
        d.setColor(fillColor);
        if (strokeDp > 0) {
            d.setStroke(Math.max(1, dp(strokeDp)), strokeColor);
        }
        return d;
    }

    private FrameLayout.LayoutParams matchParent() {
        return new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        yearRing.resume();
        startLivePulse();
        handler.removeCallbacks(ticker);
        updateAll();
        handler.postDelayed(ticker, 1000L);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
        yearRing.pause();
        if (livePulseAnim != null) livePulseAnim.cancel();
    }
}

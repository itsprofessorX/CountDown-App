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
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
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
import android.text.style.UnderlineSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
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
 * 2027 Countdown — AMOLED Minimalist iOS-Glass Edition.
 * Zero external dependencies for ultra-small APK size (~60-120 KB)
 * with buttery 60/120fps native Canvas & View animations.
 */
public final class MainActivity extends Activity {
    private static final String PREFS = "countdown_2027_prefs";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_TZ_IST = "tz_ist";

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.US);
    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US);
    private static final DateTimeFormatter FEST_HERO_FMT =
            DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.US);
    private static final DateTimeFormatter FEST_ROW_FMT =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US);

    private SharedPreferences prefs;
    private boolean darkMode = true;
    private boolean useIST = true;
    private boolean upcomingOpen = false;
    private boolean fireworksLaunched = false;
    private LocalDate lastFestivalDate = null;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, String> lastDigits = new HashMap<>();
    private final List<View> revealTargets = new ArrayList<>();

    // Core visual views
    private AmbientBackgroundView ambientBg;
    private ConfettiOverlayView confettiOverlay;
    private ScrollView scrollView;
    private LinearLayout contentColumn;

    // Header
    private TextView eyebrowText;
    private View liveDot;
    private TextView headlineTitle;
    private LinearLayout shareBtn;
    private TextView shareText;
    private ImageView shareIcon;
    private FrameLayout themeToggle;
    private View themeThumb;

    // Status bar
    private LinearLayout statusCard;
    private FrameLayout dateIconWrap;
    private ImageView dateIcon;
    private TextView currentDateView;
    private TextView currentTimeView;
    private LinearLayout tzSwitch;
    private TextView tzIstBtn;
    private TextView tzLocalBtn;

    // Time Left card
    private LinearLayout leftCard;
    private TextView leftCardTitle;
    private TextView pctLeftBadge;
    private final TextView[] leftDigits = new TextView[4];
    private final TextView[] leftLabels = new TextView[4];
    private final LinearLayout[] leftTiles = new LinearLayout[4];
    private ShimmerProgressView leftProgress;
    private TextView leftMessage;

    // Perspective strip
    private final LinearLayout[] statPills = new LinearLayout[3];
    private final TextView[] statVals = new TextView[3];
    private final TextView[] statLbls = new TextView[3];

    // Time Elapsed card
    private LinearLayout elapsedCard;
    private TextView elapsedCardTitle;
    private TextView pctElapsedBadge;
    private final TextView[] elapsedDigits = new TextView[4];
    private final TextView[] elapsedLabels = new TextView[4];
    private final LinearLayout[] elapsedTiles = new LinearLayout[4];
    private ShimmerProgressView elapsedProgress;
    private TextView elapsedMessage;

    // Festival card
    private LinearLayout festivalCard;
    private TextView festivalCardTitle;
    private LinearLayout festivalHero;
    private LinearLayout upcomingToggleBtn;
    private TextView upcomingToggleText;
    private ImageView upcomingChevron;
    private LinearLayout upcomingContainer;

    // Footer
    private TextView footerCredit;

    // Pulse animator
    private ObjectAnimator livePulseAnim;

    // Color tokens
    private int cTextPrimary, cTextSecondary, cTextMuted, cAccent, cAccent2, cPink, cGreen, cAmber;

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
        darkMode = prefs.getBoolean(KEY_DARK, true);
        useIST = prefs.getBoolean(KEY_TZ_IST, true);

        configureWindow();
        resolveColors();
        buildUI();
        applyTheme(false);
        runEntranceAnimations();
        updateAll();
    }

    private void configureWindow() {
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            w.setDecorFitsSystemWindows(false);
        } else {
            w.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    private void updateSystemBarIcons() {
        View decor = getWindow().getDecorView();
        int flags = decor.getSystemUiVisibility();
        if (darkMode) {
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        } else {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        }
        decor.setSystemUiVisibility(flags);
    }

    private void resolveColors() {
        if (darkMode) {
            cTextPrimary = Color.parseColor("#F5F5F7");
            cTextSecondary = Color.parseColor("#A1A1AA");
            cTextMuted = Color.parseColor("#71717A");
            cAccent = Color.parseColor("#38BDF8");
            cAccent2 = Color.parseColor("#A855F7");
            cPink = Color.parseColor("#F472B6");
            cGreen = Color.parseColor("#34D399");
            cAmber = Color.parseColor("#FBBF24");
        } else {
            cTextPrimary = Color.parseColor("#0F172A");
            cTextSecondary = Color.parseColor("#475569");
            cTextMuted = Color.parseColor("#64748B");
            cAccent = Color.parseColor("#0284C7");
            cAccent2 = Color.parseColor("#9333EA");
            cPink = Color.parseColor("#DB2777");
            cGreen = Color.parseColor("#059669");
            cAmber = Color.parseColor("#D97706");
        }
    }

    private void buildUI() {
        FrameLayout root = new FrameLayout(this);

        // Layer 1: True AMOLED black + drifting ambient glass orbs
        ambientBg = new AmbientBackgroundView(this);
        root.addView(ambientBg, matchParent());

        // Layer 2: Scrollable glass dashboard
        scrollView = new ScrollView(this);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        scrollView.setClipToPadding(false);

        contentColumn = new LinearLayout(this);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        int sidePad = dp(18);
        contentColumn.setPadding(sidePad, dp(24), sidePad, dp(36));

        // Respect notch / status bar / gesture bar insets cleanly
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bottom = insets.getSystemWindowInsetBottom();
            int left = insets.getSystemWindowInsetLeft();
            int right = insets.getSystemWindowInsetRight();
            contentColumn.setPadding(sidePad + left, top + dp(18), sidePad + right, bottom + dp(28));
            return insets;
        });

        // Header
        View header = buildHeader();
        addWithGap(header, dp(14));

        // Date & Time Status Bar
        statusCard = buildStatusBar();
        addWithGap(statusCard, dp(14));

        // Time Until 2027
        leftCard = buildCountdownCard(true);
        addWithGap(leftCard, dp(14));

        // Quick Perspective Strip
        View statsStrip = buildStatsStrip();
        addWithGap(statsStrip, dp(14));

        // Time Elapsed in 2026
        elapsedCard = buildCountdownCard(false);
        addWithGap(elapsedCard, dp(14));

        // Festival Card
        festivalCard = buildFestivalCard();
        addWithGap(festivalCard, dp(18));

        // Footer
        View footer = buildFooter();
        addWithGap(footer, 0);

        scrollView.addView(contentColumn, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scrollView, matchParent());

        // Layer 3: Fireworks / confetti overlay (on top, click-through)
        confettiOverlay = new ConfettiOverlayView(this);
        root.addView(confettiOverlay, matchParent());

        setContentView(root);
    }

    private void addWithGap(View view, int bottomMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = bottomMarginPx;
        contentColumn.addView(view, lp);
        revealTargets.add(view);
    }

    private View buildHeader() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(4), dp(2), dp(4));

        LinearLayout brandCol = new LinearLayout(this);
        brandCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout eyebrowRow = new LinearLayout(this);
        eyebrowRow.setOrientation(LinearLayout.HORIZONTAL);
        eyebrowRow.setGravity(Gravity.CENTER_VERTICAL);

        liveDot = new View(this);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(cGreen);
        liveDot.setBackground(dotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(7), dp(7));
        dotLp.rightMargin = dp(7);
        eyebrowRow.addView(liveDot, dotLp);

        eyebrowText = new TextView(this);
        eyebrowText.setText(R.string.eyebrow_live);
        eyebrowText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        eyebrowText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        eyebrowText.setLetterSpacing(0.14f);
        eyebrowRow.addView(eyebrowText);
        brandCol.addView(eyebrowRow);

        headlineTitle = new TextView(this);
        headlineTitle.setText(R.string.title_main);
        headlineTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
        headlineTitle.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        headlineTitle.setLetterSpacing(-0.03f);
        headlineTitle.setPadding(0, dp(2), 0, 0);
        headlineTitle.post(this::applyHeadlineGradient);
        // Easter egg: tap title to celebrate with fireworks!
        headlineTitle.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            confettiOverlay.launch(3200L);
        });
        brandCol.addView(headlineTitle);

        row.addView(brandCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Right actions: Share pill + Theme toggle
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        shareBtn = new LinearLayout(this);
        shareBtn.setOrientation(LinearLayout.HORIZONTAL);
        shareBtn.setGravity(Gravity.CENTER);
        shareBtn.setPadding(dp(12), dp(8), dp(13), dp(8));
        shareIcon = new ImageView(this);
        shareIcon.setImageResource(R.drawable.ic_copy);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(15), dp(15));
        icLp.rightMargin = dp(6);
        shareBtn.addView(shareIcon, icLp);
        shareText = new TextView(this);
        shareText.setText(R.string.action_share);
        shareText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        shareText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        shareBtn.addView(shareText);
        shareBtn.setOnClickListener(v -> copySummary());
        shareBtn.setOnLongClickListener(v -> {
            openShareSheet();
            return true;
        });

        LinearLayout.LayoutParams shareLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        shareLp.rightMargin = dp(8);
        actions.addView(shareBtn, shareLp);

        // Theme toggle pill (moon/sun)
        themeToggle = new FrameLayout(this);
        LinearLayout toggleIcons = new LinearLayout(this);
        toggleIcons.setOrientation(LinearLayout.HORIZONTAL);
        toggleIcons.setGravity(Gravity.CENTER_VERTICAL);
        toggleIcons.setPadding(dp(7), 0, dp(7), 0);

        ImageView moon = new ImageView(this);
        moon.setImageResource(R.drawable.ic_moon);
        LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        mLp.weight = 1f;
        toggleIcons.addView(moon, mLp);

        ImageView sun = new ImageView(this);
        sun.setImageResource(R.drawable.ic_sun);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        sLp.weight = 1f;
        toggleIcons.addView(sun, sLp);

        themeThumb = new View(this);
        FrameLayout.LayoutParams thumbLp = new FrameLayout.LayoutParams(dp(24), dp(24));
        thumbLp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        thumbLp.leftMargin = dp(4);
        themeToggle.addView(themeThumb, thumbLp);
        themeToggle.addView(toggleIcons, matchParent());

        themeToggle.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            darkMode = !darkMode;
            prefs.edit().putBoolean(KEY_DARK, darkMode).apply();
            resolveColors();
            applyTheme(true);
            renderFestivals();
        });
        actions.addView(themeToggle, new LinearLayout.LayoutParams(dp(58), dp(32)));

        row.addView(actions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    private LinearLayout buildStatusBar() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(14), dp(14));

        dateIconWrap = new FrameLayout(this);
        dateIcon = new ImageView(this);
        dateIcon.setImageResource(R.drawable.ic_calendar);
        FrameLayout.LayoutParams icLp = new FrameLayout.LayoutParams(dp(18), dp(18));
        icLp.gravity = Gravity.CENTER;
        dateIconWrap.addView(dateIcon, icLp);
        LinearLayout.LayoutParams wrapLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        wrapLp.rightMargin = dp(12);
        card.addView(dateIconWrap, wrapLp);

        LinearLayout dateCol = new LinearLayout(this);
        dateCol.setOrientation(LinearLayout.VERTICAL);

        currentDateView = new TextView(this);
        currentDateView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        currentDateView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        currentDateView.setSingleLine(true);
        currentDateView.setEllipsize(TextUtils.TruncateAt.END);
        dateCol.addView(currentDateView);

        currentTimeView = new TextView(this);
        currentTimeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        currentTimeView.setTypeface(Typeface.MONOSPACE);
        currentTimeView.setFontFeatureSettings("tnum");
        currentTimeView.setPadding(0, dp(2), 0, 0);
        dateCol.addView(currentTimeView);

        card.addView(dateCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // IST / Local segmented switch
        tzSwitch = new LinearLayout(this);
        tzSwitch.setOrientation(LinearLayout.HORIZONTAL);
        tzSwitch.setPadding(dp(3), dp(3), dp(3), dp(3));

        tzIstBtn = buildTzPill(getString(R.string.tz_ist), true);
        tzLocalBtn = buildTzPill(getString(R.string.tz_local), false);
        tzSwitch.addView(tzIstBtn);
        tzSwitch.addView(tzLocalBtn);

        card.addView(tzSwitch, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    private TextView buildTzPill(String label, boolean isIst) {
        TextView btn = new TextView(this);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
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

    private LinearLayout buildCountdownCard(boolean isLeft) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(16));

        // Header row
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, dp(16));

        ImageView icon = new ImageView(this);
        icon.setImageResource(isLeft ? R.drawable.ic_hourglass : R.drawable.ic_history);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(17), dp(17));
        icLp.rightMargin = dp(8);
        head.addView(icon, icLp);

        TextView title = new TextView(this);
        title.setText(isLeft ? R.string.card_until_2027 : R.string.card_elapsed_2026);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView badge = new TextView(this);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        badge.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        badge.setFontFeatureSettings("tnum");
        badge.setPadding(dp(10), dp(4), dp(10), dp(4));
        head.addView(badge);
        card.addView(head);

        // 4 Digit Tiles Row
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.HORIZONTAL);
        int[] labels = {R.string.label_days, R.string.label_hours, R.string.label_minutes, R.string.label_seconds};

        for (int i = 0; i < 4; i++) {
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(dp(4), dp(14), dp(4), dp(13));

            TextView digit = new TextView(this);
            digit.setText("00");
            digit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f);
            digit.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            digit.setFontFeatureSettings("tnum");
            digit.setLetterSpacing(-0.04f);
            digit.setIncludeFontPadding(false);
            tile.addView(digit);

            TextView lbl = new TextView(this);
            lbl.setText(labels[i]);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            lbl.setLetterSpacing(0.12f);
            lbl.setPadding(0, dp(6), 0, 0);
            tile.addView(lbl);

            LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 3) tLp.rightMargin = dp(8);
            grid.addView(tile, tLp);

            if (isLeft) {
                leftTiles[i] = tile;
                leftDigits[i] = digit;
                leftLabels[i] = lbl;
            } else {
                elapsedTiles[i] = tile;
                elapsedDigits[i] = digit;
                elapsedLabels[i] = lbl;
            }
        }
        card.addView(grid);

        // Shimmer progress bar
        ShimmerProgressView bar = new ShimmerProgressView(
                this,
                isLeft ? cAccent : cPink,
                cAccent2,
                Color.argb(24, 255, 255, 255));
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
        barLp.topMargin = dp(16);
        card.addView(bar, barLp);

        // Message line
        TextView msg = new TextView(this);
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        msg.setPadding(0, dp(11), 0, 0);
        msg.setLineSpacing(dp(2), 1f);
        card.addView(msg);

        if (isLeft) {
            leftCardTitle = title;
            pctLeftBadge = badge;
            leftProgress = bar;
            leftMessage = msg;
        } else {
            elapsedCardTitle = title;
            pctElapsedBadge = badge;
            elapsedProgress = bar;
            elapsedMessage = msg;
        }
        return card;
    }

    private View buildStatsStrip() {
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        int[] labels = {R.string.stat_weeks_left, R.string.stat_weekends_left, R.string.stat_hours_left};

        for (int i = 0; i < 3; i++) {
            LinearLayout pill = new LinearLayout(this);
            pill.setOrientation(LinearLayout.VERTICAL);
            pill.setPadding(dp(14), dp(13), dp(12), dp(13));

            TextView val = new TextView(this);
            val.setText("0");
            val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
            val.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            val.setFontFeatureSettings("tnum");
            pill.addView(val);

            TextView lbl = new TextView(this);
            lbl.setText(labels[i]);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            lbl.setPadding(0, dp(3), 0, 0);
            pill.addView(lbl);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) lp.rightMargin = dp(10);
            strip.addView(pill, lp);

            statPills[i] = pill;
            statVals[i] = val;
            statLbls[i] = lbl;
        }
        return strip;
    }

    private LinearLayout buildFestivalCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(16));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, dp(14));

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.drawable.ic_sparkles);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(17), dp(17));
        icLp.rightMargin = dp(8);
        head.addView(icon, icLp);

        festivalCardTitle = new TextView(this);
        festivalCardTitle.setText(R.string.card_next_festival);
        festivalCardTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        festivalCardTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        head.addView(festivalCardTitle);
        card.addView(head);

        festivalHero = new LinearLayout(this);
        festivalHero.setOrientation(LinearLayout.HORIZONTAL);
        festivalHero.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(festivalHero);

        // Expandable toggle button
        upcomingToggleBtn = new LinearLayout(this);
        upcomingToggleBtn.setOrientation(LinearLayout.HORIZONTAL);
        upcomingToggleBtn.setGravity(Gravity.CENTER_VERTICAL);
        upcomingToggleBtn.setPadding(dp(14), dp(11), dp(14), dp(11));

        upcomingToggleText = new TextView(this);
        upcomingToggleText.setText(R.string.view_upcoming);
        upcomingToggleText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        upcomingToggleText.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        upcomingToggleBtn.addView(upcomingToggleText, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        upcomingChevron = new ImageView(this);
        upcomingChevron.setImageResource(R.drawable.ic_chevron_down);
        upcomingToggleBtn.addView(upcomingChevron, new LinearLayout.LayoutParams(dp(16), dp(16)));

        LinearLayout.LayoutParams tgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tgLp.topMargin = dp(14);
        card.addView(upcomingToggleBtn, tgLp);

        upcomingContainer = new LinearLayout(this);
        upcomingContainer.setOrientation(LinearLayout.VERTICAL);
        upcomingContainer.setVisibility(View.GONE);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = dp(8);
        card.addView(upcomingContainer, listLp);

        upcomingToggleBtn.setOnClickListener(v -> toggleUpcoming());
        return card;
    }

    private View buildFooter() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);
        wrap.setPadding(0, dp(4), 0, dp(6));

        // Telegram gradient pill CTA
        LinearLayout tgBtn = new LinearLayout(this);
        tgBtn.setOrientation(LinearLayout.HORIZONTAL);
        tgBtn.setGravity(Gravity.CENTER);
        tgBtn.setPadding(dp(20), dp(12), dp(22), dp(12));
        GradientDrawable ctaBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.parseColor("#38BDF8"), Color.parseColor("#A855F7")});
        ctaBg.setCornerRadius(dp(999));
        tgBtn.setBackground(ctaBg);

        ImageView tgIcon = new ImageView(this);
        tgIcon.setImageResource(R.drawable.ic_telegram);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(17), dp(17));
        icLp.rightMargin = dp(8);
        tgBtn.addView(tgIcon, icLp);

        TextView tgText = new TextView(this);
        tgText.setText(R.string.cta_telegram);
        tgText.setTextColor(Color.WHITE);
        tgText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tgText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        tgBtn.addView(tgText);

        tgBtn.setOnClickListener(v -> openUrl(getString(R.string.telegram_url)));
        wrap.addView(tgBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        footerCredit = new TextView(this);
        footerCredit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        footerCredit.setGravity(Gravity.CENTER);
        footerCredit.setPadding(0, dp(14), 0, 0);
        footerCredit.setOnClickListener(v -> openUrl(getString(R.string.author_url)));
        wrap.addView(footerCredit);

        return wrap;
    }

    private void applyHeadlineGradient() {
        int w = headlineTitle.getWidth();
        if (w <= 0) return;
        Shader shader = new LinearGradient(
                0, 0, w, 0,
                cTextPrimary, cAccent, Shader.TileMode.CLAMP);
        headlineTitle.getPaint().setShader(shader);
        headlineTitle.invalidate();
    }

    private void applyTheme(boolean animate) {
        updateSystemBarIcons();
        ambientBg.setDarkMode(darkMode);
        getWindow().getDecorView().setBackgroundColor(darkMode ? Color.BLACK : Color.rgb(244, 246, 251));

        float rCard = dp(22);
        float rTile = dp(14);
        float rPill = dp(16);
        float stroke = Math.max(1f, getResources().getDisplayMetrics().density * 0.9f);

        // Glass cards
        statusCard.setBackground(new GlassDrawable(rCard, stroke, darkMode, false));
        leftCard.setBackground(new GlassDrawable(rCard, stroke, darkMode, false));
        elapsedCard.setBackground(new GlassDrawable(rCard, stroke, darkMode, false));
        festivalCard.setBackground(new GlassDrawable(rCard, stroke, darkMode, false));

        // Header
        eyebrowText.setTextColor(cTextMuted);
        headlineTitle.post(this::applyHeadlineGradient);
        shareBtn.setBackground(new GlassDrawable(dp(999), stroke, darkMode, true));
        shareText.setTextColor(cTextSecondary);
        shareIcon.setColorFilter(cTextSecondary);

        themeToggle.setBackground(new GlassDrawable(dp(999), stroke, darkMode, false));
        GradientDrawable thumbBg = new GradientDrawable();
        thumbBg.setShape(GradientDrawable.OVAL);
        thumbBg.setColor(darkMode ? Color.argb(60, 255, 255, 255) : Color.WHITE);
        thumbBg.setStroke(Math.max(1, dp(1)), darkMode ? Color.argb(65, 255, 255, 255) : Color.argb(28, 15, 23, 42));
        themeThumb.setBackground(thumbBg);
        float targetX = darkMode ? 0f : dp(26);
        if (animate) {
            themeThumb.animate().translationX(targetX).setDuration(300L)
                    .setInterpolator(new OvershootInterpolator(1.1f)).start();
        } else {
            themeThumb.setTranslationX(targetX);
        }

        // Status bar
        dateIconWrap.setBackground(new GlassDrawable(dp(11), stroke, darkMode, true));
        dateIcon.setColorFilter(cAccent);
        currentDateView.setTextColor(cTextPrimary);
        currentTimeView.setTextColor(cTextSecondary);
        tzSwitch.setBackground(new GlassDrawable(dp(999), stroke, darkMode, true));
        syncTzButtons();

        // Countdown cards
        leftCardTitle.setTextColor(cTextSecondary);
        elapsedCardTitle.setTextColor(cTextSecondary);
        pctLeftBadge.setBackground(new GlassDrawable(dp(999), stroke, darkMode, true));
        pctLeftBadge.setTextColor(cAccent);
        pctElapsedBadge.setBackground(new GlassDrawable(dp(999), stroke, darkMode, true));
        pctElapsedBadge.setTextColor(cPink);

        for (int i = 0; i < 4; i++) {
            leftTiles[i].setBackground(new GlassDrawable(rTile, stroke, darkMode, true));
            leftDigits[i].setTextColor(cAccent);
            leftLabels[i].setTextColor(cTextMuted);

            elapsedTiles[i].setBackground(new GlassDrawable(rTile, stroke, darkMode, true));
            elapsedDigits[i].setTextColor(cTextPrimary);
            elapsedLabels[i].setTextColor(cTextMuted);
        }

        int track = darkMode ? Color.argb(26, 255, 255, 255) : Color.argb(18, 15, 23, 42);
        leftProgress.setColors(cAccent, cAccent2, track);
        elapsedProgress.setColors(cPink, cAccent2, track);
        leftMessage.setTextColor(cTextSecondary);
        elapsedMessage.setTextColor(cTextSecondary);

        // Perspective pills
        for (int i = 0; i < 3; i++) {
            statPills[i].setBackground(new GlassDrawable(rPill, stroke, darkMode, false));
            statVals[i].setTextColor(cTextPrimary);
            statLbls[i].setTextColor(cTextMuted);
        }

        // Festival card
        festivalCardTitle.setTextColor(cTextSecondary);
        upcomingToggleBtn.setBackground(new GlassDrawable(dp(12), stroke, darkMode, true));
        upcomingToggleText.setTextColor(cTextSecondary);
        upcomingChevron.setColorFilter(cTextSecondary);

        // Footer credit with colored heart & underlined author link
        String prefix = "Made with ";
        String heart = "♥";
        String mid = " by ";
        String author = getString(R.string.author_name);
        SpannableString ss = new SpannableString(prefix + heart + mid + author);
        ss.setSpan(new ForegroundColorSpan(cTextMuted), 0, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int hStart = prefix.length();
        ss.setSpan(new ForegroundColorSpan(cPink), hStart, hStart + heart.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int aStart = ss.length() - author.length();
        ss.setSpan(new ForegroundColorSpan(cTextPrimary), aStart, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new UnderlineSpan(), aStart, ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        footerCredit.setText(ss);
    }

    private void syncTzButtons() {
        GradientDrawable activePill = new GradientDrawable();
        activePill.setCornerRadius(dp(999));
        activePill.setColor(cAccent);

        tzIstBtn.setBackground(useIST ? activePill : null);
        tzIstBtn.setTextColor(useIST ? (darkMode ? Color.BLACK : Color.WHITE) : cTextMuted);

        tzLocalBtn.setBackground(!useIST ? activePill : null);
        tzLocalBtn.setTextColor(!useIST ? (darkMode ? Color.BLACK : Color.WHITE) : cTextMuted);
    }

    private void runEntranceAnimations() {
        DecelerateInterpolator ease = new DecelerateInterpolator(2.2f);
        for (int i = 0; i < revealTargets.size(); i++) {
            View v = revealTargets.get(i);
            v.setAlpha(0f);
            v.setTranslationY(dp(20));
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(600L)
                    .setStartDelay(i * 55L)
                    .setInterpolator(ease)
                    .start();
        }
    }

    private void startLivePulse() {
        if (livePulseAnim != null) livePulseAnim.cancel();
        livePulseAnim = ObjectAnimator.ofFloat(liveDot, View.ALPHA, 1f, 0.35f, 1f);
        livePulseAnim.setDuration(1900L);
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
        currentTimeView.setText(now.format(TIME_FMT) + (useIST ? " IST" : " Local"));
    }

    private void updateCountdown() {
        ZoneId localZone = ZoneId.systemDefault();
        ZonedDateTime now = ZonedDateTime.now(localZone);
        ZonedDateTime start2026 = LocalDateTime.of(2026, 1, 1, 0, 0, 0).atZone(localZone);
        ZonedDateTime target2027 = LocalDateTime.of(2027, 1, 1, 0, 0, 0).atZone(localZone);

        long totalMs = Math.max(1L, target2027.toInstant().toEpochMilli() - start2026.toInstant().toEpochMilli());
        long diffMs = Math.max(0L, target2027.toInstant().toEpochMilli() - now.toInstant().toEpochMilli());
        long elapsedMs = Math.max(0L, Math.min(totalMs, now.toInstant().toEpochMilli() - start2026.toInstant().toEpochMilli()));

        double pctDone = (elapsedMs * 100.0) / totalMs;
        double pctLeft = 100.0 - pctDone;

        leftProgress.setProgress((float) (pctLeft / 100.0));
        elapsedProgress.setProgress((float) (pctDone / 100.0));
        pctLeftBadge.setText(String.format(Locale.US, "%.4f%% left", pctLeft));
        pctElapsedBadge.setText(String.format(Locale.US, "%.4f%% done", pctDone));

        if (diffMs <= 0L) {
            for (int i = 0; i < 4; i++) {
                setAnimatedDigit("l" + i, leftDigits[i], 0);
            }
            leftMessage.setText(R.string.happy_new_year);
            leftMessage.setTextColor(cAmber);
            leftMessage.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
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

            setAnimatedDigit("l0", leftDigits[0], days);
            setAnimatedDigit("l1", leftDigits[1], hours);
            setAnimatedDigit("l2", leftDigits[2], minutes);
            setAnimatedDigit("l3", leftDigits[3], seconds);

            leftMessage.setTextColor(cTextSecondary);
            leftMessage.setTypeface(Typeface.DEFAULT);
            leftMessage.setText(formatHumanTime(days, hours, minutes, seconds) + " left until 2027");

            statVals[0].setText(String.valueOf(days / 7L));
            statVals[1].setText(String.valueOf(countWeekendsLeft(now.toLocalDate(), LocalDate.of(2027, 1, 1))));
            statVals[2].setText(NumberFormat.getIntegerInstance(Locale.US).format(diffMs / 3_600_000L));
        }

        long wDays = elapsedMs / 86_400_000L;
        long wHours = (elapsedMs / 3_600_000L) % 24L;
        long wMinutes = (elapsedMs / 60_000L) % 60L;
        long wSeconds = (elapsedMs / 1000L) % 60L;

        setAnimatedDigit("e0", elapsedDigits[0], wDays);
        setAnimatedDigit("e1", elapsedDigits[1], wHours);
        setAnimatedDigit("e2", elapsedDigits[2], wMinutes);
        setAnimatedDigit("e3", elapsedDigits[3], wSeconds);
        elapsedMessage.setText(formatHumanTime(wDays, wHours, wMinutes, wSeconds) + " passed in 2026");

        LocalDate todayIST = FestivalData.todayIST();
        if (!todayIST.equals(lastFestivalDate)) {
            lastFestivalDate = todayIST;
            renderFestivals();
        }
    }

    private void setAnimatedDigit(String key, TextView tv, long value) {
        String formatted = String.format(Locale.US, "%02d", value);
        if (formatted.equals(lastDigits.get(key))) return;
        lastDigits.put(key, formatted);

        tv.animate().cancel();
        tv.setText(formatted);
        tv.setAlpha(0.28f);
        tv.setTranslationY(dp(9));
        tv.setScaleX(0.94f);
        tv.setScaleY(0.94f);
        tv.animate()
                .alpha(1f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(300L)
                .setInterpolator(new DecelerateInterpolator(2.2f))
                .start();
    }

    private void renderFestivals() {
        List<FestivalData.UpcomingFestival> upcoming = FestivalData.getUpcoming(FestivalData.todayIST());
        festivalHero.removeAllViews();
        upcomingContainer.removeAllViews();

        if (upcoming.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_upcoming_title);
            empty.setTextColor(cTextPrimary);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
            empty.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            festivalHero.addView(empty);
            upcomingToggleText.setText(R.string.no_upcoming);
            upcomingToggleBtn.setEnabled(false);
            upcomingToggleBtn.setAlpha(0.55f);
            return;
        }

        upcomingToggleBtn.setEnabled(true);
        upcomingToggleBtn.setAlpha(1f);
        upcomingToggleText.setText(upcomingOpen ? R.string.hide_upcoming : R.string.view_upcoming);

        FestivalData.UpcomingFestival next = upcoming.get(0);
        LinearLayout infoCol = new LinearLayout(this);
        infoCol.setOrientation(LinearLayout.VERTICAL);

        TextView nameTv = new TextView(this);
        nameTv.setText(next.festival.name);
        nameTv.setTextColor(cTextPrimary);
        nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        nameTv.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        nameTv.setLetterSpacing(-0.02f);
        infoCol.addView(nameTv);

        infoCol.addView(metaRow(R.drawable.ic_calendar, next.festival.date.format(FEST_HERO_FMT), cTextSecondary));
        if (next.festival.region != null) {
            infoCol.addView(metaRow(R.drawable.ic_pin, next.festival.region, cTextSecondary));
        }
        if (next.festival.tentative) {
            infoCol.addView(metaRow(R.drawable.ic_info, getString(R.string.tentative_note), cAmber));
        }

        festivalHero.addView(infoCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Days badge
        TextView badge = new TextView(this);
        boolean isToday = next.diffDays == 0;
        badge.setText(isToday ? "Today!" : next.diffDays + " day" + (next.diffDays != 1 ? "s" : "") + " left");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        badge.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        badge.setTextColor(isToday ? cAmber : cGreen);
        badge.setPadding(dp(12), dp(6), dp(12), dp(6));

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(999));
        if (isToday) {
            badgeBg.setColor(Color.argb(38, 251, 191, 36));
            badgeBg.setStroke(dp(1), Color.argb(95, 251, 191, 36));
        } else {
            badgeBg.setColor(Color.argb(32, 52, 211, 153));
            badgeBg.setStroke(dp(1), Color.argb(72, 52, 211, 153));
        }
        badge.setBackground(badgeBg);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bLp.leftMargin = dp(12);
        festivalHero.addView(badge, bLp);

        // Next 5 festivals in expandable list
        int limit = Math.min(5, upcoming.size());
        float stroke = Math.max(1f, getResources().getDisplayMetrics().density * 0.7f);
        for (int i = 0; i < limit; i++) {
            FestivalData.UpcomingFestival item = upcoming.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            row.setBackground(new GlassDrawable(dp(11), stroke, darkMode, true));

            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);

            TextView rName = new TextView(this);
            rName.setText(item.festival.name);
            rName.setTextColor(cTextPrimary);
            rName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            rName.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            left.addView(rName);

            if (item.festival.region != null) {
                TextView rRegion = new TextView(this);
                rRegion.setText(item.festival.region);
                rRegion.setTextColor(cTextMuted);
                rRegion.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
                left.addView(rRegion);
            }
            if (item.festival.tentative) {
                TextView rTent = new TextView(this);
                rTent.setText(R.string.tentative_short);
                rTent.setTextColor(cAmber);
                rTent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                left.addView(rTent);
            }
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView rDate = new TextView(this);
            rDate.setText(item.festival.date.format(FEST_ROW_FMT));
            rDate.setTextColor(cTextMuted);
            rDate.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            LinearLayout.LayoutParams rdLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rdLp.rightMargin = dp(10);
            row.addView(rDate, rdLp);

            TextView rDays = new TextView(this);
            rDays.setText(item.diffDays == 0 ? "Today" : item.diffDays + "d");
            rDays.setTextColor(cAccent);
            rDays.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            rDays.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            row.addView(rDays);

            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < limit - 1) rowLp.bottomMargin = dp(6);
            upcomingContainer.addView(row, rowLp);
        }
    }

    private LinearLayout metaRow(int iconRes, String text, int color) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(4), 0, 0);

        ImageView iv = new ImageView(this);
        iv.setImageResource(iconRes);
        iv.setColorFilter(color);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(13), dp(13));
        icLp.rightMargin = dp(6);
        row.addView(iv, icLp);

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        row.addView(tv);
        return row;
    }

    private void toggleUpcoming() {
        upcomingOpen = !upcomingOpen;
        upcomingToggleText.setText(upcomingOpen ? R.string.hide_upcoming : R.string.view_upcoming);
        upcomingChevron.animate().rotation(upcomingOpen ? 180f : 0f).setDuration(260L).start();

        if (upcomingOpen) {
            upcomingContainer.setAlpha(0f);
            upcomingContainer.setTranslationY(-dp(8));
            upcomingContainer.setVisibility(View.VISIBLE);
            upcomingContainer.animate().alpha(1f).translationY(0f).setDuration(280L)
                    .setInterpolator(new DecelerateInterpolator(2f)).setListener(null).start();
        } else {
            upcomingContainer.animate().alpha(0f).translationY(-dp(8)).setDuration(200L)
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            upcomingContainer.setVisibility(View.GONE);
                        }
                    }).start();
        }
    }

    private String buildShareText() {
        return "2027 Countdown: " + leftMessage.getText()
                + " (" + pctElapsedBadge.getText() + " of 2026 complete)";
    }

    private void copySummary() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("2027 Countdown", buildShareText()));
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
        if (days > 0) parts.add(days + " day" + (days != 1 ? "s" : ""));
        if (hours > 0) parts.add(hours + " hour" + (hours != 1 ? "s" : ""));
        if (minutes > 0) parts.add(minutes + " minute" + (minutes != 1 ? "s" : ""));
        if (seconds > 0 || parts.isEmpty()) parts.add(seconds + " second" + (seconds != 1 ? "s" : ""));
        if (parts.size() == 1) return parts.get(0);
        return TextUtils.join(", ", parts.subList(0, parts.size() - 1))
                + ", and " + parts.get(parts.size() - 1);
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
        ambientBg.resume();
        leftProgress.resumeShimmer();
        elapsedProgress.resumeShimmer();
        startLivePulse();
        handler.removeCallbacks(ticker);
        updateAll();
        handler.postDelayed(ticker, 1000L);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
        ambientBg.pause();
        leftProgress.pauseShimmer();
        elapsedProgress.pauseShimmer();
        if (livePulseAnim != null) livePulseAnim.cancel();
    }
}

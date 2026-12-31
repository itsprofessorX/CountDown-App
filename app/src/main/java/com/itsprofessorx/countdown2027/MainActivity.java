package com.itsprofessorx.countdown2027;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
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
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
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
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Countdown 2028 — Modern Minimalist Full-AMOLED Edition (v3.0).
 * Responsive across compact phones, tall screens, foldables, and tablets.
 * Pure #000000 AMOLED with 8 integrated features and zero external dependencies.
 */
public final class MainActivity extends Activity {
    private static final String PREFS = "countdown_2028_amoled";
    private static final String KEY_TZ_IST = "tz_ist";
    private static final int REQ_POST_NOTIF = 1028;

    private static final int AMOLED_BLACK = Color.BLACK;
    private static final int SURFACE = Color.parseColor("#0B0B0F");
    private static final int SURFACE_ALT = Color.parseColor("#111117");
    private static final int BORDER = Color.parseColor("#1D1D24");
    private static final int BORDER_STRONG = Color.parseColor("#2A2A34");
    private static final int TEXT_PRIMARY = Color.WHITE;
    private static final int TEXT_SECONDARY = Color.parseColor("#A1A1AA");
    private static final int TEXT_MUTED = Color.parseColor("#5C5C66");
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
    private ThemePalette.Theme theme;
    private boolean useIST = true;
    private boolean upcomingOpen = false;
    private boolean fireworksLaunched = false;
    private LocalDate lastFestivalDate = null;
    private int lastMinute = -1;
    private float refreshSpinDeg = 0f;
    private String currentQuote = "";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, String> lastValues = new HashMap<>();
    private final List<View> entranceViews = new ArrayList<>();
    private final List<FrameLayout> accentDots = new ArrayList<>();

    // UI references
    private LinearLayout contentColumn;
    private View liveDot;
    private ObjectAnimator livePulseAnim;
    private ImageView refreshIcon;
    private ImageView bellHeaderIcon;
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
    private TextView quoteView;

    private ImageView soundIcon;
    private TextView soundLabel;
    private LinearLayout soundPill;

    private final LinearLayout[] statCards = new LinearLayout[3];
    private final TextView[] statVals = new TextView[3];

    private TextView elapsedPctView;
    private TextView elapsedDigitsView;
    private MinimalProgressBar elapsedBar;
    private TextView elapsedMsgView;

    private YearMatrixView yearMatrix;
    private TextView matrixLegend;
    private TextView matrixCaption;

    private LinearLayout milestoneContainer;
    private TextView milestoneAddBtn;

    private LinearLayout festivalHero;
    private LinearLayout upcomingToggle;
    private TextView upcomingToggleLabel;
    private ImageView upcomingChevron;
    private LinearLayout upcomingList;

    private LinearLayout notifToggleRow;
    private ImageView notifRowIcon;
    private TextView notifRowTitle;
    private TextView notifRowSub;
    private TextView notifRowPill;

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
        theme = ThemePalette.current(this);

        configureAmoledWindow();
        buildUI();
        applyAccentTheme();
        updateAll();
        renderMilestones();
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

    private int computeContentWidthPx() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int maxCol = dp(600);
        return Math.min(dm.widthPixels, maxCol);
    }

    private void buildUI() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(AMOLED_BLACK);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(AMOLED_BLACK);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        scroll.setClipToPadding(false);

        FrameLayout centerWrap = new FrameLayout(this);
        centerWrap.setBackgroundColor(AMOLED_BLACK);

        contentColumn = new LinearLayout(this);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        int side = dp(18);
        contentColumn.setPadding(side, dp(22), side, dp(34));

        FrameLayout.LayoutParams colLp = new FrameLayout.LayoutParams(
                computeContentWidthPx(), ViewGroup.LayoutParams.WRAP_CONTENT);
        colLp.gravity = Gravity.CENTER_HORIZONTAL;
        centerWrap.addView(contentColumn, colLp);

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bottom = insets.getSystemWindowInsetBottom();
            int left = insets.getSystemWindowInsetLeft();
            int right = insets.getSystemWindowInsetRight();
            contentColumn.setPadding(side + left, top + dp(14), side + right, bottom + dp(28));
            return insets;
        });

        addBlock(buildTopBar(), dp(12));
        addBlock(buildClockStrip(), dp(12));
        addBlock(buildAccentPickerRow(), dp(10));
        addBlock(buildHeroDial(), dp(12));
        addBlock(buildQuickActionsRow(), dp(14));
        addBlock(buildStatRow(), dp(14));
        addBlock(buildElapsedCard(), dp(14));
        addBlock(buildMatrixCard(), dp(14));
        addBlock(buildMilestonesCard(), dp(14));
        addBlock(buildFestivalCard(), dp(18));
        addBlock(buildFooter(), 0);

        scroll.addView(centerWrap, new FrameLayout.LayoutParams(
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
        liveText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        liveText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        liveText.setLetterSpacing(0.18f);
        liveRow.addView(liveText);
        titleCol.addView(liveRow);

        TextView title = new TextView(this);
        title.setText(R.string.title_brand);
        title.setTextColor(TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        title.setLetterSpacing(-0.03f);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(0, dp(2), 0, 0);
        titleCol.addView(title);

        bar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Animated Refresh
        FrameLayout refreshBtn = iconCircleButton(R.drawable.ic_refresh, "Refresh");
        refreshIcon = (ImageView) refreshBtn.getChildAt(0);
        refreshBtn.setOnClickListener(v -> performRefresh());
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        rLp.rightMargin = dp(7);
        bar.addView(refreshBtn, rLp);

        // Bell Notifications Toggle
        FrameLayout bellBtn = iconCircleButton(R.drawable.ic_bell_off, "Festival alerts");
        bellHeaderIcon = (ImageView) bellBtn.getChildAt(0);
        bellBtn.setOnClickListener(v -> toggleNotifications());
        bellBtn.setOnLongClickListener(v -> {
            sendTestNotif();
            return true;
        });
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        bLp.rightMargin = dp(7);
        bar.addView(bellBtn, bLp);

        // Share button (tap = 9:16 Story Card, long-press = copy summary)
        FrameLayout shareBtn = iconCircleButton(R.drawable.ic_copy, "Share");
        shareBtn.setOnClickListener(v -> copySummary());
        shareBtn.setOnLongClickListener(v -> {
            ShareCardGenerator.shareStoryCard(this);
            return true;
        });
        bar.addView(shareBtn, new LinearLayout.LayoutParams(dp(38), dp(38)));

        return bar;
    }

    private FrameLayout iconCircleButton(int iconRes, String desc) {
        FrameLayout wrap = new FrameLayout(this);
        wrap.setBackground(pillDrawable(SURFACE_ALT, BORDER_STRONG, 1));
        wrap.setContentDescription(desc);

        ImageView iv = new ImageView(this);
        iv.setImageResource(iconRes);
        iv.setColorFilter(TEXT_PRIMARY);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(17), dp(17));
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
        currentDateView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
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

    private View buildAccentPickerRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(2), dp(4), dp(2));

        TextView label = new TextView(this);
        label.setText("ACCENT");
        label.setTextColor(TEXT_MUTED);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setLetterSpacing(0.16f);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lblLp.rightMargin = dp(10);
        row.addView(label, lblLp);

        accentDots.clear();
        for (int i = 0; i < ThemePalette.THEMES.length; i++) {
            final int idx = i;
            ThemePalette.Theme t = ThemePalette.THEMES[i];
            int outerSize = dp(26);
            int innerSize = dp(16);

            FrameLayout ring = new FrameLayout(this);
            LinearLayout.LayoutParams outerLp = new LinearLayout.LayoutParams(outerSize, outerSize);
            outerLp.rightMargin = dp(6);
            ring.setContentDescription(t.name + " accent");

            View inner = new View(this);
            GradientDrawable innerBg = new GradientDrawable();
            innerBg.setShape(GradientDrawable.OVAL);
            innerBg.setColor(t.accent);
            inner.setBackground(innerBg);

            FrameLayout.LayoutParams innerLp = new FrameLayout.LayoutParams(innerSize, innerSize);
            innerLp.gravity = Gravity.CENTER;
            ring.addView(inner, innerLp);

            ring.setOnClickListener(v -> {
                TickFeedback.tap(v);
                ThemePalette.setIndex(this, idx);
                theme = ThemePalette.current(this);
                applyAccentTheme();
                CountdownWidgetProvider.refreshAll(this);
            });
            row.addView(ring, outerLp);
            accentDots.add(ring);
        }
        return row;
    }

    private void syncAccentDots() {
        int active = ThemePalette.getIndex(this);
        for (int i = 0; i < accentDots.size(); i++) {
            FrameLayout ring = accentDots.get(i);
            ThemePalette.Theme t = ThemePalette.THEMES[i];
            if (i == active) {
                GradientDrawable outerRing = new GradientDrawable();
                outerRing.setShape(GradientDrawable.OVAL);
                outerRing.setColor(Color.TRANSPARENT);
                outerRing.setStroke(Math.max(2, dp(1.5f)), t.accent == Color.parseColor("#F4F4F5") ? Color.WHITE : t.accent);
                ring.setBackground(outerRing);
            } else {
                ring.setBackground(null);
            }
        }
    }

    private TextView buildTzBtn(String text, boolean isIst) {
        TextView btn = new TextView(this);
        btn.setText(text);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        btn.setLetterSpacing(0.08f);
        btn.setPadding(dp(10), dp(5), dp(10), dp(5));
        btn.setOnClickListener(v -> {
            if (useIST == isIst) return;
            TickFeedback.tap(v);
            useIST = isIst;
            prefs.edit().putBoolean(KEY_TZ_IST, useIST).apply();
            syncTzButtons();
            updateDateTime();
        });
        return btn;
    }

    private void syncTzButtons() {
        GradientDrawable active = pillDrawable(theme.accent, theme.accent, 0);
        tzIstBtn.setBackground(useIST ? active : null);
        tzIstBtn.setTextColor(useIST ? AMOLED_BLACK : TEXT_MUTED);
        tzLocalBtn.setBackground(!useIST ? active : null);
        tzLocalBtn.setTextColor(!useIST ? AMOLED_BLACK : TEXT_MUTED);
    }

    private View buildHeroDial() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);

        DisplayMetrics dm = getResources().getDisplayMetrics();
        int contentW = computeContentWidthPx() - dp(36);
        int dialSize = Math.max(dp(208), Math.min(contentW - dp(24), dp(274)));
        float daysSp = Math.max(42f, Math.min(62f, (dialSize / dm.density) * 0.225f));

        FrameLayout dialBox = new FrameLayout(this);
        dialBox.setOnClickListener(v -> {
            TickFeedback.tap(v);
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
        heroDaysLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        heroDaysLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        heroDaysLabel.setLetterSpacing(0.20f);
        center.addView(heroDaysLabel);

        heroDaysView = new TextView(this);
        heroDaysView.setText("00");
        heroDaysView.setTextColor(TEXT_PRIMARY);
        heroDaysView.setTextSize(TypedValue.COMPLEX_UNIT_SP, daysSp);
        heroDaysView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        heroDaysView.setFontFeatureSettings("tnum");
        heroDaysView.setLetterSpacing(-0.04f);
        heroDaysView.setIncludeFontPadding(false);
        center.addView(heroDaysView);

        heroClockView = new TextView(this);
        heroClockView.setText("00 : 00 : 00");
        heroClockView.setTextSize(TypedValue.COMPLEX_UNIT_SP, Math.max(13f, Math.min(16f, daysSp * 0.26f)));
        heroClockView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        heroClockView.setFontFeatureSettings("tnum");
        heroClockView.setLetterSpacing(0.06f);
        heroClockView.setPadding(0, dp(3), 0, 0);
        center.addView(heroClockView);

        heroPctView = new TextView(this);
        heroPctView.setText("0.0000% LEFT");
        heroPctView.setTextColor(TEXT_SECONDARY);
        heroPctView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        heroPctView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL));
        heroPctView.setFontFeatureSettings("tnum");
        heroPctView.setLetterSpacing(0.07f);
        heroPctView.setPadding(0, dp(6), 0, 0);
        center.addView(heroPctView);

        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cLp.gravity = Gravity.CENTER;
        dialBox.addView(center, cLp);

        wrap.addView(dialBox, new LinearLayout.LayoutParams(dialSize, dialSize));

        heroSubMsg = new TextView(this);
        heroSubMsg.setTextColor(TEXT_SECONDARY);
        heroSubMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        heroSubMsg.setGravity(Gravity.CENTER);
        heroSubMsg.setPadding(dp(8), dp(6), dp(8), 0);
        wrap.addView(heroSubMsg);

        // Daily live quote (bigger & bold, tap to fetch a new quote from free API)
        currentQuote = Quotes.getCachedOrDefault(this);
        quoteView = new TextView(this);
        quoteView.setText("\"" + currentQuote + "\"");
        quoteView.setTextColor(Color.parseColor("#E4E4E7"));
        quoteView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        quoteView.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        quoteView.setLineSpacing(dp(3), 1f);
        quoteView.setGravity(Gravity.CENTER);
        quoteView.setPadding(dp(14), dp(12), dp(14), dp(4));
        quoteView.setOnClickListener(v -> {
            TickFeedback.tap(v);
            quoteView.animate().alpha(0.45f).setDuration(140L).start();
            Quotes.fetchLiveQuote(this, true, this::setQuoteAnimated);
        });
        wrap.addView(quoteView);

        Quotes.fetchDailyIfNeeded(this, this::setQuoteAnimated);

        return wrap;
    }

    private void setQuoteAnimated(String nextQuote) {
        if (quoteView == null || nextQuote == null || nextQuote.isEmpty()) return;
        currentQuote = nextQuote;
        quoteView.animate().alpha(0f).setDuration(140L).withEndAction(() -> {
            quoteView.setText("\"" + currentQuote + "\"");
            quoteView.animate().alpha(1f).setDuration(240L).start();
        }).start();
    }

    private View buildQuickActionsRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        // Zen Desk Clock
        LinearLayout zenPill = quickPill(R.drawable.ic_zen, "Zen Clock");
        zenPill.setOnClickListener(v -> {
            TickFeedback.tap(v);
            startActivity(new Intent(this, ZenClockActivity.class));
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = dp(8);
        row.addView(zenPill, lp1);

        // 9:16 Story Card Share
        LinearLayout storyPill = quickPill(R.drawable.ic_copy, "Story Card");
        storyPill.setOnClickListener(v -> {
            TickFeedback.tap(v);
            ShareCardGenerator.shareStoryCard(this);
        });
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp2.rightMargin = dp(8);
        row.addView(storyPill, lp2);

        // Haptic / Tick Sound Toggle
        soundPill = quickPill(R.drawable.ic_volume_off, "Sound");
        soundIcon = (ImageView) soundPill.getChildAt(0);
        soundLabel = (TextView) soundPill.getChildAt(1);
        soundPill.setOnClickListener(v -> {
            boolean next = !TickFeedback.isSoundEnabled(this);
            TickFeedback.setSoundEnabled(this, next);
            syncSoundPill();
            TickFeedback.tap(v);
        });
        row.addView(soundPill, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        syncSoundPill();

        return row;
    }

    private LinearLayout quickPill(int iconRes, String text) {
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(8), dp(10), dp(8), dp(10));
        pill.setBackground(cardDrawable(dp(12), SURFACE, BORDER));

        ImageView iv = new ImageView(this);
        iv.setImageResource(iconRes);
        iv.setColorFilter(TEXT_SECONDARY);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        icLp.rightMargin = dp(5);
        pill.addView(iv, icLp);

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(TEXT_SECONDARY);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setSingleLine(true);
        pill.addView(tv);
        return pill;
    }

    private void syncSoundPill() {
        boolean on = TickFeedback.isSoundEnabled(this);
        soundIcon.setImageResource(on ? R.drawable.ic_volume : R.drawable.ic_volume_off);
        soundIcon.setColorFilter(on ? theme.accent : TEXT_MUTED);
        soundLabel.setText(on ? "Sound On" : "Sound");
        soundLabel.setTextColor(on ? TEXT_PRIMARY : TEXT_SECONDARY);
    }

    private View buildStatRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int[] labels = {R.string.stat_weeks, R.string.stat_weekends, R.string.stat_hours};

        for (int i = 0; i < 3; i++) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(dp(6), dp(13), dp(6), dp(13));
            card.setBackground(cardDrawable(dp(16), SURFACE, BORDER));

            TextView val = new TextView(this);
            val.setText("0");
            val.setTextColor(TEXT_PRIMARY);
            val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            val.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            val.setFontFeatureSettings("tnum");
            val.setSingleLine(true);
            card.addView(val);

            TextView lbl = new TextView(this);
            lbl.setText(labels[i]);
            lbl.setTextColor(TEXT_MUTED);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            lbl.setLetterSpacing(0.14f);
            lbl.setPadding(0, dp(3), 0, 0);
            card.addView(lbl);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 2) lp.rightMargin = dp(8);
            row.addView(card, lp);

            statCards[i] = card;
            statVals[i] = val;
        }
        return row;
    }

    private View buildElapsedCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(cardDrawable(dp(18), SURFACE, BORDER));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText(R.string.label_elapsed);
        title.setTextColor(TEXT_MUTED);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLetterSpacing(0.16f);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        elapsedPctView = new TextView(this);
        elapsedPctView.setText("0.0000%");
        elapsedPctView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        elapsedPctView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        elapsedPctView.setFontFeatureSettings("tnum");
        head.addView(elapsedPctView);
        card.addView(head);

        elapsedDigitsView = new TextView(this);
        elapsedDigitsView.setText("00d 00h 00m 00s");
        elapsedDigitsView.setTextColor(TEXT_PRIMARY);
        elapsedDigitsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19.5f);
        elapsedDigitsView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        elapsedDigitsView.setFontFeatureSettings("tnum");
        elapsedDigitsView.setPadding(0, dp(7), 0, dp(10));
        card.addView(elapsedDigitsView);

        elapsedBar = new MinimalProgressBar(this, theme.accent, TEXT_PRIMARY);
        card.addView(elapsedBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(5)));

        elapsedMsgView = new TextView(this);
        elapsedMsgView.setTextColor(TEXT_SECONDARY);
        elapsedMsgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        elapsedMsgView.setPadding(0, dp(8), 0, 0);
        card.addView(elapsedMsgView);

        return card;
    }

    private View buildMatrixCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(cardDrawable(dp(18), SURFACE, BORDER));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, dp(10));

        TextView title = new TextView(this);
        title.setText("2027 IN DOTS");
        title.setTextColor(TEXT_MUTED);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLetterSpacing(0.16f);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        matrixLegend = new TextView(this);
        matrixLegend.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        head.addView(matrixLegend);
        updateMatrixLegend();
        card.addView(head);

        yearMatrix = new YearMatrixView(this);
        yearMatrix.setAccentColor(theme.accent);
        yearMatrix.setToday(FestivalData.todayIST());
        yearMatrix.setOnDaySelectedListener((date, fest) -> {
            String text = date.format(FEST_HERO_FMT) + (fest != null ? "  ·  " + fest : "");
            matrixCaption.setText(text);
            matrixCaption.setTextColor(fest != null ? AMBER : TEXT_SECONDARY);
        });
        card.addView(yearMatrix, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        matrixCaption = new TextView(this);
        matrixCaption.setText("Tap any dot to inspect its date & festival");
        matrixCaption.setTextColor(TEXT_MUTED);
        matrixCaption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        matrixCaption.setPadding(0, dp(8), 0, 0);
        card.addView(matrixCaption);

        return card;
    }

    private View buildMilestonesCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(cardDrawable(dp(18), SURFACE, BORDER));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, dp(10));

        TextView title = new TextView(this);
        title.setText("MY MILESTONES");
        title.setTextColor(TEXT_MUTED);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setLetterSpacing(0.16f);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        milestoneAddBtn = new TextView(this);
        milestoneAddBtn.setText("+ Add");
        milestoneAddBtn.setTextColor(theme.accent);
        milestoneAddBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        milestoneAddBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        milestoneAddBtn.setPadding(dp(10), dp(4), dp(10), dp(4));
        milestoneAddBtn.setBackground(pillDrawable(AMOLED_BLACK, BORDER_STRONG, 1));
        milestoneAddBtn.setOnClickListener(v -> showAddMilestoneDialog());
        head.addView(milestoneAddBtn);
        card.addView(head);

        milestoneContainer = new LinearLayout(this);
        milestoneContainer.setOrientation(LinearLayout.VERTICAL);
        card.addView(milestoneContainer);
        return card;
    }

    private void showAddMilestoneDialog() {
        final LocalDate[] selectedDate = {LocalDate.now().plusDays(30)};

        LinearLayout sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        sheet.setPadding(pad, dp(20), pad, dp(16));
        sheet.setBackground(cardDrawable(dp(20), SURFACE, BORDER_STRONG));

        TextView heading = new TextView(this);
        heading.setText("New Milestone");
        heading.setTextColor(TEXT_PRIMARY);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        heading.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        sheet.addView(heading);

        TextView sub = new TextView(this);
        sub.setText("Track a birthday, trip, exam, or goal");
        sub.setTextColor(TEXT_MUTED);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setPadding(0, dp(3), 0, dp(14));
        sheet.addView(sub);

        // Sleek AMOLED rounded pill input bar
        final EditText input = new EditText(this);
        input.setHint("Enter milestone name…");
        input.setTextColor(TEXT_PRIMARY);
        input.setHintTextColor(TEXT_MUTED);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        input.setSingleLine(true);
        input.setPadding(dp(16), dp(13), dp(16), dp(13));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setShape(GradientDrawable.RECTANGLE);
        inputBg.setCornerRadius(dp(14));
        inputBg.setColor(Color.parseColor("#13131A"));
        inputBg.setStroke(Math.max(1, dp(1)), theme.accent);
        input.setBackground(inputBg);
        sheet.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Interactive Date Selector Pill
        final TextView datePill = new TextView(this);
        datePill.setText("Date  ·  " + selectedDate[0].format(FEST_HERO_FMT));
        datePill.setTextColor(TEXT_PRIMARY);
        datePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        datePill.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL));
        datePill.setPadding(dp(16), dp(13), dp(16), dp(13));
        datePill.setBackground(cardDrawable(dp(14), SURFACE_ALT, BORDER_STRONG));
        LinearLayout.LayoutParams dpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dpLp.topMargin = dp(10);
        sheet.addView(datePill, dpLp);

        datePill.setOnClickListener(v -> {
            TickFeedback.tap(v);
            LocalDate cur = selectedDate[0];
            new DatePickerDialog(this, android.R.style.Theme_DeviceDefault_Dialog_Alert,
                    (picker, y, m, day) -> {
                        selectedDate[0] = LocalDate.of(y, m + 1, day);
                        datePill.setText("Date  ·  " + selectedDate[0].format(FEST_HERO_FMT));
                    },
                    cur.getYear(), cur.getMonthValue() - 1, cur.getDayOfMonth()).show();
        });

        // Action Buttons Row
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brLp.topMargin = dp(16);
        sheet.addView(btnRow, brLp);

        TextView cancelBtn = new TextView(this);
        cancelBtn.setText("Cancel");
        cancelBtn.setTextColor(TEXT_SECONDARY);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        cancelBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(0, dp(12), 0, dp(12));
        cancelBtn.setBackground(pillDrawable(AMOLED_BLACK, BORDER_STRONG, 1));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cLp.rightMargin = dp(8);
        btnRow.addView(cancelBtn, cLp);

        TextView saveBtn = new TextView(this);
        saveBtn.setText("Save");
        saveBtn.setTextColor(AMOLED_BLACK);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        saveBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setPadding(0, dp(12), 0, dp(12));
        saveBtn.setBackground(pillDrawable(theme.accent, theme.accent, 0));
        btnRow.addView(saveBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setView(sheet)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        saveBtn.setOnClickListener(v -> {
            String title = input.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(this, "Enter a milestone name", Toast.LENGTH_SHORT).show();
                return;
            }
            TickFeedback.tap(v);
            MilestoneStore.add(this, title, selectedDate[0]);
            renderMilestones();
            dialog.dismiss();
            Toast.makeText(this, "Milestone added", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void showDeleteMilestoneDialog(MilestoneStore.Milestone m, long diff) {
        LinearLayout sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        sheet.setPadding(pad, dp(20), pad, dp(16));
        sheet.setBackground(cardDrawable(dp(20), SURFACE, BORDER_STRONG));

        TextView label = new TextView(this);
        label.setText("MILESTONE");
        label.setTextColor(TEXT_MUTED);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setLetterSpacing(0.18f);
        sheet.addView(label);

        TextView title = new TextView(this);
        title.setText(m.title);
        title.setTextColor(TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        title.setPadding(0, dp(4), 0, dp(4));
        sheet.addView(title);

        String status = diff == 0 ? "Today" : (diff > 0 ? diff + " days left" : Math.abs(diff) + " days ago");
        TextView info = new TextView(this);
        info.setText(m.date.format(FEST_HERO_FMT) + "  ·  " + status);
        info.setTextColor(TEXT_SECONDARY);
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        info.setPadding(dp(14), dp(10), dp(14), dp(10));
        info.setBackground(cardDrawable(dp(12), SURFACE_ALT, BORDER));
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        iLp.topMargin = dp(10);
        sheet.addView(info, iLp);

        TextView prompt = new TextView(this);
        prompt.setText("Remove this milestone from your list?");
        prompt.setTextColor(TEXT_MUTED);
        prompt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        prompt.setPadding(0, dp(12), 0, dp(16));
        sheet.addView(prompt);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView keepBtn = new TextView(this);
        keepBtn.setText("Keep");
        keepBtn.setTextColor(TEXT_SECONDARY);
        keepBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        keepBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        keepBtn.setGravity(Gravity.CENTER);
        keepBtn.setPadding(0, dp(12), 0, dp(12));
        keepBtn.setBackground(pillDrawable(AMOLED_BLACK, BORDER_STRONG, 1));
        LinearLayout.LayoutParams kLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        kLp.rightMargin = dp(8);
        btnRow.addView(keepBtn, kLp);

        int danger = Color.parseColor("#FB7185");
        TextView delBtn = new TextView(this);
        delBtn.setText("Delete");
        delBtn.setTextColor(AMOLED_BLACK);
        delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        delBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        delBtn.setGravity(Gravity.CENTER);
        delBtn.setPadding(0, dp(12), 0, dp(12));
        delBtn.setBackground(pillDrawable(danger, danger, 0));
        btnRow.addView(delBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sheet.addView(btnRow);

        final AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setView(sheet)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        keepBtn.setOnClickListener(v -> dialog.dismiss());
        delBtn.setOnClickListener(v -> {
            TickFeedback.tap(v);
            MilestoneStore.remove(this, m.id);
            renderMilestones();
            dialog.dismiss();
            Toast.makeText(this, "Milestone deleted", Toast.LENGTH_SHORT).show();
        });
        dialog.show();
    }

    private void renderMilestones() {
        milestoneContainer.removeAllViews();
        List<MilestoneStore.Milestone> items = MilestoneStore.load(this);
        if (items.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Add a personal countdown like a birthday, trip, or exam.");
            empty.setTextColor(TEXT_MUTED);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            milestoneContainer.addView(empty);
            return;
        }

        LocalDate today = LocalDate.now();
        for (int i = 0; i < items.size(); i++) {
            final MilestoneStore.Milestone m = items.get(i);
            long diff = ChronoUnit.DAYS.between(today, m.date);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            row.setBackground(cardDrawable(dp(10), SURFACE_ALT, BORDER));
            row.setOnClickListener(v -> showDeleteMilestoneDialog(m, diff));

            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);

            TextView name = new TextView(this);
            name.setText(m.title);
            name.setTextColor(TEXT_PRIMARY);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            left.addView(name);

            TextView dt = new TextView(this);
            dt.setText(m.date.format(FEST_ROW_FMT));
            dt.setTextColor(TEXT_MUTED);
            dt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            left.addView(dt);
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView badge = new TextView(this);
            if (diff == 0) {
                badge.setText("TODAY");
                badge.setTextColor(AMBER);
            } else if (diff > 0) {
                badge.setText(diff + "d left");
                badge.setTextColor(theme.accent);
            } else {
                badge.setText(Math.abs(diff) + "d ago");
                badge.setTextColor(TEXT_MUTED);
            }
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            badge.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            row.addView(badge);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < items.size() - 1) lp.bottomMargin = dp(6);
            milestoneContainer.addView(row, lp);
        }
    }

    private View buildFestivalCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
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
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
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

        notifToggleRow = new LinearLayout(this);
        notifToggleRow.setOrientation(LinearLayout.HORIZONTAL);
        notifToggleRow.setGravity(Gravity.CENTER_VERTICAL);
        notifToggleRow.setPadding(dp(12), dp(10), dp(12), dp(10));
        notifToggleRow.setBackground(cardDrawable(dp(11), SURFACE_ALT, BORDER));

        notifRowIcon = new ImageView(this);
        notifRowIcon.setImageResource(R.drawable.ic_bell_off);
        LinearLayout.LayoutParams nIcLp = new LinearLayout.LayoutParams(dp(15), dp(15));
        nIcLp.rightMargin = dp(9);
        notifToggleRow.addView(notifRowIcon, nIcLp);

        LinearLayout nTextCol = new LinearLayout(this);
        nTextCol.setOrientation(LinearLayout.VERTICAL);
        notifRowTitle = new TextView(this);
        notifRowTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        notifRowTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        nTextCol.addView(notifRowTitle);
        notifRowSub = new TextView(this);
        notifRowSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        notifRowSub.setTextColor(TEXT_MUTED);
        notifRowSub.setPadding(0, dp(1), 0, 0);
        nTextCol.addView(notifRowSub);
        notifToggleRow.addView(nTextCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        notifRowPill = new TextView(this);
        notifRowPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        notifRowPill.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        notifRowPill.setPadding(dp(10), dp(4), dp(10), dp(4));
        notifToggleRow.addView(notifRowPill);

        LinearLayout.LayoutParams ntLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ntLp.topMargin = dp(9);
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

        LinearLayout leftActions = new LinearLayout(this);
        leftActions.setOrientation(LinearLayout.HORIZONTAL);
        leftActions.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout updateLink = smallFooterAction(R.drawable.ic_download, R.string.footer_update);
        updateLink.setOnClickListener(v -> {
            TickFeedback.tap(v);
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

        // Static "Built by ProFessor" — no underline, not clickable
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

    private void updateMatrixLegend() {
        if (matrixLegend == null) return;
        String text = "● Today   ● Festival";
        SpannableString ss = new SpannableString(text);
        ss.setSpan(new ForegroundColorSpan(TEXT_MUTED), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(theme.accent), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int festDot = text.lastIndexOf('●');
        if (festDot >= 0) {
            ss.setSpan(new ForegroundColorSpan(AMBER), festDot, festDot + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        matrixLegend.setText(ss);
    }

    private void applyAccentTheme() {
        syncAccentDots();
        syncTzButtons();
        syncSoundPill();
        syncNotificationUI();
        updateMatrixLegend();
        yearRing.setAccentColors(theme.accent, theme.accentSoft);
        heroClockView.setTextColor(theme.accentSoft);
        elapsedPctView.setTextColor(theme.accent);
        elapsedBar.setColors(theme.accent, TEXT_PRIMARY);
        yearMatrix.setAccentColor(theme.accent);
        if (milestoneAddBtn != null) {
            milestoneAddBtn.setTextColor(theme.accent);
        }
        updateCountdown();
        renderFestivals();
        renderMilestones();
    }

    private void performRefresh() {
        TickFeedback.tap(refreshIcon);
        refreshSpinDeg += 360f;
        refreshIcon.animate()
                .rotation(refreshSpinDeg)
                .setDuration(580L)
                .setInterpolator(new OvershootInterpolator(1.1f))
                .start();

        lastValues.clear();
        lastFestivalDate = null;
        updateAll();
        renderMilestones();
        yearRing.replaySweep();
        elapsedBar.replay();
        CountdownWidgetProvider.refreshAll(this);

        for (int i = 0; i < statCards.length; i++) {
            View c = statCards[i];
            c.setScaleX(0.95f);
            c.setScaleY(0.95f);
            c.setAlpha(0.65f);
            c.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(300L)
                    .setStartDelay(i * 40L).setInterpolator(new DecelerateInterpolator(2f)).start();
        }
        Toast.makeText(this, R.string.toast_refreshed, Toast.LENGTH_SHORT).show();
    }

    private void playEntrance() {
        DecelerateInterpolator ease = new DecelerateInterpolator(2.3f);
        for (int i = 0; i < entranceViews.size(); i++) {
            View v = entranceViews.get(i);
            v.setAlpha(0f);
            v.setTranslationY(dp(16));
            v.animate().alpha(1f).translationY(0f).setDuration(520L)
                    .setStartDelay(i * 38L).setInterpolator(ease).start();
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
        if (lastMinute != -1 && lastMinute != now.getMinute()) {
            TickFeedback.subtleTick(this);
        }
        lastMinute = now.getMinute();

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

            heroClockView.setTextColor(theme.accentSoft);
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
            yearMatrix.setToday(todayIST);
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
        tv.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260L)
                .setInterpolator(new DecelerateInterpolator(2.2f)).start();
    }

    private void renderFestivals() {
        List<FestivalData.UpcomingFestival> upcoming = FestivalData.getUpcoming(FestivalData.todayIST());
        festivalHero.removeAllViews();
        upcomingList.removeAllViews();

        if (upcoming.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.no_upcoming_title);
            empty.setTextColor(TEXT_PRIMARY);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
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
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        name.setLetterSpacing(-0.02f);
        info.addView(name);

        TextView date = new TextView(this);
        date.setText(next.festival.date.format(FEST_HERO_FMT));
        date.setTextColor(TEXT_SECONDARY);
        date.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        date.setPadding(0, dp(3), 0, 0);
        info.addView(date);

        if (next.festival.region != null) {
            TextView reg = new TextView(this);
            reg.setText(next.festival.region);
            reg.setTextColor(TEXT_MUTED);
            reg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            reg.setPadding(0, dp(2), 0, 0);
            info.addView(reg);
        }
        if (next.festival.tentative) {
            TextView tent = new TextView(this);
            tent.setText(R.string.tentative_note);
            tent.setTextColor(AMBER);
            tent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            tent.setPadding(0, dp(3), 0, 0);
            info.addView(tent);
        }
        festivalHero.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        boolean isToday = next.diffDays == 0;
        TextView badge = new TextView(this);
        badge.setText(isToday ? "TODAY" : next.diffDays + "D LEFT");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        badge.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        badge.setTextColor(isToday ? AMBER : GREEN);
        badge.setPadding(dp(10), dp(5), dp(10), dp(5));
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
            row.setPadding(dp(12), dp(9), dp(12), dp(9));
            row.setBackground(cardDrawable(dp(10), SURFACE_ALT, BORDER));

            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);

            TextView rName = new TextView(this);
            rName.setText(item.festival.name);
            rName.setTextColor(TEXT_PRIMARY);
            rName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            rName.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            left.addView(rName);

            if (item.festival.region != null) {
                TextView rReg = new TextView(this);
                rReg.setText(item.festival.region);
                rReg.setTextColor(TEXT_MUTED);
                rReg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
                left.addView(rReg);
            }
            if (item.festival.tentative) {
                TextView rTent = new TextView(this);
                rTent.setText(R.string.tentative_note);
                rTent.setTextColor(AMBER);
                rTent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
                left.addView(rTent);
            }
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView rDate = new TextView(this);
            rDate.setText(item.festival.date.format(FEST_ROW_FMT));
            rDate.setTextColor(TEXT_MUTED);
            rDate.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dLp.rightMargin = dp(9);
            row.addView(rDate, dLp);

            TextView rDays = new TextView(this);
            rDays.setText(item.diffDays == 0 ? "TODAY" : item.diffDays + "d");
            rDays.setTextColor(theme.accent);
            rDays.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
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
        TickFeedback.tap(notifToggleRow);
        if (FestivalNotifier.isEnabled(this)) {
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
            bellHeaderIcon.setColorFilter(on ? theme.accent : TEXT_MUTED);
        }
        if (notifRowIcon != null) {
            notifRowIcon.setImageResource(on ? R.drawable.ic_bell : R.drawable.ic_bell_off);
            notifRowIcon.setColorFilter(on ? theme.accent : TEXT_MUTED);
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
                    on ? theme.accent : AMOLED_BLACK,
                    on ? theme.accent : BORDER_STRONG,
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
        CountdownWidgetProvider.refreshAll(this);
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

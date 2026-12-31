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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Countdown 2028 — Modern Minimalist Edition (v2.2.0).
 * Supports both True #000000 AMOLED Dark Mode and crisp Light Mode,
 * live gradient header, free Quotes API, uniform stat cards, and zero dependencies.
 */
public final class MainActivity extends Activity {
    private static final String PREFS = "countdown_2028_amoled";
    private static final String KEY_TZ_IST = "tz_ist";
    private static final String KEY_DARK = "dark_mode";
    private static final int REQ_POST_NOTIF = 1028;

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

    // Dynamic Theme Colors (AMOLED Dark <-> Light)
    private boolean darkMode = true;
    private int cBg, cSurface, cSurfaceAlt, cBorder, cBorderStrong;
    private int cTextPrimary, cTextSecondary, cTextMuted, cQuoteText;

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

    // Layout references for live theming
    private FrameLayout rootLayout;
    private ScrollView scrollLayout;
    private FrameLayout centerWrap;
    private LinearLayout contentColumn;

    // Header
    private TextView liveText;
    private View liveDot;
    private TextView headlineTitle;
    private ObjectAnimator livePulseAnim;
    private FrameLayout themeBtn;
    private ImageView themeIcon;
    private FrameLayout refreshBtn;
    private ImageView refreshIcon;
    private FrameLayout bellBtn;
    private ImageView bellHeaderIcon;
    private FrameLayout shareBtn;
    private ImageView shareIcon;

    // Clock & Accent
    private LinearLayout clockStrip;
    private TextView currentDateView;
    private TextView currentTimeView;
    private LinearLayout tzWrap;
    private TextView tzIstBtn;
    private TextView tzLocalBtn;
    private TextView accentLabel;

    // Dial & Quote
    private YearRingView yearRing;
    private TextView heroDaysView;
    private TextView heroDaysLabel;
    private TextView heroClockView;
    private TextView heroPctView;
    private TextView heroSubMsg;
    private TextView quoteView;

    // Quick Actions
    private LinearLayout zenPill, storyPill, soundPill;
    private ImageView zenIcon, storyIcon, soundIcon;
    private TextView zenLabel, storyLabel, soundLabel;

    // Stats Boxes
    private final LinearLayout[] statCards = new LinearLayout[3];
    private final TextView[] statVals = new TextView[3];
    private final TextView[] statLbls = new TextView[3];

    // Elapsed Card
    private LinearLayout elapsedCard;
    private TextView elapsedTitle;
    private TextView elapsedPctView;
    private TextView elapsedDigitsView;
    private MinimalProgressBar elapsedBar;
    private TextView elapsedMsgView;

    // Matrix Card
    private LinearLayout matrixCard;
    private TextView matrixTitle;
    private YearMatrixView yearMatrix;
    private TextView matrixLegend;
    private LinearLayout matrixInfoBox;
    private TextView matrixInfoDate;
    private TextView matrixInfoBadge;
    private TextView matrixCaption;

    // Milestones Card
    private LinearLayout milestonesCard;
    private TextView milestonesTitle;
    private LinearLayout milestoneContainer;
    private TextView milestoneAddBtn;

    // Festival Card
    private LinearLayout festivalCard;
    private TextView festivalTitle;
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

    // Footer
    private ImageView updateIcon, githubIcon;
    private TextView updateLabel, githubLabel, footerDot, footerCredit;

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
        darkMode = prefs.getBoolean(KEY_DARK, true);
        theme = ThemePalette.current(this);

        resolveThemeColors();
        configureWindow();
        buildUI();
        applyTheme();
        updateAll();
        renderMilestones();
        playEntrance();
        AppUpdater.checkForUpdate(this, false);
    }

    private void resolveThemeColors() {
        if (darkMode) {
            cBg = Color.BLACK;
            cSurface = Color.parseColor("#0B0B0F");
            cSurfaceAlt = Color.parseColor("#111117");
            cBorder = Color.parseColor("#1D1D24");
            cBorderStrong = Color.parseColor("#2A2A34");
            cTextPrimary = Color.WHITE;
            cTextSecondary = Color.parseColor("#A1A1AA");
            cTextMuted = Color.parseColor("#5C5C66");
            cQuoteText = Color.parseColor("#F4F4F5");
        } else {
            cBg = Color.parseColor("#F5F7FB");
            cSurface = Color.WHITE;
            cSurfaceAlt = Color.parseColor("#F1F5F9");
            cBorder = Color.parseColor("#E2E8F0");
            cBorderStrong = Color.parseColor("#CBD5E1");
            cTextPrimary = Color.parseColor("#0F172A");
            cTextSecondary = Color.parseColor("#475569");
            cTextMuted = Color.parseColor("#64748B");
            cQuoteText = Color.parseColor("#0F172A");
        }
    }

    private void configureWindow() {
        Window w = getWindow();
        w.setStatusBarColor(cBg);
        w.setNavigationBarColor(cBg);
        w.getDecorView().setBackgroundColor(cBg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            w.setDecorFitsSystemWindows(false);
        } else {
            w.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
        updateSystemBarIcons();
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

    private int computeContentWidthPx() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        return Math.min(dm.widthPixels, dp(600));
    }

    private void buildUI() {
        rootLayout = new FrameLayout(this);
        scrollLayout = new ScrollView(this);
        scrollLayout.setVerticalScrollBarEnabled(false);
        scrollLayout.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        scrollLayout.setClipToPadding(false);

        centerWrap = new FrameLayout(this);
        contentColumn = new LinearLayout(this);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        int side = dp(18);
        contentColumn.setPadding(side, dp(22), side, dp(34));

        FrameLayout.LayoutParams colLp = new FrameLayout.LayoutParams(
                computeContentWidthPx(), ViewGroup.LayoutParams.WRAP_CONTENT);
        colLp.gravity = Gravity.CENTER_HORIZONTAL;
        centerWrap.addView(contentColumn, colLp);

        rootLayout.setOnApplyWindowInsetsListener((v, insets) -> {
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
        addBlock(buildHeroDial(), dp(14));
        addBlock(buildQuickActionsRow(), dp(14));
        addBlock(buildStatRow(), dp(14));
        addBlock(buildElapsedCard(), dp(14));
        addBlock(buildMatrixCard(), dp(14));
        addBlock(buildMilestonesCard(), dp(14));
        addBlock(buildFestivalCard(), dp(18));
        addBlock(buildFooter(), 0);

        scrollLayout.addView(centerWrap, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        rootLayout.addView(scrollLayout, matchParent());

        confettiOverlay = new ConfettiOverlayView(this);
        rootLayout.addView(confettiOverlay, matchParent());

        setContentView(rootLayout);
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

        liveText = new TextView(this);
        liveText.setText(R.string.eyebrow_live);
        liveText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        liveText.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        liveText.setLetterSpacing(0.18f);
        liveRow.addView(liveText);
        titleCol.addView(liveRow);

        headlineTitle = new TextView(this);
        headlineTitle.setText(R.string.title_brand);
        headlineTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19.5f);
        headlineTitle.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        headlineTitle.setLetterSpacing(-0.03f);
        headlineTitle.setSingleLine(true);
        headlineTitle.setPadding(0, dp(2), dp(6), 0);
        headlineTitle.post(this::applyHeadlineGradient);
        titleCol.addView(headlineTitle);

        bar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Theme Toggle (Dark AMOLED / Light White)
        themeBtn = iconCircleButton(darkMode ? R.drawable.ic_moon : R.drawable.ic_sun, "Toggle theme");
        themeIcon = (ImageView) themeBtn.getChildAt(0);
        themeBtn.setOnClickListener(v -> {
            TickFeedback.tap(v);
            darkMode = !darkMode;
            prefs.edit().putBoolean(KEY_DARK, darkMode).apply();
            resolveThemeColors();
            configureWindow();
            applyTheme();
        });
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        tLp.rightMargin = dp(5);
        bar.addView(themeBtn, tLp);

        // Refresh
        refreshBtn = iconCircleButton(R.drawable.ic_refresh, "Refresh");
        refreshIcon = (ImageView) refreshBtn.getChildAt(0);
        refreshBtn.setOnClickListener(v -> performRefresh());
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        rLp.rightMargin = dp(5);
        bar.addView(refreshBtn, rLp);

        // Bell Notifications
        bellBtn = iconCircleButton(R.drawable.ic_bell_off, "Festival alerts");
        bellHeaderIcon = (ImageView) bellBtn.getChildAt(0);
        bellBtn.setOnClickListener(v -> toggleNotifications());
        bellBtn.setOnLongClickListener(v -> {
            sendTestNotif();
            return true;
        });
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(34), dp(34));
        bLp.rightMargin = dp(5);
        bar.addView(bellBtn, bLp);

        // Share
        shareBtn = iconCircleButton(R.drawable.ic_copy, "Share");
        shareIcon = (ImageView) shareBtn.getChildAt(0);
        shareBtn.setOnClickListener(v -> copySummary());
        shareBtn.setOnLongClickListener(v -> {
            ShareCardGenerator.shareStoryCard(this);
            return true;
        });
        bar.addView(shareBtn, new LinearLayout.LayoutParams(dp(34), dp(34)));

        return bar;
    }

    private void applyHeadlineGradient() {
        int w = headlineTitle.getWidth();
        if (w <= 0) return;
        int endCol = theme.accent == Color.parseColor("#F4F4F5") && !darkMode
                ? Color.parseColor("#334155") : theme.accent;
        Shader shader = new LinearGradient(0, 0, w, 0, cTextPrimary, endCol, Shader.TileMode.CLAMP);
        headlineTitle.getPaint().setShader(shader);
        headlineTitle.invalidate();
    }

    private FrameLayout iconCircleButton(int iconRes, String desc) {
        FrameLayout wrap = new FrameLayout(this);
        wrap.setContentDescription(desc);
        ImageView iv = new ImageView(this);
        iv.setImageResource(iconRes);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(16), dp(16));
        lp.gravity = Gravity.CENTER;
        wrap.addView(iv, lp);
        return wrap;
    }

    private View buildClockStrip() {
        clockStrip = new LinearLayout(this);
        clockStrip.setOrientation(LinearLayout.HORIZONTAL);
        clockStrip.setGravity(Gravity.CENTER_VERTICAL);
        clockStrip.setPadding(dp(15), dp(12), dp(11), dp(12));

        LinearLayout dateCol = new LinearLayout(this);
        dateCol.setOrientation(LinearLayout.VERTICAL);

        currentDateView = new TextView(this);
        currentDateView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        currentDateView.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        currentDateView.setSingleLine(true);
        currentDateView.setEllipsize(TextUtils.TruncateAt.END);
        dateCol.addView(currentDateView);

        currentTimeView = new TextView(this);
        currentTimeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        currentTimeView.setTypeface(Typeface.MONOSPACE);
        currentTimeView.setFontFeatureSettings("tnum");
        currentTimeView.setPadding(0, dp(2), 0, 0);
        dateCol.addView(currentTimeView);

        clockStrip.addView(dateCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        tzWrap = new LinearLayout(this);
        tzWrap.setOrientation(LinearLayout.HORIZONTAL);
        tzWrap.setPadding(dp(3), dp(3), dp(3), dp(3));

        tzIstBtn = buildTzBtn(getString(R.string.tz_ist), true);
        tzLocalBtn = buildTzBtn(getString(R.string.tz_local), false);
        tzWrap.addView(tzIstBtn);
        tzWrap.addView(tzLocalBtn);
        clockStrip.addView(tzWrap);

        return clockStrip;
    }

    private View buildAccentPickerRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(2), dp(4), dp(2));

        accentLabel = new TextView(this);
        accentLabel.setText("ACCENT");
        accentLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        accentLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        accentLabel.setLetterSpacing(0.16f);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lblLp.rightMargin = dp(10);
        row.addView(accentLabel, lblLp);

        accentDots.clear();
        for (int i = 0; i < ThemePalette.THEMES.length; i++) {
            final int idx = i;
            ThemePalette.Theme t = ThemePalette.THEMES[i];
            FrameLayout ring = new FrameLayout(this);
            LinearLayout.LayoutParams outerLp = new LinearLayout.LayoutParams(dp(26), dp(26));
            outerLp.rightMargin = dp(6);
            ring.setContentDescription(t.name + " accent");

            View inner = new View(this);
            GradientDrawable innerBg = new GradientDrawable();
            innerBg.setShape(GradientDrawable.OVAL);
            innerBg.setColor(t.accent);
            if (t.accent == Color.parseColor("#F4F4F5")) {
                innerBg.setStroke(dp(1), Color.parseColor("#94A3B8"));
            }
            inner.setBackground(innerBg);

            FrameLayout.LayoutParams innerLp = new FrameLayout.LayoutParams(dp(16), dp(16));
            innerLp.gravity = Gravity.CENTER;
            ring.addView(inner, innerLp);

            ring.setOnClickListener(v -> {
                TickFeedback.tap(v);
                ThemePalette.setIndex(this, idx);
                theme = ThemePalette.current(this);
                applyTheme();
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
                int strokeCol = (t.accent == Color.parseColor("#F4F4F5"))
                        ? (darkMode ? Color.WHITE : Color.parseColor("#0F172A"))
                        : t.accent;
                outerRing.setStroke(Math.max(2, dp(1.5f)), strokeCol);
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

    private int activeAccentForText() {
        if (!darkMode && theme.accent == Color.parseColor("#F4F4F5")) {
            return Color.parseColor("#0F172A");
        }
        if (!darkMode && theme.accent == Color.parseColor("#FBBF24")) {
            return Color.parseColor("#B45309");
        }
        return theme.accent;
    }

    private int activeAccentSoft() {
        if (!darkMode) {
            return activeAccentForText();
        }
        return theme.accentSoft;
    }

    private void syncTzButtons() {
        int bgCol = activeAccentForText();
        GradientDrawable active = pillDrawable(bgCol, bgCol, 0);
        int activeText = (Color.luminance(bgCol) > 0.5) ? Color.BLACK : Color.WHITE;
        tzIstBtn.setBackground(useIST ? active : null);
        tzIstBtn.setTextColor(useIST ? activeText : cTextMuted);
        tzLocalBtn.setBackground(!useIST ? active : null);
        tzLocalBtn.setTextColor(!useIST ? activeText : cTextMuted);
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
        heroDaysLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        heroDaysLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        heroDaysLabel.setLetterSpacing(0.20f);
        center.addView(heroDaysLabel);

        heroDaysView = new TextView(this);
        heroDaysView.setText("00");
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
        heroSubMsg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        heroSubMsg.setGravity(Gravity.CENTER);
        heroSubMsg.setPadding(dp(8), dp(6), dp(8), 0);
        wrap.addView(heroSubMsg);

        // Daily live quote (bigger & bold, works cleanly in both Dark & Light themes)
        currentQuote = Quotes.getCachedOrDefault(this);
        quoteView = new TextView(this);
        quoteView.setText("\"" + currentQuote + "\"");
        quoteView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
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

        zenPill = quickPill(R.drawable.ic_zen, "Zen Clock");
        zenIcon = (ImageView) zenPill.getChildAt(0);
        zenLabel = (TextView) zenPill.getChildAt(1);
        zenPill.setOnClickListener(v -> {
            TickFeedback.tap(v);
            startActivity(new Intent(this, ZenClockActivity.class));
        });
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        lp1.rightMargin = dp(8);
        row.addView(zenPill, lp1);

        storyPill = quickPill(R.drawable.ic_copy, "Story Card");
        storyIcon = (ImageView) storyPill.getChildAt(0);
        storyLabel = (TextView) storyPill.getChildAt(1);
        storyPill.setOnClickListener(v -> {
            TickFeedback.tap(v);
            ShareCardGenerator.shareStoryCard(this);
        });
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, dp(42), 1f);
        lp2.rightMargin = dp(8);
        row.addView(storyPill, lp2);

        soundPill = quickPill(R.drawable.ic_volume_off, "Sound");
        soundIcon = (ImageView) soundPill.getChildAt(0);
        soundLabel = (TextView) soundPill.getChildAt(1);
        soundPill.setOnClickListener(v -> {
            boolean next = !TickFeedback.isSoundEnabled(this);
            TickFeedback.setSoundEnabled(this, next);
            syncSoundPill();
            TickFeedback.tap(v);
        });
        row.addView(soundPill, new LinearLayout.LayoutParams(0, dp(42), 1f));
        return row;
    }

    private LinearLayout quickPill(int iconRes, String text) {
        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(8), dp(8), dp(8), dp(8));

        ImageView iv = new ImageView(this);
        iv.setImageResource(iconRes);
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        icLp.rightMargin = dp(5);
        pill.addView(iv, icLp);

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tv.setSingleLine(true);
        pill.addView(tv);
        return pill;
    }

    private void syncSoundPill() {
        boolean on = TickFeedback.isSoundEnabled(this);
        soundIcon.setImageResource(on ? R.drawable.ic_volume : R.drawable.ic_volume_off);
        soundIcon.setColorFilter(on ? activeAccentForText() : cTextMuted);
        soundLabel.setText(on ? "Sound On" : "Sound");
        soundLabel.setTextColor(on ? cTextPrimary : cTextSecondary);
    }

    private View buildStatRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int[] labels = {R.string.stat_weeks, R.string.stat_weekends, R.string.stat_hours};

        for (int i = 0; i < 3; i++) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setPadding(dp(8), dp(14), dp(8), dp(14));

            TextView val = new TextView(this);
            val.setText("0");
            val.setGravity(Gravity.CENTER);
            val.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            val.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
            val.setFontFeatureSettings("tnum");
            val.setSingleLine(true);
            val.setIncludeFontPadding(false);
            card.addView(val, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView lbl = new TextView(this);
            lbl.setText(labels[i]);
            lbl.setGravity(Gravity.CENTER);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            lbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            lbl.setLetterSpacing(0.14f);
            lbl.setSingleLine(true);
            lbl.setPadding(0, dp(6), 0, 0);
            card.addView(lbl, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(82), 1f);
            if (i < 2) lp.rightMargin = dp(10);
            row.addView(card, lp);

            statCards[i] = card;
            statVals[i] = val;
            statLbls[i] = lbl;
        }
        return row;
    }

    private View buildElapsedCard() {
        elapsedCard = new LinearLayout(this);
        elapsedCard.setOrientation(LinearLayout.VERTICAL);
        elapsedCard.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        elapsedTitle = new TextView(this);
        elapsedTitle.setText(R.string.label_elapsed);
        elapsedTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        elapsedTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        elapsedTitle.setLetterSpacing(0.16f);
        head.addView(elapsedTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        elapsedPctView = new TextView(this);
        elapsedPctView.setText("0.0000%");
        elapsedPctView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        elapsedPctView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        elapsedPctView.setFontFeatureSettings("tnum");
        head.addView(elapsedPctView);
        elapsedCard.addView(head);

        elapsedDigitsView = new TextView(this);
        elapsedDigitsView.setText("00d 00h 00m 00s");
        elapsedDigitsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19.5f);
        elapsedDigitsView.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        elapsedDigitsView.setFontFeatureSettings("tnum");
        elapsedDigitsView.setPadding(0, dp(7), 0, dp(10));
        elapsedCard.addView(elapsedDigitsView);

        elapsedBar = new MinimalProgressBar(this, theme.accent, Color.WHITE);
        elapsedCard.addView(elapsedBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(5)));

        elapsedMsgView = new TextView(this);
        elapsedMsgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        elapsedMsgView.setPadding(0, dp(8), 0, 0);
        elapsedCard.addView(elapsedMsgView);
        return elapsedCard;
    }

    private View buildMatrixCard() {
        matrixCard = new LinearLayout(this);
        matrixCard.setOrientation(LinearLayout.VERTICAL);
        matrixCard.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, dp(10));

        matrixTitle = new TextView(this);
        matrixTitle.setText("2027 IN DOTS");
        matrixTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        matrixTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        matrixTitle.setLetterSpacing(0.16f);
        head.addView(matrixTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        matrixLegend = new TextView(this);
        matrixLegend.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        head.addView(matrixLegend);
        matrixCard.addView(head);

        yearMatrix = new YearMatrixView(this);
        yearMatrix.setToday(FestivalData.todayIST());
        yearMatrix.setOnDaySelectedListener((date, fest) -> {
            boolean hasFest = fest != null;
            int gold = darkMode ? AMBER : Color.parseColor("#B45309");
            matrixInfoBox.setBackground(cardDrawable(
                    dp(12),
                    hasFest ? (darkMode ? Color.argb(24, 251, 191, 36) : Color.parseColor("#FFFBEB")) : cSurfaceAlt,
                    hasFest ? Color.argb(120, 251, 191, 36) : cBorder));
            matrixInfoDate.setText(date.format(FEST_HERO_FMT));
            matrixInfoDate.setTextColor(cTextPrimary);
            matrixInfoBadge.setText(hasFest ? "FESTIVAL" : "DAY " + date.getDayOfYear() + " / 365");
            matrixInfoBadge.setTextColor(hasFest ? gold : cTextMuted);
            matrixCaption.setText(hasFest ? fest : "No major festival listed on this date");
            matrixCaption.setTextColor(hasFest ? gold : cTextSecondary);
            matrixCaption.setTypeface(Typeface.create("sans-serif", hasFest ? Typeface.BOLD : Typeface.NORMAL));
        });
        matrixCard.addView(yearMatrix, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Sleek bottom festival info box inside the dots card
        matrixInfoBox = new LinearLayout(this);
        matrixInfoBox.setOrientation(LinearLayout.VERTICAL);
        matrixInfoBox.setPadding(dp(13), dp(11), dp(13), dp(11));

        LinearLayout infoTop = new LinearLayout(this);
        infoTop.setOrientation(LinearLayout.HORIZONTAL);
        infoTop.setGravity(Gravity.CENTER_VERTICAL);

        matrixInfoDate = new TextView(this);
        matrixInfoDate.setText("Tap any dot above");
        matrixInfoDate.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        matrixInfoDate.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        infoTop.addView(matrixInfoDate, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        matrixInfoBadge = new TextView(this);
        matrixInfoBadge.setText("2027");
        matrixInfoBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        matrixInfoBadge.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        matrixInfoBadge.setLetterSpacing(0.12f);
        infoTop.addView(matrixInfoBadge);
        matrixInfoBox.addView(infoTop);

        matrixCaption = new TextView(this);
        matrixCaption.setText("Inspect date & all-religion festivals");
        matrixCaption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        matrixCaption.setLineSpacing(dp(2), 1f);
        matrixCaption.setPadding(0, dp(4), 0, 0);
        matrixInfoBox.addView(matrixCaption);

        LinearLayout.LayoutParams ibLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ibLp.topMargin = dp(10);
        matrixCard.addView(matrixInfoBox, ibLp);
        return matrixCard;
    }

    private View buildMilestonesCard() {
        milestonesCard = new LinearLayout(this);
        milestonesCard.setOrientation(LinearLayout.VERTICAL);
        milestonesCard.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, dp(10));

        milestonesTitle = new TextView(this);
        milestonesTitle.setText("MY MILESTONES");
        milestonesTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        milestonesTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        milestonesTitle.setLetterSpacing(0.16f);
        head.addView(milestonesTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        milestoneAddBtn = new TextView(this);
        milestoneAddBtn.setText("+ Add");
        milestoneAddBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        milestoneAddBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        milestoneAddBtn.setPadding(dp(11), dp(5), dp(11), dp(5));
        milestoneAddBtn.setOnClickListener(v -> showAddMilestoneDialog());
        head.addView(milestoneAddBtn);
        milestonesCard.addView(head);

        milestoneContainer = new LinearLayout(this);
        milestoneContainer.setOrientation(LinearLayout.VERTICAL);
        milestonesCard.addView(milestoneContainer);
        return milestonesCard;
    }

    private void showAddMilestoneDialog() {
        final LocalDate[] selectedDate = {LocalDate.now().plusDays(30)};
        int accent = activeAccentForText();

        LinearLayout sheet = new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dp(20), dp(20), dp(20), dp(16));
        sheet.setBackground(cardDrawable(dp(20), cSurface, cBorderStrong));

        TextView heading = new TextView(this);
        heading.setText("New Milestone");
        heading.setTextColor(cTextPrimary);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        heading.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        sheet.addView(heading);

        TextView sub = new TextView(this);
        sub.setText("Track a birthday, trip, exam, or goal");
        sub.setTextColor(cTextMuted);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        sub.setPadding(0, dp(3), 0, dp(14));
        sheet.addView(sub);

        final EditText input = new EditText(this);
        input.setHint("Enter milestone name…");
        input.setTextColor(cTextPrimary);
        input.setHintTextColor(cTextMuted);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        input.setSingleLine(true);
        input.setPadding(dp(16), dp(13), dp(16), dp(13));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setShape(GradientDrawable.RECTANGLE);
        inputBg.setCornerRadius(dp(14));
        inputBg.setColor(cSurfaceAlt);
        inputBg.setStroke(Math.max(1, dp(1.2f)), accent);
        input.setBackground(inputBg);
        sheet.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView datePill = new TextView(this);
        datePill.setText("Date  ·  " + selectedDate[0].format(FEST_HERO_FMT));
        datePill.setTextColor(cTextPrimary);
        datePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        datePill.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL));
        datePill.setPadding(dp(16), dp(13), dp(16), dp(13));
        datePill.setBackground(cardDrawable(dp(14), cSurfaceAlt, cBorderStrong));
        LinearLayout.LayoutParams dpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dpLp.topMargin = dp(10);
        sheet.addView(datePill, dpLp);

        datePill.setOnClickListener(v -> {
            TickFeedback.tap(v);
            LocalDate cur = selectedDate[0];
            int pickerTheme = darkMode
                    ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                    : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
            new DatePickerDialog(this, pickerTheme,
                    (picker, y, m, day) -> {
                        selectedDate[0] = LocalDate.of(y, m + 1, day);
                        datePill.setText("Date  ·  " + selectedDate[0].format(FEST_HERO_FMT));
                    },
                    cur.getYear(), cur.getMonthValue() - 1, cur.getDayOfMonth()).show();
        });

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brLp.topMargin = dp(16);
        sheet.addView(btnRow, brLp);

        TextView cancelBtn = new TextView(this);
        cancelBtn.setText("Cancel");
        cancelBtn.setTextColor(cTextSecondary);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        cancelBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(0, dp(12), 0, dp(12));
        cancelBtn.setBackground(pillDrawable(cBg, cBorderStrong, 1));
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cLp.rightMargin = dp(8);
        btnRow.addView(cancelBtn, cLp);

        TextView saveBtn = new TextView(this);
        saveBtn.setText("Save");
        saveBtn.setTextColor(Color.luminance(accent) > 0.5 ? Color.BLACK : Color.WHITE);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        saveBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setPadding(0, dp(12), 0, dp(12));
        saveBtn.setBackground(pillDrawable(accent, accent, 0));
        btnRow.addView(saveBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final AlertDialog dialog = new AlertDialog.Builder(this,
                darkMode ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setView(sheet).create();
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
        sheet.setPadding(dp(20), dp(20), dp(20), dp(16));
        sheet.setBackground(cardDrawable(dp(20), cSurface, cBorderStrong));

        TextView label = new TextView(this);
        label.setText("MILESTONE");
        label.setTextColor(cTextMuted);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        label.setLetterSpacing(0.18f);
        sheet.addView(label);

        TextView title = new TextView(this);
        title.setText(m.title);
        title.setTextColor(cTextPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        title.setPadding(0, dp(4), 0, dp(4));
        sheet.addView(title);

        String status = diff == 0 ? "Today" : (diff > 0 ? diff + " days left" : Math.abs(diff) + " days ago");
        TextView info = new TextView(this);
        info.setText(m.date.format(FEST_HERO_FMT) + "  ·  " + status);
        info.setTextColor(cTextSecondary);
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        info.setPadding(dp(14), dp(10), dp(14), dp(10));
        info.setBackground(cardDrawable(dp(12), cSurfaceAlt, cBorder));
        LinearLayout.LayoutParams iLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        iLp.topMargin = dp(10);
        sheet.addView(info, iLp);

        TextView prompt = new TextView(this);
        prompt.setText("Remove this milestone from your list?");
        prompt.setTextColor(cTextMuted);
        prompt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        prompt.setPadding(0, dp(12), 0, dp(16));
        sheet.addView(prompt);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView keepBtn = new TextView(this);
        keepBtn.setText("Keep");
        keepBtn.setTextColor(cTextSecondary);
        keepBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        keepBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        keepBtn.setGravity(Gravity.CENTER);
        keepBtn.setPadding(0, dp(12), 0, dp(12));
        keepBtn.setBackground(pillDrawable(cBg, cBorderStrong, 1));
        LinearLayout.LayoutParams kLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        kLp.rightMargin = dp(8);
        btnRow.addView(keepBtn, kLp);

        int danger = Color.parseColor("#E11D48");
        TextView delBtn = new TextView(this);
        delBtn.setText("Delete");
        delBtn.setTextColor(Color.WHITE);
        delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        delBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        delBtn.setGravity(Gravity.CENTER);
        delBtn.setPadding(0, dp(12), 0, dp(12));
        delBtn.setBackground(pillDrawable(danger, danger, 0));
        btnRow.addView(delBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sheet.addView(btnRow);

        final AlertDialog dialog = new AlertDialog.Builder(this,
                darkMode ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setView(sheet).create();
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
            empty.setTextColor(cTextMuted);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            milestoneContainer.addView(empty);
            return;
        }

        LocalDate today = LocalDate.now();
        int accent = activeAccentForText();
        for (int i = 0; i < items.size(); i++) {
            final MilestoneStore.Milestone m = items.get(i);
            long diff = ChronoUnit.DAYS.between(today, m.date);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            row.setBackground(cardDrawable(dp(10), cSurfaceAlt, cBorder));
            row.setOnClickListener(v -> showDeleteMilestoneDialog(m, diff));

            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);

            TextView name = new TextView(this);
            name.setText(m.title);
            name.setTextColor(cTextPrimary);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            left.addView(name);

            TextView dt = new TextView(this);
            dt.setText(m.date.format(FEST_ROW_FMT));
            dt.setTextColor(cTextMuted);
            dt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            left.addView(dt);
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView badge = new TextView(this);
            if (diff == 0) {
                badge.setText("TODAY");
                badge.setTextColor(darkMode ? AMBER : Color.parseColor("#B45309"));
            } else if (diff > 0) {
                badge.setText(diff + "d left");
                badge.setTextColor(accent);
            } else {
                badge.setText(Math.abs(diff) + "d ago");
                badge.setTextColor(cTextMuted);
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
        festivalCard = new LinearLayout(this);
        festivalCard.setOrientation(LinearLayout.VERTICAL);
        festivalCard.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(0, 0, 0, dp(12));

        ImageView spark = new ImageView(this);
        spark.setImageResource(R.drawable.ic_sparkles);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(dp(15), dp(15));
        spLp.rightMargin = dp(7);
        head.addView(spark, spLp);

        festivalTitle = new TextView(this);
        festivalTitle.setText(R.string.label_festivals);
        festivalTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
        festivalTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        festivalTitle.setLetterSpacing(0.16f);
        head.addView(festivalTitle);
        festivalCard.addView(head);

        festivalHero = new LinearLayout(this);
        festivalHero.setOrientation(LinearLayout.HORIZONTAL);
        festivalHero.setGravity(Gravity.CENTER_VERTICAL);
        festivalCard.addView(festivalHero);

        upcomingToggle = new LinearLayout(this);
        upcomingToggle.setOrientation(LinearLayout.HORIZONTAL);
        upcomingToggle.setGravity(Gravity.CENTER_VERTICAL);
        upcomingToggle.setPadding(dp(12), dp(10), dp(12), dp(10));

        upcomingToggleLabel = new TextView(this);
        upcomingToggleLabel.setText(R.string.view_upcoming);
        upcomingToggleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        upcomingToggleLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        upcomingToggle.addView(upcomingToggleLabel, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        upcomingChevron = new ImageView(this);
        upcomingChevron.setImageResource(R.drawable.ic_chevron_down);
        upcomingToggle.addView(upcomingChevron, new LinearLayout.LayoutParams(dp(16), dp(16)));

        LinearLayout.LayoutParams tgLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tgLp.topMargin = dp(12);
        festivalCard.addView(upcomingToggle, tgLp);

        upcomingList = new LinearLayout(this);
        upcomingList.setOrientation(LinearLayout.VERTICAL);
        upcomingList.setVisibility(View.GONE);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.topMargin = dp(8);
        festivalCard.addView(upcomingList, listLp);
        upcomingToggle.setOnClickListener(v -> toggleUpcoming());

        notifToggleRow = new LinearLayout(this);
        notifToggleRow.setOrientation(LinearLayout.HORIZONTAL);
        notifToggleRow.setGravity(Gravity.CENTER_VERTICAL);
        notifToggleRow.setPadding(dp(12), dp(10), dp(12), dp(10));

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
        festivalCard.addView(notifToggleRow, ntLp);

        notifToggleRow.setOnClickListener(v -> toggleNotifications());
        notifToggleRow.setOnLongClickListener(v -> {
            sendTestNotif();
            return true;
        });
        return festivalCard;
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
        updateIcon = (ImageView) updateLink.getChildAt(0);
        updateLabel = (TextView) updateLink.getChildAt(1);
        updateLink.setOnClickListener(v -> {
            TickFeedback.tap(v);
            AppUpdater.checkForUpdate(this, true);
        });
        leftActions.addView(updateLink);

        footerDot = new TextView(this);
        footerDot.setText("·");
        footerDot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        footerDot.setPadding(dp(8), 0, dp(8), 0);
        leftActions.addView(footerDot);

        LinearLayout githubLink = smallFooterAction(R.drawable.ic_github, R.string.footer_github);
        githubIcon = (ImageView) githubLink.getChildAt(0);
        githubLabel = (TextView) githubLink.getChildAt(1);
        githubLink.setOnClickListener(v -> openUrl(getString(R.string.github_url)));
        leftActions.addView(githubLink);

        bar.addView(leftActions, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Static "Built by ProFessor" — no underline, not clickable
        footerCredit = new TextView(this);
        footerCredit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        footerCredit.setClickable(false);
        footerCredit.setFocusable(false);
        bar.addView(footerCredit, new LinearLayout.LayoutParams(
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
        LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(12), dp(12));
        icLp.rightMargin = dp(4);
        item.addView(icon, icLp);

        TextView label = new TextView(this);
        label.setText(labelRes);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        item.addView(label);
        return item;
    }

    private void updateMatrixLegend() {
        if (matrixLegend == null) return;
        String text = "● Today   ● Festival";
        SpannableString ss = new SpannableString(text);
        ss.setSpan(new ForegroundColorSpan(cTextMuted), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(activeAccentForText()), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int festDot = text.lastIndexOf('●');
        if (festDot >= 0) {
            ss.setSpan(new ForegroundColorSpan(AMBER), festDot, festDot + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        matrixLegend.setText(ss);
    }

    private void applyTheme() {
        int accent = activeAccentForText();
        int accentSoft = activeAccentSoft();

        rootLayout.setBackgroundColor(cBg);
        scrollLayout.setBackgroundColor(cBg);
        centerWrap.setBackgroundColor(cBg);

        // Header
        liveText.setTextColor(cTextMuted);
        headlineTitle.post(this::applyHeadlineGradient);
        themeBtn.setBackground(pillDrawable(cSurfaceAlt, cBorderStrong, 1));
        themeIcon.setImageResource(darkMode ? R.drawable.ic_moon : R.drawable.ic_sun);
        themeIcon.setColorFilter(darkMode ? cTextPrimary : Color.parseColor("#D97706"));

        refreshBtn.setBackground(pillDrawable(cSurfaceAlt, cBorderStrong, 1));
        refreshIcon.setColorFilter(cTextPrimary);
        bellBtn.setBackground(pillDrawable(cSurfaceAlt, cBorderStrong, 1));
        shareBtn.setBackground(pillDrawable(cSurfaceAlt, cBorderStrong, 1));
        shareIcon.setColorFilter(cTextPrimary);

        // Clock & Accent
        clockStrip.setBackground(cardDrawable(dp(14), cSurface, cBorder));
        currentDateView.setTextColor(cTextPrimary);
        currentTimeView.setTextColor(cTextSecondary);
        tzWrap.setBackground(pillDrawable(cBg, cBorder, 1));
        accentLabel.setTextColor(cTextMuted);
        syncAccentDots();
        syncTzButtons();

        // Dial & Quote
        yearRing.setDarkMode(darkMode);
        yearRing.setAccentColors(accent, accentSoft);
        heroDaysLabel.setTextColor(cTextMuted);
        heroDaysView.setTextColor(cTextPrimary);
        heroClockView.setTextColor(accentSoft);
        heroPctView.setTextColor(cTextSecondary);
        heroSubMsg.setTextColor(cTextSecondary);
        quoteView.setTextColor(cQuoteText);

        // Quick Actions
        zenPill.setBackground(cardDrawable(dp(12), cSurface, cBorder));
        zenIcon.setColorFilter(cTextSecondary);
        zenLabel.setTextColor(cTextSecondary);
        storyPill.setBackground(cardDrawable(dp(12), cSurface, cBorder));
        storyIcon.setColorFilter(cTextSecondary);
        storyLabel.setTextColor(cTextSecondary);
        soundPill.setBackground(cardDrawable(dp(12), cSurface, cBorder));
        syncSoundPill();

        // Stat Boxes
        for (int i = 0; i < 3; i++) {
            statCards[i].setBackground(cardDrawable(dp(16), cSurface, cBorder));
            statVals[i].setTextColor(cTextPrimary);
            statLbls[i].setTextColor(cTextMuted);
        }

        // Elapsed Card
        elapsedCard.setBackground(cardDrawable(dp(18), cSurface, cBorder));
        elapsedTitle.setTextColor(cTextMuted);
        elapsedPctView.setTextColor(accent);
        elapsedDigitsView.setTextColor(cTextPrimary);
        elapsedBar.setDarkMode(darkMode);
        elapsedBar.setColors(accent, darkMode ? Color.WHITE : accentSoft);
        elapsedMsgView.setTextColor(cTextSecondary);

        // Matrix Card
        matrixCard.setBackground(cardDrawable(dp(18), cSurface, cBorder));
        matrixTitle.setTextColor(cTextMuted);
        yearMatrix.setDarkMode(darkMode);
        yearMatrix.setAccentColor(accent);
        matrixInfoBox.setBackground(cardDrawable(dp(12), cSurfaceAlt, cBorder));
        matrixInfoDate.setTextColor(cTextPrimary);
        matrixInfoBadge.setTextColor(cTextMuted);
        matrixCaption.setTextColor(cTextSecondary);
        updateMatrixLegend();

        // Milestones Card
        milestonesCard.setBackground(cardDrawable(dp(18), cSurface, cBorder));
        milestonesTitle.setTextColor(cTextMuted);
        milestoneAddBtn.setTextColor(accent);
        milestoneAddBtn.setBackground(pillDrawable(cBg, cBorderStrong, 1));

        // Festival Card
        festivalCard.setBackground(cardDrawable(dp(18), cSurface, cBorder));
        festivalTitle.setTextColor(cTextMuted);
        upcomingToggle.setBackground(cardDrawable(dp(11), cSurfaceAlt, cBorder));
        upcomingToggleLabel.setTextColor(cTextSecondary);
        upcomingChevron.setColorFilter(cTextSecondary);
        notifToggleRow.setBackground(cardDrawable(dp(11), cSurfaceAlt, cBorder));
        notifRowSub.setTextColor(cTextMuted);
        syncNotificationUI();

        // Footer
        updateIcon.setColorFilter(cTextSecondary);
        updateLabel.setTextColor(cTextSecondary);
        githubIcon.setColorFilter(cTextSecondary);
        githubLabel.setTextColor(cTextSecondary);
        footerDot.setTextColor(cTextMuted);

        String prefix = "Built by ";
        String author = getString(R.string.author_name);
        SpannableString ss = new SpannableString(prefix + author);
        ss.setSpan(new ForegroundColorSpan(cTextMuted), 0, prefix.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ss.setSpan(new ForegroundColorSpan(cTextSecondary), prefix.length(), ss.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        footerCredit.setText(ss);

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
            heroDaysLabel.setTextColor(darkMode ? AMBER : Color.parseColor("#B45309"));
            animateText("days", heroDaysView, "2028");
            heroDaysView.setTextColor(darkMode ? AMBER : Color.parseColor("#B45309"));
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
            heroDaysLabel.setTextColor(cTextMuted);
            heroDaysView.setTextColor(cTextPrimary);
            animateText("days", heroDaysView, String.format(Locale.US, "%02d", days));

            heroClockView.setTextColor(activeAccentSoft());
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
            empty.setTextColor(cTextPrimary);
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
        name.setTextColor(cTextPrimary);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        name.setLetterSpacing(-0.02f);
        info.addView(name);

        TextView date = new TextView(this);
        date.setText(next.festival.date.format(FEST_HERO_FMT));
        date.setTextColor(cTextSecondary);
        date.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        date.setPadding(0, dp(3), 0, 0);
        info.addView(date);

        if (next.festival.region != null) {
            TextView reg = new TextView(this);
            reg.setText(next.festival.region);
            reg.setTextColor(cTextMuted);
            reg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            reg.setPadding(0, dp(2), 0, 0);
            info.addView(reg);
        }
        if (next.festival.tentative) {
            TextView tent = new TextView(this);
            tent.setText(R.string.tentative_note);
            tent.setTextColor(darkMode ? AMBER : Color.parseColor("#B45309"));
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
        badge.setTextColor(isToday
                ? (darkMode ? AMBER : Color.parseColor("#B45309"))
                : (darkMode ? GREEN : Color.parseColor("#059669")));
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
        int accent = activeAccentForText();
        for (int i = 0; i < limit; i++) {
            FestivalData.UpcomingFestival item = upcoming.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(9), dp(12), dp(9));
            row.setBackground(cardDrawable(dp(10), cSurfaceAlt, cBorder));

            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);

            TextView rName = new TextView(this);
            rName.setText(item.festival.name);
            rName.setTextColor(cTextPrimary);
            rName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            rName.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            left.addView(rName);

            if (item.festival.region != null) {
                TextView rReg = new TextView(this);
                rReg.setText(item.festival.region);
                rReg.setTextColor(cTextMuted);
                rReg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f);
                left.addView(rReg);
            }
            if (item.festival.tentative) {
                TextView rTent = new TextView(this);
                rTent.setText(R.string.tentative_note);
                rTent.setTextColor(darkMode ? AMBER : Color.parseColor("#B45309"));
                rTent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
                left.addView(rTent);
            }
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView rDate = new TextView(this);
            rDate.setText(item.festival.date.format(FEST_ROW_FMT));
            rDate.setTextColor(cTextMuted);
            rDate.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dLp.rightMargin = dp(9);
            row.addView(rDate, dLp);

            TextView rDays = new TextView(this);
            rDays.setText(item.diffDays == 0 ? "TODAY" : item.diffDays + "d");
            rDays.setTextColor(accent);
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
        int accent = activeAccentForText();
        if (bellHeaderIcon != null) {
            bellHeaderIcon.setImageResource(on ? R.drawable.ic_bell : R.drawable.ic_bell_off);
            bellHeaderIcon.setColorFilter(on ? accent : cTextMuted);
        }
        if (notifRowIcon != null) {
            notifRowIcon.setImageResource(on ? R.drawable.ic_bell : R.drawable.ic_bell_off);
            notifRowIcon.setColorFilter(on ? accent : cTextMuted);
        }
        if (notifRowTitle != null) {
            notifRowTitle.setText(on ? R.string.notif_title_on : R.string.notif_title_off);
            notifRowTitle.setTextColor(on ? cTextPrimary : cTextSecondary);
        }
        if (notifRowSub != null) {
            notifRowSub.setText(on ? R.string.notif_sub_on : R.string.notif_sub_off);
        }
        if (notifRowPill != null) {
            notifRowPill.setText(on ? "ON" : "OFF");
            notifRowPill.setTextColor(on
                    ? (Color.luminance(accent) > 0.5 ? Color.BLACK : Color.WHITE)
                    : cTextMuted);
            notifRowPill.setBackground(pillDrawable(
                    on ? accent : cBg,
                    on ? accent : cBorderStrong,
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

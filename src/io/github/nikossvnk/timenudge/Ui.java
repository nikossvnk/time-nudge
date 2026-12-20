package io.github.nikossvnk.timenudge;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.TextView;

/** Small helpers shared by the screens (layouts are built in code). */
final class Ui {
    /** The logo's orange, #FF6128 (also colorAccent in styles.xml): the accent without dynamic colors. */
    static final int LOGO_ORANGE = Color.rgb(255, 97, 40);

    // The palette of the current theme, set by apply() before a screen builds its views.
    // The initial values are the dark look, for code that runs without a screen.
    static int BG = Color.rgb(18, 18, 18);
    static int CARD = Color.rgb(38, 38, 38);
    static int TEXT = Color.rgb(240, 240, 240);
    static int MUTED = Color.rgb(160, 160, 160);
    static int ACCENT = LOGO_ORANGE;
    /** Text on an ACCENT button. */
    static int ON_ACCENT = Color.WHITE;
    /** The countdown pie's background track. */
    static int TRACK = Color.argb(40, 255, 255, 255);
    static boolean light;

    // Status colors: they carry meaning, so they're the same in every theme (see statusText).
    static final int GREEN = Color.rgb(67, 160, 71);
    // The icon ring's segments, yellow to orange to red (assets/icon.svg).
    static final int RING_YELLOW = Color.rgb(255, 189, 32);
    static final int RING_ORANGE = Color.rgb(255, 89, 37);
    static final int RING_RED = Color.rgb(255, 52, 56);
    // Warnings (a bit over, alarm, delete) use the ring's yellow and red too.
    static final int AMBER = RING_YELLOW;
    static final int RED = RING_RED;

    /** Bits of look(): which palette a screen was built with. */
    private static final int LIGHT = 1, DYNAMIC = 2;

    /** The look the settings and the phone ask for now: light or dark, with or without dynamic colors. */
    static int look(Context c) {
        Prefs p = Prefs.load(c);
        boolean dark = p.theme == Prefs.THEME_DARK || (p.theme == Prefs.THEME_SYSTEM
                && (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES);
        boolean dynamic = p.dynamicColors && Build.VERSION.SDK_INT >= 31;
        return (dark ? 0 : LIGHT) | (dynamic ? DYNAMIC : 0);
    }

    /**
     * Sets the screen's theme (dialogs, switches, text fields) and the palette. Call before
     * super.onCreate. Returns the look, for the screen to rebuild itself once it changes.
     */
    static int apply(Activity a) {
        int look = look(a);
        light = (look & LIGHT) != 0;
        boolean dynamic = (look & DYNAMIC) != 0;
        a.setTheme(theme(a, light, dynamic));
        TRACK = light ? Color.argb(40, 0, 0, 0) : Color.argb(40, 255, 255, 255);
        if (dynamic) {
            dynamicPalette(a);
        } else if (light) {
            BG = Color.rgb(247, 247, 247);
            CARD = Color.rgb(230, 230, 230);
            TEXT = Color.rgb(26, 26, 26);
            MUTED = Color.rgb(95, 95, 95);
            ACCENT = LOGO_ORANGE;
            ON_ACCENT = Color.WHITE;
        } else {
            BG = Color.rgb(18, 18, 18);
            CARD = Color.rgb(38, 38, 38);
            TEXT = Color.rgb(240, 240, 240);
            MUTED = Color.rgb(160, 160, 160);
            ACCENT = LOGO_ORANGE;
            ON_ACCENT = Color.WHITE;
        }
        return look;
    }

    /** Material You: the phone's palette, from its wallpaper or chosen colors (Android 12+). */
    private static void dynamicPalette(Context c) {
        if (Build.VERSION.SDK_INT < 31) return;
        if (light) {
            BG = c.getColor(android.R.color.system_neutral1_10);
            CARD = c.getColor(android.R.color.system_neutral2_100);
            TEXT = c.getColor(android.R.color.system_neutral1_900);
            MUTED = c.getColor(android.R.color.system_neutral2_700);
            ACCENT = c.getColor(android.R.color.system_accent1_600);
            ON_ACCENT = c.getColor(android.R.color.system_accent1_0);
        } else {
            BG = c.getColor(android.R.color.system_neutral1_900);
            CARD = c.getColor(android.R.color.system_neutral2_800);
            TEXT = c.getColor(android.R.color.system_neutral1_100);
            MUTED = c.getColor(android.R.color.system_neutral2_300);
            ACCENT = c.getColor(android.R.color.system_accent1_200);
            ON_ACCENT = c.getColor(android.R.color.system_accent1_800);
        }
    }

    /**
     * The styles in res/values*: looked up by name rather than through R, which the tests
     * (compiled without aapt) don't have; they get the plain platform themes.
     */
    private static int theme(Context c, boolean light, boolean dynamic) {
        String name = (dynamic ? "AppThemeDynamic" : "AppTheme") + (light ? "Light" : "Dark");
        int id = c.getResources().getIdentifier(name, "style", c.getPackageName());
        if (id != 0) return id;
        return light ? android.R.style.Theme_Material_Light_NoActionBar : android.R.style.Theme_Material_NoActionBar;
    }

    /** Status and navigation bars in the screen's background, with dark icons on a light one. Call after setContentView. */
    @SuppressWarnings("deprecation")  // the bar colors: ignored from Android 15, where the app draws under the bars
    static void paintBars(Activity a) {
        Window w = a.getWindow();
        w.setStatusBarColor(BG);
        // Before Android 8 the navigation bar's icons are always white: keep it black there.
        w.setNavigationBarColor(light && Build.VERSION.SDK_INT < 26 ? Color.BLACK : BG);
        if (Build.VERSION.SDK_INT >= 30) {
            int bars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            w.getInsetsController().setSystemBarsAppearance(light ? bars : 0, bars);
        } else {
            View d = w.getDecorView();
            int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    | (Build.VERSION.SDK_INT >= 26 ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
            int v = d.getSystemUiVisibility();
            d.setSystemUiVisibility(light ? v | flags : v & ~flags);
        }
    }

    /** A status color for text: the same hue, darker on a light background so it stays readable. */
    static int statusText(int color) {
        return light ? blend(color, Color.BLACK, 0.45f) : color;
    }

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    static TextView text(Context c, String s, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        return t;
    }

    static Button button(Context c, String s, int bg, float sp) {
        Button b = new Button(c);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        b.setTextColor(bg == ACCENT ? ON_ACCENT : bg == CARD ? TEXT : Color.WHITE);
        b.setGravity(Gravity.CENTER);
        GradientDrawable d = new GradientDrawable();
        d.setColor(bg);
        d.setCornerRadius(dp(c, 14));
        b.setBackground(d);
        int p = dp(c, 12);
        b.setPadding(p, p, p, p);
        b.setStateListAnimator(null);
        return b;
    }

    /** The theme's ripple for a tappable row, or (borderless) a round one for an icon button. */
    static Drawable touchFeedback(Context c, boolean borderless) {
        TypedArray a = c.obtainStyledAttributes(new int[]{borderless
                ? android.R.attr.selectableItemBackgroundBorderless : android.R.attr.selectableItemBackground});
        Drawable d = a.getDrawable(0);
        a.recycle();
        return d;
    }

    /**
     * From Android 15 apps are drawn edge to edge: under the status bar, the navigation bar and the
     * keyboard. This pads the screen's root view so nothing hides behind them. Earlier versions keep
     * apps clear of the bars themselves.
     */
    static void keepClearOfSystemBars(View root) {
        if (Build.VERSION.SDK_INT < 35) return;
        final int left = root.getPaddingLeft(), top = root.getPaddingTop();
        final int right = root.getPaddingRight(), bottom = root.getPaddingBottom();
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom);
                return WindowInsets.CONSUMED;
            }
        });
    }

    /** The icon ring's colours: yellow for the first half, turning orange, then red at the end. */
    static int colorFor(float progress) {
        if (progress < 0.5f) return RING_YELLOW;
        if (progress < 0.8f) return blend(RING_YELLOW, RING_ORANGE, (progress - 0.5f) / 0.3f);
        return blend(RING_ORANGE, RING_RED, Math.min(1f, (progress - 0.8f) / 0.2f));
    }

    static int blend(int a, int b, float t) {
        return Color.rgb(
                Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    /** "9:05", or "1:02:03" past an hour. Rounds up so the display hits 0:00 exactly at the end. */
    static String clock(long ms, boolean roundUp) {
        long s = roundUp ? (ms + 999) / 1000 : ms / 1000;
        if (s < 0) s = 0;
        long h = s / 3600, m = (s % 3600) / 60, sec = s % 60;
        if (h > 0) return String.format("%d:%02d:%02d", h, m, sec);
        return String.format("%d:%02d", m, sec);
    }

    /** "+4:30" / "-1:10" style difference. */
    static String signed(long ms) {
        return (ms >= 0 ? "+" : "−") + clock(Math.abs(ms), false);
    }
}

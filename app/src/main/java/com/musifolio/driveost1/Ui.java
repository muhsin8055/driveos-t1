package com.musifolio.driveost1;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.TextView;

public final class Ui {
    public static final int BG = Color.parseColor("#0B0B0D");
    public static final int CARD = Color.parseColor("#16161A");
    public static final int CARD2 = Color.parseColor("#1D1D22");
    public static final int IVORY = Color.parseColor("#F4EFE4");
    public static final int MUTED = Color.parseColor("#A79F8F");
    public static final int GOLD = Color.parseColor("#56DE8A");
    public static final int TEAL = Color.parseColor("#44DACF");
    public static final int VIOLET = Color.parseColor("#AD85FF");

    private Ui() {}

    public static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("driveos", Context.MODE_PRIVATE);
    }

    public static int accent(Context c) {
        String a = prefs(c).getString("accent", "gold");
        if ("teal".equals(a)) return TEAL;
        if ("violet".equals(a)) return VIOLET;
        return GOLD;
    }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable card(Context c, int fill, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, 18));
        g.setStroke(dp(c, 1), stroke);
        return g;
    }

    public static GradientDrawable circle(Context c, int fill, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(fill);
        g.setStroke(dp(c, 1), stroke);
        return g;
    }

    public static TextView text(Context c, String s, float sp, int color, int fontRes) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        try {
            Typeface tf = c.getResources().getFont(fontRes);
            if (tf != null) t.setTypeface(tf);
        } catch (Exception ignored) {}
        return t;
    }

    public static void immersive(Activity a) {
        View decor = a.getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController ctl = decor.getWindowInsetsController();
            if (ctl != null) {
                ctl.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                ctl.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            decor.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }
}

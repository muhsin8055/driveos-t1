package com.musifolio.driveost1;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.immersive(this);
        setContentView(build());
    }

    @Override protected void onResume() {
        super.onResume();
        Ui.immersive(this);
    }

    private View build() {
        SharedPreferences p = Ui.prefs(this);
        int accent = Ui.accent(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 28), Ui.dp(this, 20), Ui.dp(this, 28), Ui.dp(this, 24));

        root.addView(Ui.text(this, "Settings", 26, Ui.IVORY, R.font.poppins_semibold));
        TextView sub = Ui.text(this, "DriveOS T1 preferences", 13, Ui.MUTED,
                R.font.poppins_regular);
        sub.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 18));
        root.addView(sub);

        // Dua on start toggle
        LinearLayout duaRow = row();
        LinearLayout duaTexts = new LinearLayout(this);
        duaTexts.setOrientation(LinearLayout.VERTICAL);
        duaTexts.addView(Ui.text(this, "Travel dua on start", 17, Ui.IVORY,
                R.font.poppins_semibold));
        duaTexts.addView(Ui.text(this,
                "Play the travel dua once when DriveOS starts (needs Arabic TTS voice)",
                12, Ui.MUTED, R.font.poppins_regular));
        duaRow.addView(duaTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch duaSwitch = new Switch(this);
        duaSwitch.setChecked(p.getBoolean("dua_on_start", false));
        duaSwitch.setOnCheckedChangeListener((b, checked) -> {
            p.edit().putBoolean("dua_on_start", checked).apply();
            Toast.makeText(this, checked ? "Dua on start: ON" : "Dua on start: OFF",
                    Toast.LENGTH_SHORT).show();
        });
        duaRow.addView(duaSwitch);
        root.addView(duaRow);

        // Accent picker
        LinearLayout accentRow = row();
        LinearLayout accentTexts = new LinearLayout(this);
        accentTexts.setOrientation(LinearLayout.VERTICAL);
        accentTexts.addView(Ui.text(this, "Accent colour", 17, Ui.IVORY,
                R.font.poppins_semibold));
        accentTexts.addView(Ui.text(this, "Applies on the home screen",
                12, Ui.MUTED, R.font.poppins_regular));
        accentRow.addView(accentTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        accentRow.addView(accentButton("Gold", "gold", Ui.GOLD, p));
        accentRow.addView(accentButton("Teal", "teal", Ui.TEAL, p));
        accentRow.addView(accentButton("Violet", "violet", Ui.VIOLET, p));
        root.addView(accentRow);

        // System shortcuts
        LinearLayout sysRow = row();
        LinearLayout sysTexts = new LinearLayout(this);
        sysTexts.setOrientation(LinearLayout.VERTICAL);
        sysTexts.addView(Ui.text(this, "System", 17, Ui.IVORY, R.font.poppins_semibold));
        sysTexts.addView(Ui.text(this,
                "Default home app, notification access (for music card), Android settings",
                12, Ui.MUTED, R.font.poppins_regular));
        sysRow.addView(sysTexts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sysRow.addView(smallButton("Home app", accent, v -> {
            try {
                startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        }));
        sysRow.addView(smallButton("Music access", accent, v -> {
            try {
                startActivity(new Intent(
                        "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
            } catch (Exception e) {
                Toast.makeText(this, "Not available on this unit",
                        Toast.LENGTH_SHORT).show();
            }
        }));
        sysRow.addView(smallButton("Android settings", accent,
                v -> startActivity(new Intent(Settings.ACTION_SETTINGS))));
        root.addView(sysRow);

        TextView about = Ui.text(this,
                "About · DriveOS T1 v1.0 — custom launcher for Muhsin's Jetour T1. "
                        + "Built by Musifolio. No data leaves this unit; reminders are stored locally.",
                12, Ui.MUTED, R.font.poppins_regular);
        about.setPadding(0, Ui.dp(this, 18), 0, 0);
        root.addView(about);
        return root;
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.card(this, Ui.CARD, Color.argb(70, 86, 222, 138)));
        row.setPadding(Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 20), Ui.dp(this, 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 14);
        row.setLayoutParams(lp);
        return row;
    }

    private Button accentButton(String label, String value, int color, SharedPreferences p) {
        Button b = new Button(this);
        b.setText(label);
        boolean selected = value.equals(p.getString("accent", "gold"));
        b.setTextColor(selected ? Ui.BG : Ui.IVORY);
        b.setBackground(Ui.card(this, selected ? color : Ui.CARD2, color));
        b.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), Ui.dp(this, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = Ui.dp(this, 10);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> {
            p.edit().putString("accent", value).apply();
            Toast.makeText(this, "Accent: " + label + " — press Home to see it",
                    Toast.LENGTH_SHORT).show();
            setContentView(build());
        });
        return b;
    }

    private Button smallButton(String label, int accent, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Ui.IVORY);
        b.setBackground(Ui.card(this, Ui.CARD2, accent));
        b.setPadding(Ui.dp(this, 18), Ui.dp(this, 8), Ui.dp(this, 18), Ui.dp(this, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = Ui.dp(this, 10);
        b.setLayoutParams(lp);
        b.setOnClickListener(click);
        return b;
    }
}

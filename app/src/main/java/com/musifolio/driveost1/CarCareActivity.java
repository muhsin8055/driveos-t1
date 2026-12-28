package com.musifolio.driveost1;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class CarCareActivity extends Activity {
    private static final String[][] ITEMS = {
            {"oil", "Oil Change", "Engine oil + filter"},
            {"tyre", "Tyre Rotation / Check", "Rotate, pressure, tread"},
            {"service", "General Service", "Scheduled dealer service"},
    };

    private LinearLayout list;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.immersive(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 28), Ui.dp(this, 20), Ui.dp(this, 28), Ui.dp(this, 24));
        scroll.addView(root);

        root.addView(Ui.text(this, "Car Care", 26, Ui.IVORY, R.font.poppins_semibold));
        TextView sub = Ui.text(this, "Jetour T1 · service reminders stored on this unit",
                13, Ui.MUTED, R.font.poppins_regular);
        sub.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 16));
        root.addView(sub);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        setContentView(scroll);
        render();
    }

    @Override protected void onResume() {
        super.onResume();
        Ui.immersive(this);
        render();
    }

    private void render() {
        if (list == null) return;
        list.removeAllViews();
        SharedPreferences p = Ui.prefs(this);
        for (String[] item : ITEMS) {
            list.addView(card(item[0], item[1], item[2], p));
        }
    }

    private View card(String key, String title, String desc, SharedPreferences p) {
        int accent = Ui.accent(this);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.card(this, Ui.CARD, Color.argb(70, 86, 222, 138)));
        card.setPadding(Ui.dp(this, 20), Ui.dp(this, 16), Ui.dp(this, 20), Ui.dp(this, 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 14);
        card.setLayoutParams(lp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(Ui.text(this, title, 18, Ui.IVORY, R.font.poppins_semibold));
        texts.addView(Ui.text(this, desc, 12, Ui.MUTED, R.font.poppins_regular));

        long due = p.getLong(key + "_due", 0);
        int odo = p.getInt(key + "_odo", 0);
        String status;
        int statusColor = Ui.MUTED;
        if (due == 0) {
            status = "Not set — tap Set reminder";
        } else {
            long days = TimeUnit.MILLISECONDS.toDays(due - System.currentTimeMillis());
            String date = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH)
                    .format(new Date(due));
            status = "Due " + date + " · "
                    + (days >= 0 ? days + " days left" : Math.abs(days) + " days overdue")
                    + (odo > 0 ? " · at " + odo + " km" : "");
            statusColor = days < 0 ? Color.parseColor("#E06C5B")
                    : days <= 14 ? accent : Color.parseColor("#7FC97F");
        }
        TextView statusView = Ui.text(this, status, 14, statusColor, R.font.poppins_medium);
        statusView.setPadding(0, Ui.dp(this, 8), 0, 0);
        texts.addView(statusView);
        card.addView(texts, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button set = new Button(this);
        set.setText("Set reminder");
        set.setTextColor(Ui.BG);
        set.setBackground(Ui.card(this, accent, accent));
        set.setPadding(Ui.dp(this, 22), Ui.dp(this, 10), Ui.dp(this, 22), Ui.dp(this, 10));
        set.setOnClickListener(v -> pickDate(key, title));
        card.addView(set);
        return card;
    }

    private void pickDate(String key, String title) {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dlg = new DatePickerDialog(this, (view, y, m, d) -> {
            Calendar due = Calendar.getInstance();
            due.set(y, m, d, 9, 0, 0);
            askOdometer(key, title, due.getTimeInMillis());
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        dlg.setTitle(title + " — due date");
        dlg.show();
    }

    private void askOdometer(String key, String title, long dueMs) {
        EditText input = new EditText(this);
        input.setHint("Odometer km (optional)");
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setTextColor(Ui.IVORY);
        input.setHintTextColor(Ui.MUTED);
        new android.app.AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Odometer reading when due (optional)")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    int odo = 0;
                    try { odo = Integer.parseInt(input.getText().toString().trim()); }
                    catch (Exception ignored) {}
                    Ui.prefs(this).edit()
                            .putLong(key + "_due", dueMs)
                            .putInt(key + "_odo", odo)
                            .apply();
                    Toast.makeText(this, title + " reminder saved",
                            Toast.LENGTH_SHORT).show();
                    render();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

package com.musifolio.driveost1;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.BaseAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AppDrawerActivity extends Activity {
    private final List<ResolveInfo> apps = new ArrayList<>();

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.immersive(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 24), Ui.dp(this, 18), Ui.dp(this, 24), Ui.dp(this, 18));

        TextView title = Ui.text(this, "All Apps", 24, Ui.IVORY, R.font.poppins_semibold);
        root.addView(title);
        TextView sub = Ui.text(this, "Tap an app to open it · Back returns home",
                12, Ui.MUTED, R.font.poppins_regular);
        sub.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 14));
        root.addView(sub);

        loadApps();
        GridView grid = new GridView(this);
        grid.setNumColumns(6);
        grid.setHorizontalSpacing(Ui.dp(this, 14));
        grid.setVerticalSpacing(Ui.dp(this, 14));
        grid.setAdapter(new Adapter());
        grid.setOnItemClickListener((parent, view, pos, id) -> launch(apps.get(pos)));
        root.addView(grid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    @Override protected void onResume() {
        super.onResume();
        Ui.immersive(this);
    }

    private void loadApps() {
        Intent main = new Intent(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        PackageManager pm = getPackageManager();
        List<ResolveInfo> found = pm.queryIntentActivities(main, 0);
        apps.clear();
        for (ResolveInfo ri : found) {
            if (!getPackageName().equals(ri.activityInfo.packageName)) apps.add(ri);
        }
        Collections.sort(apps, (a, b) -> String.CASE_INSENSITIVE_ORDER.compare(
                String.valueOf(a.loadLabel(pm)), String.valueOf(b.loadLabel(pm))));
    }

    private void launch(ResolveInfo ri) {
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        i.setClassName(ri.activityInfo.packageName, ri.activityInfo.name);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { startActivity(i); } catch (Exception ignored) {}
    }

    private class Adapter extends BaseAdapter {
        @Override public int getCount() { return apps.size(); }
        @Override public Object getItem(int p) { return apps.get(p); }
        @Override public long getItemId(int p) { return p; }

        @Override public View getView(int pos, View convert, ViewGroup parent) {
            ResolveInfo ri = apps.get(pos);
            PackageManager pm = getPackageManager();
            LinearLayout cell = new LinearLayout(AppDrawerActivity.this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setBackground(Ui.card(AppDrawerActivity.this, Ui.CARD,
                    android.graphics.Color.argb(50, 86, 222, 138)));
            cell.setPadding(Ui.dp(AppDrawerActivity.this, 10), Ui.dp(AppDrawerActivity.this, 14),
                    Ui.dp(AppDrawerActivity.this, 10), Ui.dp(AppDrawerActivity.this, 12));

            ImageView icon = new ImageView(AppDrawerActivity.this);
            icon.setImageDrawable(ri.loadIcon(pm));
            int s = Ui.dp(AppDrawerActivity.this, 52);
            icon.setLayoutParams(new LinearLayout.LayoutParams(s, s));
            cell.addView(icon);

            TextView label = Ui.text(AppDrawerActivity.this,
                    String.valueOf(ri.loadLabel(pm)), 12, Ui.IVORY, R.font.poppins_medium);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            label.setPadding(0, Ui.dp(AppDrawerActivity.this, 8), 0, 0);
            cell.addView(label);
            return cell;
        }
    }
}

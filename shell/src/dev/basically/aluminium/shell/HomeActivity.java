package dev.basically.aluminium.shell;

import android.app.Activity;
import android.app.ActivityOptions;
import android.graphics.Rect;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Desktop shell: wallpaper, Glowbar accent, bottom shelf, and a launcher panel. */
public class HomeActivity extends Activity {
    static final int SHELF_H = 56;
    FrameLayout root; LinearLayout launcher; TextView clock;
    final Handler h = new Handler();

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        root = new FrameLayout(this);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF1B2433, 0xFF2E3F5C, 0xFF6C5B7B}));

        launcher = buildLauncher();
        launcher.setVisibility(View.GONE);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(560), dp(480), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = dp(SHELF_H + 12);
        root.addView(launcher, lp);

        root.addView(buildShelf(), new FrameLayout.LayoutParams(-1, dp(SHELF_H), Gravity.BOTTOM));
        setContentView(root);
        tick();
    }

    View buildShelf() {
        LinearLayout shelf = new LinearLayout(this);
        shelf.setOrientation(LinearLayout.VERTICAL);
        // Glowbar-style accent: a thin multicolor line along the top of the shelf.
        View glow = new View(this);
        glow.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0xFF4F8CFF, 0xFFB06BFF, 0xFFFF6B9A, 0xFFFFC14F}));
        shelf.addView(glow, new LinearLayout.LayoutParams(-1, dp(2)));

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(0xCC10141C);
        bar.setPadding(dp(12), 0, dp(12), 0);

        TextView btn = pill("●", 0xFFFFFFFF);
        btn.setOnClickListener(v -> launcher.setVisibility(launcher.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
        bar.addView(btn);

        LinearLayout pins = new LinearLayout(this);
        pins.setGravity(Gravity.CENTER);
        for (String pkg : new String[]{"com.android.chrome", "org.lineageos.jelly", "com.android.settings", "com.android.documentsui"}) {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i == null) continue;
            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(getPackageManager().getApplicationIcon(pkg)); } catch (PackageManager.NameNotFoundException e) { continue; }
            icon.setOnClickListener(v -> startActivity(i));
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(36), dp(36));
            ip.setMargins(dp(6), 0, dp(6), 0);
            pins.addView(icon, ip);
        }
        bar.addView(pins, new LinearLayout.LayoutParams(0, -1, 1));

        TextView gem = pill("✦", 0xFFB06BFF);
        gem.setOnClickListener(v -> openGemini());
        bar.addView(gem);

        clock = new TextView(this);
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(14);
        bar.addView(clock);
        shelf.addView(bar, new LinearLayout.LayoutParams(-1, -1));
        return shelf;
    }

    LinearLayout buildLauncher() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xEE1A1F2B); bg.setCornerRadius(dp(24));
        panel.setBackground(bg);

        EditText search = new EditText(this);
        search.setHint("Search apps, or ask Gemini");
        search.setHintTextColor(0x99FFFFFF); search.setTextColor(Color.WHITE);
        panel.addView(search);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(5);
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(q, 0);
        Collections.sort(apps, (a, c) -> a.loadLabel(getPackageManager()).toString()
                .compareToIgnoreCase(c.loadLabel(getPackageManager()).toString()));
        for (ResolveInfo ri : apps) {
            if (ri.activityInfo.packageName.equals(getPackageName())) continue;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER);
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(ri.loadIcon(getPackageManager()));
            cell.addView(icon, new LinearLayout.LayoutParams(dp(44), dp(44)));
            TextView label = new TextView(this);
            label.setText(ri.loadLabel(getPackageManager())); label.setTextColor(Color.WHITE);
            label.setTextSize(11); label.setSingleLine(true); label.setGravity(Gravity.CENTER);
            cell.addView(label, new LinearLayout.LayoutParams(dp(92), -2));
            cell.setPadding(0, dp(8), 0, dp(8));
            cell.setOnClickListener(v -> {
                launcher.setVisibility(View.GONE);
                startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                        .setClassName(ri.activityInfo.packageName, ri.activityInfo.name)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            });
            grid.addView(cell);
        }
        ScrollView sv = new ScrollView(this);
        sv.addView(grid);
        panel.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        return panel;
    }

    /** Opens the Gemini side panel docked to the right third of the screen (freeform window when available). */
    void openGemini() {
        int w = getResources().getDisplayMetrics().widthPixels, hgt = getResources().getDisplayMetrics().heightPixels;
        ActivityOptions o = ActivityOptions.makeBasic();
        o.setLaunchBounds(new Rect(w - Math.max(dp(420), w / 3), 0, w, hgt - dp(SHELF_H)));
        startActivity(new Intent(this, GeminiPanelActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), o.toBundle());
    }

    TextView pill(String t, int color) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextColor(color); v.setTextSize(20);
        v.setPadding(dp(12), dp(4), dp(16), dp(4));
        return v;
    }

    void tick() {
        clock.setText(new SimpleDateFormat("EEE MMM d  h:mm a", Locale.getDefault()).format(new Date()));
        h.postDelayed(this::tick, 15000);
    }

    @Override public void onBackPressed() { launcher.setVisibility(View.GONE); }
    @Override protected void onDestroy() { h.removeCallbacksAndMessages(null); super.onDestroy(); }
}

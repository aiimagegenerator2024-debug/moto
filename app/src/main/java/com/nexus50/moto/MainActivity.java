package com.nexus50.moto;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(17, 19, 22);
    private final int panel = Color.rgb(31, 34, 38);
    private final int panel2 = Color.rgb(42, 46, 51);
    private final int orange = Color.rgb(255, 126, 43);
    private final int white = Color.rgb(242, 243, 244);
    private final int muted = Color.rgb(155, 161, 168);

    private LinearLayout page;
    private LinearLayout homeContent;
    private LinearLayout drawerContent;
    private EditText search;
    private final List<ApplicationInfo> apps = new ArrayList<>();
    private boolean drawerOpen = false;

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int stroke, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(Color.rgb(10, 12, 14));
        getWindow().getDecorView().setSystemUiVisibility(0);
        loadApps();
        showHome();
    }

    @Override public void onBackPressed() {
        if (drawerOpen) showHome();
        else super.onBackPressed();
    }

    private void loadApps() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> all = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        apps.clear();
        for (ApplicationInfo info : all) {
            if (pm.getLaunchIntentForPackage(info.packageName) != null &&
                    !info.packageName.equals(getPackageName())) apps.add(info);
        }
        Collections.sort(apps, new Comparator<ApplicationInfo>() {
            @Override public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString().compareToIgnoreCase(
                        pm.getApplicationLabel(b).toString());
            }
        });
    }

    private void basePage() {
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(20), dp(20), dp(18));
        page.setBackgroundColor(bg);
        setContentView(page);
    }

    private void showHome() {
        drawerOpen = false;
        basePage();

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = text("NEXUS", 13, orange, true);
        top.addView(brand, new LinearLayout.LayoutParams(0, dp(38), 1));
        TextView menu = text("•••", 23, muted, true);
        menu.setGravity(Gravity.CENTER);
        menu.setBackground(rounded(panel, Color.rgb(65, 69, 74), 14));
        top.addView(menu, new LinearLayout.LayoutParams(dp(42), dp(38)));
        menu.setOnClickListener(v -> showSettings());
        page.addView(top);

        TextView time = text(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()),
                48, white, true);
        LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(-1, dp(64));
        timeLp.topMargin = dp(25);
        page.addView(time, timeLp);

        TextView date = text(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
                .format(new Date()).toUpperCase(Locale.getDefault()), 11, muted, true);
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(-1, dp(24));
        dateLp.bottomMargin = dp(22);
        page.addView(date, dateLp);

        LinearLayout status = new LinearLayout(this);
        status.setGravity(Gravity.CENTER_VERTICAL);
        status.setPadding(dp(14), 0, dp(14), 0);
        status.setBackground(rounded(panel, Color.rgb(58, 62, 68), 16));
        TextView statusTitle = text("TITANIUM INTERFACE", 10, white, true);
        status.addView(statusTitle, new LinearLayout.LayoutParams(0, dp(46), 1));
        TextView statusDot = text("●  ONLINE", 9, orange, true);
        status.addView(statusDot);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, dp(46));
        statusLp.bottomMargin = dp(22);
        page.addView(status, statusLp);

        TextView section = text("FAVOURITES", 10, orange, true);
        LinearLayout.LayoutParams sectionLp = new LinearLayout.LayoutParams(-1, dp(26));
        sectionLp.bottomMargin = dp(10);
        page.addView(section, sectionLp);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setRowCount(2);
        List<ApplicationInfo> featured = chooseFeatured();
        for (ApplicationInfo info : featured) grid.addView(appTile(info, false),
                new GridLayout.LayoutParams());
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(-1, 0, 1);
        page.addView(grid, gridLp);

        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(55, 59, 64));
        page.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(0, dp(12), 0, 0);
        TextView all = dockButton("ALL APPS", "▦");
        TextView settings = dockButton("SETTINGS", "⚙");
        TextView wallpaper = dockButton("WALLPAPER", "◈");
        dock.addView(all, new LinearLayout.LayoutParams(0, dp(64), 1));
        dock.addView(settings, new LinearLayout.LayoutParams(0, dp(64), 1));
        dock.addView(wallpaper, new LinearLayout.LayoutParams(0, dp(64), 1));
        page.addView(dock);
        all.setOnClickListener(v -> showDrawer(""));
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_SETTINGS)));
        wallpaper.setOnClickListener(v -> {
            try {
                Intent i = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
                startActivity(i);
            } catch (Exception e) {
                startActivity(new Intent(Intent.ACTION_SET_WALLPAPER));
            }
        });
    }

    private List<ApplicationInfo> chooseFeatured() {
        List<ApplicationInfo> chosen = new ArrayList<>();
        String[] preferred = {"com.google.android.dialer", "com.google.android.apps.messaging",
                "com.android.chrome", "com.google.android.youtube", "com.google.android.gm",
                "com.google.android.apps.photos", "com.google.android.apps.maps",
                "com.android.settings"};
        for (String pkg : preferred) {
            for (ApplicationInfo info : apps) {
                if (info.packageName.equals(pkg) && !chosen.contains(info)) chosen.add(info);
            }
        }
        for (ApplicationInfo info : apps) {
            if (chosen.size() >= 8) break;
            if (!chosen.contains(info)) chosen.add(info);
        }
        return chosen;
    }

    private View appTile(ApplicationInfo info, boolean compact) {
        PackageManager pm = getPackageManager();
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(3), dp(7), dp(3), dp(7));

        FrameLayout iconFrame = new FrameLayout(this);
        iconFrame.setBackground(rounded(panel2, Color.rgb(83, 88, 94), 17));
        iconFrame.setElevation(dp(5));
        ImageView icon = new ImageView(this);
        try { icon.setImageDrawable(pm.getApplicationIcon(info)); }
        catch (Exception ignored) {}
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(dp(34), dp(34), Gravity.CENTER);
        iconFrame.addView(icon, iconLp);
        int iconSize = compact ? 54 : 58;
        tile.addView(iconFrame, new LinearLayout.LayoutParams(dp(iconSize), dp(iconSize)));

        TextView name = text(pm.getApplicationLabel(info).toString(), compact ? 10 : 9, white, false);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(1);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(-1, dp(27));
        nameLp.topMargin = dp(5);
        tile.addView(name, nameLp);

        tile.setOnClickListener(v -> launch(info));
        tile.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(pm.getApplicationLabel(info))
                    .setItems(new String[]{"Open app", "App info"}, (dialog, which) -> {
                        if (which == 0) launch(info);
                        else {
                            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            i.setData(Uri.parse("package:" + info.packageName));
                            startActivity(i);
                        }
                    }).show();
            return true;
        });
        return tile;
    }

    private TextView dockButton(String label, String glyph) {
        TextView t = text(glyph + "\n" + label, 10, white, true);
        t.setGravity(Gravity.CENTER);
        t.setLineSpacing(dp(3), 1f);
        t.setBackground(rounded(panel, Color.rgb(58, 62, 68), 14));
        return t;
    }

    private void showDrawer(String query) {
        drawerOpen = true;
        basePage();
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = text("‹", 32, orange, true);
        back.setGravity(Gravity.CENTER);
        header.addView(back, new LinearLayout.LayoutParams(dp(42), dp(44)));
        back.setOnClickListener(v -> showHome());
        TextView title = text("APPLICATIONS", 14, white, true);
        header.addView(title);
        page.addView(header);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setTextColor(white);
        search.setHintTextColor(muted);
        search.setHint("Search installed apps");
        search.setPadding(dp(15), 0, dp(15), 0);
        search.setBackground(rounded(panel, Color.rgb(70, 75, 81), 15));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(-1, dp(48));
        searchLp.topMargin = dp(12);
        searchLp.bottomMargin = dp(14);
        page.addView(search, searchLp);

        ScrollView scroll = new ScrollView(this);
        drawerContent = new LinearLayout(this);
        drawerContent.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(drawerContent);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        populateDrawer(query);
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                populateDrawer(s.toString());
            }
            public void afterTextChanged(android.text.Editable e) {}
        });
    }

    private void populateDrawer(String filter) {
        drawerContent.removeAllViews();
        PackageManager pm = getPackageManager();
        String q = filter == null ? "" : filter.toLowerCase(Locale.ROOT).trim();
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        int count = 0;
        for (ApplicationInfo info : apps) {
            String name = pm.getApplicationLabel(info).toString();
            if (!name.toLowerCase(Locale.ROOT).contains(q)) continue;
            count++;
            grid.addView(appTile(info, true));
        }
        if (count == 0) {
            TextView empty = text("No matching applications", 13, muted, false);
            drawerContent.addView(empty);
        } else drawerContent.addView(grid);
    }

    private void launch(ApplicationInfo info) {
        Intent intent = getPackageManager().getLaunchIntentForPackage(info.packageName);
        if (intent != null) startActivity(intent);
    }

    private void showSettings() {
        new AlertDialog.Builder(this)
                .setTitle("NEXUS 50")
                .setItems(new String[]{"Android settings", "Wallpaper", "App information"},
                        (dialog, which) -> {
                            if (which == 0) startActivity(new Intent(Settings.ACTION_SETTINGS));
                            else if (which == 1) startActivity(new Intent(Intent.ACTION_SET_WALLPAPER));
                            else {
                                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                i.setData(Uri.parse("package:" + getPackageName()));
                                startActivity(i);
                            }
                        }).show();
    }
}

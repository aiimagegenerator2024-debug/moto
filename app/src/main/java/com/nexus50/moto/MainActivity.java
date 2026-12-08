package com.nexus50.moto;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(20, 22, 25);
    private final int panel = Color.rgb(34, 37, 41);
    private final int orange = Color.rgb(255, 122, 36);
    private LinearLayout appList;
    private final List<ApplicationInfo> installed = new ArrayList<>();
    private EditText search;

    private int dp(float v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable surface(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(17));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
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
        getWindow().setNavigationBarColor(Color.rgb(13, 15, 17));
        createLayout();
        readApps();
        renderApps("");
    }

    private void createLayout() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(28), dp(22), dp(24));
        page.setBackgroundColor(bg);
        scroll.addView(page);
        setContentView(scroll);

        page.addView(label("NEXUS 50", 28, Color.WHITE, true));
        TextView subtitle = label("MATTE TITANIUM  /  EDGE EDITION", 10, orange, true);
        LinearLayout.LayoutParams sub = new LinearLayout.LayoutParams(-1, dp(30));
        sub.bottomMargin = dp(20);
        page.addView(subtitle, sub);

        TextView tagline = label("YOUR DEVICE. YOUR SPACE.", 17, Color.WHITE, true);
        page.addView(tagline, new LinearLayout.LayoutParams(-1, dp(42)));

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.rgb(155, 160, 166));
        search.setHint("⌕   Search installed apps");
        search.setPadding(dp(16), 0, dp(16), 0);
        search.setBackground(surface(panel, Color.rgb(65, 69, 74)));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, dp(52));
        slp.topMargin = dp(14);
        slp.bottomMargin = dp(20);
        page.addView(search, slp);

        page.addView(label("APPLICATIONS", 11, orange, true),
                new LinearLayout.LayoutParams(-1, dp(30)));
        appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        page.addView(appList);

        TextView foot = label("NEXUS 50  •  MOTOROLA EDGE 40", 9,
                Color.rgb(130, 135, 141), true);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, dp(48));
        flp.topMargin = dp(16);
        page.addView(foot, flp);

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderApps(s.toString());
            }
            public void afterTextChanged(Editable e) {}
        });
    }

    private void readApps() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> all = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo info : all) {
            if (pm.getLaunchIntentForPackage(info.packageName) != null &&
                    !info.packageName.equals(getPackageName())) installed.add(info);
        }
        Collections.sort(installed, new Comparator<ApplicationInfo>() {
            public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString().compareToIgnoreCase(
                        pm.getApplicationLabel(b).toString());
            }
        });
    }

    private void renderApps(String filter) {
        appList.removeAllViews();
        PackageManager pm = getPackageManager();
        String q = filter.toLowerCase(Locale.ROOT).trim();
        int count = 0;
        for (ApplicationInfo info : installed) {
            String name = pm.getApplicationLabel(info).toString();
            if (!name.toLowerCase(Locale.ROOT).contains(q)) continue;
            count++;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(7), dp(14), dp(7));
            row.setBackground(surface(panel, Color.rgb(55, 59, 64)));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, dp(62));
            rp.bottomMargin = dp(9);
            appList.addView(row, rp);

            TextView glyph = label("◆", 20, orange, true);
            glyph.setGravity(Gravity.CENTER);
            row.addView(glyph, new LinearLayout.LayoutParams(dp(38), -1));

            try {
                android.graphics.drawable.Drawable icon = pm.getApplicationIcon(info);
                android.widget.ImageView image = new android.widget.ImageView(this);
                image.setImageDrawable(icon);
                LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(34), dp(34));
                ip.leftMargin = dp(2);
                row.addView(image, ip);
                glyph.setVisibility(View.GONE);
            } catch (Exception ignored) {}

            TextView title = label(name, 15, Color.WHITE, true);
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(0, -1, 1);
            np.leftMargin = dp(12);
            row.addView(title, np);
            row.setOnClickListener(v -> {
                Intent launch = pm.getLaunchIntentForPackage(info.packageName);
                if (launch != null) startActivity(launch);
            });
        }
        if (count == 0) {
            TextView empty = label("No matching apps", 14, Color.LTGRAY, false);
            appList.addView(empty, new LinearLayout.LayoutParams(-1, dp(50)));
        }
    }
}

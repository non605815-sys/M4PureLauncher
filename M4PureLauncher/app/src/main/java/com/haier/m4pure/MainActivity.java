package com.haier.m4pure;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Lightweight Android TV home launcher. It only lists activities that are
 * explicitly exposed through LEANBACK_LAUNCHER or LAUNCHER intents.
 */
public class MainActivity extends Activity {
    private static final int COLOR_BACKGROUND = Color.rgb(7, 17, 30);
    private static final int COLOR_CARD = Color.rgb(20, 39, 57);
    private static final int COLOR_CARD_BOTTOM = Color.rgb(13, 29, 45);
    private static final int COLOR_ACCENT = Color.rgb(98, 215, 198);
    private static final int COLOR_TEXT = Color.rgb(245, 248, 250);
    private static final int COLOR_MUTED = Color.rgb(164, 181, 194);

    private boolean showingApps = false;
    private boolean receiverRegistered = false;
    private LinearLayout appGrid;
    private TextView appCount;

    private final BroadcastReceiver packageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (showingApps) {
                renderApps();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        showHome();
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerPackageReceiver();
        if (showingApps) {
            renderApps();
        }
    }

    @Override
    protected void onPause() {
        unregisterPackageReceiver();
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (showingApps) {
            showHome();
        } else {
            super.onBackPressed();
        }
    }

    private void registerPackageReceiver() {
        if (receiverRegistered) return;
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        filter.addDataScheme("package");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(packageReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(packageReceiver, filter);
        }
        receiverRegistered = true;
    }

    private void unregisterPackageReceiver() {
        if (!receiverRegistered) return;
        try {
            unregisterReceiver(packageReceiver);
        } catch (IllegalArgumentException ignored) {
            // Receiver was already unregistered by the system lifecycle.
        }
        receiverRegistered = false;
    }

    private void showHome() {
        showingApps = false;
        appGrid = null;
        appCount = null;

        FrameLayout screen = new FrameLayout(this);
        screen.setBackground(backgroundDrawable());

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        content.setPadding(dp(72), dp(48), dp(72), dp(48));
        FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        screen.addView(content, contentParams);

        TextView brand = text("M4 PURE", 17, COLOR_ACCENT, Typeface.BOLD);
        brand.setLetterSpacing(0.18f);
        content.addView(brand, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = text("Всё нужное — на одном экране", 38, COLOR_TEXT, Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(18);
        content.addView(title, titleParams);

        TextView subtitle = text("Простой и лёгкий главный экран для вашего телевизора", 19,
                COLOR_MUTED, Typeface.NORMAL);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(12);
        content.addView(subtitle, subtitleParams);

        LinearLayout openApps = new LinearLayout(this);
        openApps.setOrientation(LinearLayout.VERTICAL);
        openApps.setGravity(Gravity.CENTER_VERTICAL);
        openApps.setPadding(dp(30), dp(22), dp(30), dp(22));
        openApps.setFocusable(true);
        openApps.setFocusableInTouchMode(false);
        openApps.setClickable(true);
        openApps.setBackground(cardDrawable(false, true));
        openApps.setOnFocusChangeListener((view, focused) -> {
            view.setBackground(cardDrawable(focused, true));
            view.animate().scaleX(focused ? 1.025f : 1f)
                    .scaleY(focused ? 1.025f : 1f).setDuration(120).start();
        });
        openApps.setOnClickListener(view -> showApps());

        TextView buttonTitle = text("Все приложения", 30, COLOR_TEXT, Typeface.BOLD);
        TextView buttonHint = text("Открыть приложения, установленные на телевизоре", 17,
                COLOR_MUTED, Typeface.NORMAL);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(9);
        openApps.addView(buttonTitle);
        openApps.addView(buttonHint, hintParams);

        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                dp(620), dp(142));
        buttonParams.topMargin = dp(44);
        content.addView(openApps, buttonParams);

        TextView footer = text("Список приложений обновляется автоматически", 15,
                COLOR_MUTED, Typeface.NORMAL);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerParams.topMargin = dp(28);
        content.addView(footer, footerParams);

        setContentView(screen);
        openApps.requestFocus();
    }

    private void showApps() {
        showingApps = true;
        renderApps();
    }

    private void renderApps() {
        if (!showingApps) return;

        FrameLayout screen = new FrameLayout(this);
        screen.setBackground(backgroundDrawable());

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(58), dp(34), dp(58), dp(26));
        screen.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout headingBlock = new LinearLayout(this);
        headingBlock.setOrientation(LinearLayout.VERTICAL);
        TextView title = text("Приложения", 32, COLOR_TEXT, Typeface.BOLD);
        headingBlock.addView(title);
        appCount = text("Загрузка списка…", 15, COLOR_MUTED, Typeface.NORMAL);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countParams.topMargin = dp(5);
        headingBlock.addView(appCount, countParams);
        header.addView(headingBlock, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView refresh = actionChip("Обновить");
        refresh.setOnClickListener(v -> renderApps());
        header.addView(refresh, new LinearLayout.LayoutParams(dp(160), dp(54)));

        TextView home = actionChip("На главную");
        LinearLayout.LayoutParams homeParams = new LinearLayout.LayoutParams(dp(180), dp(54));
        homeParams.leftMargin = dp(12);
        home.setOnClickListener(v -> showHome());
        header.addView(home, homeParams);

        content.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollParams.topMargin = dp(28);
        content.addView(scroll, scrollParams);

        appGrid = new GridLayout(this);
        int screenWidthDp = (int) (getResources().getDisplayMetrics().widthPixels /
                getResources().getDisplayMetrics().density);
        int columns = Math.max(3, Math.min(6, (screenWidthDp - 116) / 190));
        appGrid.setColumnCount(columns);
        appGrid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);
        scroll.addView(appGrid, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(screen);
        List<ResolveInfo> apps = findLaunchableApps();
        appCount.setText(apps.size() + (apps.size() == 1 ? " приложение" : " приложений"));

        if (apps.isEmpty()) {
            TextView empty = text("Пока не найдено приложений с доступной кнопкой запуска.",
                    20, COLOR_MUTED, Typeface.NORMAL);
            empty.setPadding(dp(8), dp(28), dp(8), dp(28));
            appGrid.addView(empty);
            refresh.requestFocus();
            return;
        }

        int index = 0;
        for (ResolveInfo info : apps) {
            View tile = createAppTile(info);
            int row = index / columns;
            int col = index % columns;
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(row, 1f), GridLayout.spec(col, 1f));
            params.width = 0;
            params.height = dp(148);
            params.setMargins(dp(7), dp(7), dp(7), dp(7));
            appGrid.addView(tile, params);
            index++;
        }

        View first = appGrid.getChildAt(0);
        if (first != null) first.requestFocus();
    }

    private View createAppTile(ResolveInfo info) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.HORIZONTAL);
        tile.setGravity(Gravity.CENTER_VERTICAL);
        tile.setPadding(dp(18), dp(14), dp(14), dp(14));
        tile.setFocusable(true);
        tile.setFocusableInTouchMode(false);
        tile.setClickable(true);
        tile.setBackground(cardDrawable(false, false));
        tile.setOnFocusChangeListener((view, focused) -> {
            view.setBackground(cardDrawable(focused, false));
            view.animate().scaleX(focused ? 1.035f : 1f)
                    .scaleY(focused ? 1.035f : 1f).setDuration(110).start();
        });
        tile.setOnClickListener(view -> launchApp(info));

        ImageView icon = new ImageView(this);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try {
            icon.setImageDrawable(info.loadIcon(getPackageManager()));
        } catch (Exception ignored) {
            icon.setImageResource(android.R.drawable.sym_def_app_icon);
        }
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(58), dp(58));
        iconParams.rightMargin = dp(15);
        tile.addView(icon, iconParams);

        TextView name = text(String.valueOf(info.loadLabel(getPackageManager())),
                18, COLOR_TEXT, Typeface.NORMAL);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        name.setMaxLines(2);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        name.setGravity(Gravity.CENTER_VERTICAL);
        tile.addView(name, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        return tile;
    }

    private List<ResolveInfo> findLaunchableApps() {
        PackageManager pm = getPackageManager();
        Map<String, ResolveInfo> byPackage = new LinkedHashMap<>();

        // Prefer Android TV/Leanback entries. Add regular launcher entries only
        // for packages that do not already have a TV entry.
        Intent tvIntent = new Intent(Intent.ACTION_MAIN);
        tvIntent.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        for (ResolveInfo info : queryActivities(pm, tvIntent)) {
            addIfUsable(byPackage, info);
        }

        Intent phoneIntent = new Intent(Intent.ACTION_MAIN);
        phoneIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo info : queryActivities(pm, phoneIntent)) {
            addIfUsable(byPackage, info);
        }

        List<ResolveInfo> result = new ArrayList<>(byPackage.values());
        Collator collator = Collator.getInstance(Locale.getDefault());
        Collections.sort(result, (left, right) -> collator.compare(
                String.valueOf(left.loadLabel(pm)), String.valueOf(right.loadLabel(pm))));
        return result;
    }

    private List<ResolveInfo> queryActivities(PackageManager pm, Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L));
        }
        //noinspection deprecation
        return pm.queryIntentActivities(intent, 0);
    }

    private void addIfUsable(Map<String, ResolveInfo> apps, ResolveInfo info) {
        if (info == null || info.activityInfo == null || info.activityInfo.packageName == null) return;
        String packageName = info.activityInfo.packageName;
        if (packageName.equals(getPackageName())) return;
        apps.putIfAbsent(packageName, info);
    }

    private void launchApp(ResolveInfo info) {
        if (info == null || info.activityInfo == null) return;
        try {
            Intent launch = new Intent(Intent.ACTION_MAIN);
            launch.setComponent(new ComponentName(
                    info.activityInfo.packageName, info.activityInfo.name));
            startActivity(launch);
        } catch (ActivityNotFoundException | SecurityException error) {
            Toast.makeText(this, "Не удалось открыть приложение", Toast.LENGTH_SHORT).show();
        }
    }

    private TextView actionChip(String label) {
        TextView chip = text(label, 16, COLOR_TEXT, Typeface.BOLD);
        chip.setGravity(Gravity.CENTER);
        chip.setFocusable(true);
        chip.setClickable(true);
        chip.setBackground(cardDrawable(false, false));
        chip.setOnFocusChangeListener((view, focused) -> view.setBackground(cardDrawable(focused, false)));
        return chip;
    }

    private TextView text(String value, int sizeSp, int color, int style) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        view.setTypeface(Typeface.create("sans-serif", style));
        return view;
    }

    private GradientDrawable backgroundDrawable() {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(7, 17, 30), Color.rgb(10, 28, 44), Color.rgb(9, 22, 36)});
        return drawable;
    }

    private GradientDrawable cardDrawable(boolean focused, boolean hero) {
        int top = focused ? Color.rgb(27, 67, 78) : COLOR_CARD;
        int bottom = focused ? Color.rgb(19, 51, 65) : COLOR_CARD_BOTTOM;
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{top, bottom});
        drawable.setCornerRadius(dp(hero ? 22 : 16));
        drawable.setStroke(dp(focused ? 3 : 1), focused ? COLOR_ACCENT : Color.rgb(40, 61, 77));
        return drawable;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

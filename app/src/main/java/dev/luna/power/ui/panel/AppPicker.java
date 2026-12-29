package dev.luna.power.ui.panel;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.AppIcon;

public class AppPicker extends LinearLayout {
    private static final long STEP = 35, LIMIT = 1200;

    private static final class Entry {
        final String name;
        final LinearLayout view;
        final AppIcon icon;

        Entry(String name, LinearLayout view, AppIcon icon) {
            this.name = name;
            this.view = view;
            this.icon = icon;
        }
    }

    private final List<Entry> apps = new ArrayList<>();
    private final Set<String> chosen = new HashSet<>();
    private final LinearLayout section, selected, grid;
    private final int cell, columns;
    private boolean loaded;
    private long next;

    public AppPicker(Context context, int width, Runnable back) {
        super(context);
        setOrientation(VERTICAL);
        int start = Style.dp(context, 28), end = Style.dp(context, 16);
        setPadding(start, Style.dp(context, 32), end, Style.dp(context, 12));
        cell = Style.dp(context, 76);
        columns = Math.max(3, (width - start - end) / cell);

        TextView close = Style.text(context, "✕", 18, Style.WHITE);
        close.setGravity(Gravity.CENTER);
        close.setBackground(Style.glass(context, false));
        shadow(close);
        Style.pressable(close, back);
        LayoutParams corner = new LayoutParams(Style.dp(context, 40), Style.dp(context, 40));
        corner.gravity = Gravity.END;
        addView(close, corner);

        section = new LinearLayout(context);
        section.setOrientation(VERTICAL);
        section.setVisibility(GONE);
        section.addView(title("ĐÃ CHỌN"));
        HorizontalScrollView strip = new HorizontalScrollView(context);
        selected = new LinearLayout(context);
        strip.addView(selected);
        section.addView(strip);
        addView(section, new LayoutParams(-1, -2));

        addView(title("CHỌN APP"));
        ScrollView scroll = new ScrollView(context);
        grid = new LinearLayout(context);
        grid.setOrientation(VERTICAL);
        scroll.addView(grid);
        addView(scroll, new LayoutParams(-1, 0, 1));
    }

    public void open() {
        for (Entry app : apps) app.view.setAlpha(0);
        Shell.perf("games", output -> {
            boolean ok = !failed(output);
            chosen.clear();
            if (ok) chosen.addAll(Arrays.asList(output.split(" ")));
            render();
            next = 0;
            for (Entry app : apps)
                if (chosen.contains(app.name)) slide(app.view);
            for (Entry app : apps)
                if (!chosen.contains(app.name)) slide(app.view);
            if (!loaded) load();
        });
    }

    private void load() {
        loaded = true;
        Context context = getContext();
        new Thread(() -> {
            PackageManager packages = context.getPackageManager();
            Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> found = packages.queryIntentActivities(launcher, 0);
            Collections.sort(found, new ResolveInfo.DisplayNameComparator(packages));
            Set<String> seen = new HashSet<>();
            seen.add(context.getPackageName());
            for (ResolveInfo info : found) {
                String name = info.activityInfo.packageName;
                if (!seen.add(name)) continue;
                String label = info.loadLabel(packages).toString();
                Drawable drawable = info.loadIcon(packages);
                post(() -> {
                    Entry app = entry(name, label, drawable);
                    apps.add(app);
                    place(app);
                    slide(app.view);
                });
            }
        }).start();
    }

    private Entry entry(String name, String label, Drawable drawable) {
        Context context = getContext();
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(VERTICAL);
        view.setGravity(Gravity.CENTER_HORIZONTAL);
        view.setPadding(Style.dp(context, 3), 0, Style.dp(context, 3), Style.dp(context, 10));
        AppIcon icon = new AppIcon(context, drawable);
        icon.setContentDescription(label);
        Style.pressable(icon, () -> toggle(name));
        view.addView(icon, new LayoutParams(Style.dp(context, 62), Style.dp(context, 62)));
        TextView caption = Style.text(context, label, 11, Style.WHITE);
        caption.setSingleLine();
        caption.setEllipsize(TextUtils.TruncateAt.END);
        caption.setGravity(Gravity.CENTER);
        shadow(caption);
        view.addView(caption, new LayoutParams(-1, -2));
        return new Entry(name, view, icon);
    }

    private void toggle(String name) {
        boolean add = !chosen.contains(name);
        Shell.perf((add ? "gameadd " : "gameremove ") + name, output -> {
            if (failed(output)) return;
            if (add) chosen.add(name);
            else chosen.remove(name);
            render();
        });
    }

    private void render() {
        for (Entry app : apps) {
            ViewGroup parent = (ViewGroup) app.view.getParent();
            if (parent != null) parent.removeView(app.view);
            app.view.animate().cancel();
            app.view.setAlpha(1);
            app.view.setTranslationX(0);
        }
        grid.removeAllViews();
        section.setVisibility(GONE);
        for (Entry app : apps) place(app);
    }

    private void place(Entry app) {
        boolean on = chosen.contains(app.name);
        app.icon.mark(on);
        if (on) {
            section.setVisibility(VISIBLE);
            selected.addView(app.view, new LayoutParams(cell, -2));
            return;
        }
        LinearLayout row = (LinearLayout) grid.getChildAt(grid.getChildCount() - 1);
        if (row == null || row.getChildCount() == columns) {
            row = new LinearLayout(getContext());
            grid.addView(row);
        }
        row.addView(app.view, new LayoutParams(cell, -2));
    }

    private void slide(View view) {
        long now = SystemClock.uptimeMillis();
        next = Math.max(now, Math.min(next + STEP, now + LIMIT));
        view.setAlpha(0);
        view.setTranslationX(-Style.dp(getContext(), 40));
        view.animate().alpha(1).translationX(0).setStartDelay(next - now)
            .setDuration(240).setInterpolator(new DecelerateInterpolator());
    }

    private TextView title(String value) {
        TextView view = Style.text(getContext(), value, 11, Style.TEAL);
        view.setLetterSpacing(0.08f);
        view.setPadding(0, Style.dp(getContext(), 6), 0, Style.dp(getContext(), 8));
        shadow(view);
        return view;
    }

    private void shadow(TextView view) {
        view.setShadowLayer(Style.dp(getContext(), 3), 0, Style.dp(getContext(), 1), 0xFF000000);
    }

    private boolean failed(String output) {
        if (!output.startsWith("Lỗi")) return false;
        Toast.makeText(getContext(), output, Toast.LENGTH_SHORT).show();
        return true;
    }
}

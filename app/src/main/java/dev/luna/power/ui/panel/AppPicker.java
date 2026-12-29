package dev.luna.power.ui.panel;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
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
    private final LinearLayout selected, grid;
    private final TextView hint;
    private final int cell, columns;
    private boolean loading;

    public AppPicker(Context context, int width, Runnable back) {
        super(context);
        setOrientation(VERTICAL);
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xF51B1736, 0xF00C3444});
        float round = Style.dp(context, 20);
        shape.setCornerRadii(new float[]{0, 0, round, round, round, round, 0, 0});
        shape.setStroke(Style.dp(context, 1), Style.TEAL);
        setBackground(shape);
        int start = Style.dp(context, 28), end = Style.dp(context, 16);
        setPadding(start, Style.dp(context, 32), end, Style.dp(context, 12));
        cell = Style.dp(context, 66);
        columns = Math.max(3, (width - start - end) / cell);

        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(Style.text(context, "Thêm app", 16, Style.WHITE), new LayoutParams(0, -2, 1));
        TextView close = Style.text(context, "✕", 16, Style.WHITE);
        close.setGravity(Gravity.CENTER);
        close.setBackground(Style.glass(context, false));
        Style.pressable(close, back);
        header.addView(close, new LayoutParams(Style.dp(context, 36), Style.dp(context, 36)));
        addView(header, new LayoutParams(-1, -2));

        title("ĐÃ CHỌN");
        HorizontalScrollView strip = new HorizontalScrollView(context);
        selected = new LinearLayout(context);
        selected.setGravity(Gravity.CENTER_VERTICAL);
        strip.addView(selected);
        addView(strip, new LayoutParams(-1, Style.dp(context, 78)));
        hint = Style.text(context, "Chưa chọn app nào", 12, 0x99FFFFFF);

        title("CHỌN APP");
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
            if (apps.isEmpty()) load();
            else render(true);
        });
    }

    private void load() {
        if (loading) return;
        loading = true;
        Context context = getContext();
        new Thread(() -> {
            PackageManager packages = context.getPackageManager();
            Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> found = packages.queryIntentActivities(launcher, 0);
            Collections.sort(found, new ResolveInfo.DisplayNameComparator(packages));
            Set<String> seen = new HashSet<>();
            seen.add(context.getPackageName());
            List<String[]> names = new ArrayList<>();
            List<Drawable> icons = new ArrayList<>();
            for (ResolveInfo info : found) {
                String name = info.activityInfo.packageName;
                if (!seen.add(name)) continue;
                names.add(new String[]{name, info.loadLabel(packages).toString()});
                icons.add(info.loadIcon(packages));
            }
            post(() -> {
                for (int index = 0; index < names.size(); index++)
                    apps.add(entry(names.get(index)[0], names.get(index)[1], icons.get(index)));
                loading = false;
                render(true);
            });
        }).start();
    }

    private Entry entry(String name, String title, Drawable drawable) {
        Context context = getContext();
        LinearLayout view = new LinearLayout(context);
        view.setOrientation(VERTICAL);
        view.setGravity(Gravity.CENTER_HORIZONTAL);
        view.setPadding(Style.dp(context, 3), 0, Style.dp(context, 3), Style.dp(context, 8));
        AppIcon icon = new AppIcon(context, drawable);
        icon.setContentDescription(title);
        Style.pressable(icon, () -> toggle(name));
        view.addView(icon, new LayoutParams(Style.dp(context, 52), Style.dp(context, 52)));
        TextView label = Style.text(context, title, 10, Style.WHITE);
        label.setSingleLine();
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setGravity(Gravity.CENTER);
        view.addView(label, new LayoutParams(-1, -2));
        return new Entry(name, view, icon);
    }

    private void toggle(String name) {
        boolean add = !chosen.contains(name);
        Shell.perf((add ? "gameadd " : "gameremove ") + name, output -> {
            if (failed(output)) return;
            if (add) chosen.add(name);
            else chosen.remove(name);
            render(false);
        });
    }

    private void render(boolean animate) {
        selected.removeAllViews();
        grid.removeAllViews();
        LinearLayout row = null;
        int picked = 0, free = 0;
        for (Entry app : apps) {
            ViewGroup parent = (ViewGroup) app.view.getParent();
            if (parent != null) parent.removeView(app.view);
            app.view.animate().cancel();
            app.view.setAlpha(1);
            app.view.setTranslationX(0);
            boolean on = chosen.contains(app.name);
            app.icon.mark(on);
            int order;
            if (on) {
                order = picked++;
                selected.addView(app.view, new LayoutParams(cell, -2));
            } else {
                if (free % columns == 0) {
                    row = new LinearLayout(getContext());
                    grid.addView(row);
                }
                order = chosen.size() + free++;
                row.addView(app.view, new LayoutParams(cell, -2));
            }
            if (animate) slide(app.view, order);
        }
        if (picked == 0) selected.addView(hint);
    }

    private void slide(View view, int order) {
        view.setAlpha(0);
        view.setTranslationX(-Style.dp(getContext(), 40));
        view.animate().alpha(1).translationX(0).setStartDelay(Math.min(order, 30) * 30L)
            .setDuration(240).setInterpolator(new DecelerateInterpolator());
    }

    private void title(String value) {
        TextView view = Style.text(getContext(), value, 10, Style.TEAL);
        view.setLetterSpacing(0.08f);
        view.setPadding(0, Style.dp(getContext(), 10), 0, Style.dp(getContext(), 6));
        addView(view);
    }

    private boolean failed(String output) {
        if (!output.startsWith("Lỗi")) return false;
        Toast.makeText(getContext(), output, Toast.LENGTH_SHORT).show();
        return true;
    }
}

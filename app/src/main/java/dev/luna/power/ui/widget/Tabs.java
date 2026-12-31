package dev.luna.power.ui.widget;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.IntConsumer;

import dev.luna.power.ui.theme.Style;

public class Tabs extends LinearLayout {
    private final TextView[] titles;
    private final View[] pages;
    private final IntConsumer changed;

    public Tabs(Context context, String[] names, int selected, IntConsumer changed, View... pages) {
        super(context);
        setOrientation(VERTICAL);
        this.pages = pages;
        this.changed = changed;
        titles = new TextView[names.length];
        LinearLayout bar = new LinearLayout(context);
        int inset = Style.dp(context, 2);
        bar.setPadding(inset, inset, inset, inset);
        bar.setBackground(Style.glass(context, false));
        LayoutParams top = new LayoutParams(-1, -2);
        top.bottomMargin = Style.dp(context, 10);
        addView(bar, top);
        FrameLayout stack = new FrameLayout(context);
        addView(stack, new LayoutParams(-1, -2));
        for (int index = 0; index < names.length; index++) {
            int page = index;
            titles[index] = Style.text(context, names[index], 12, Style.WHITE);
            titles[index].setGravity(Gravity.CENTER);
            Style.pressable(titles[index], () -> select(page));
            bar.addView(titles[index], new LayoutParams(0, Style.dp(context, 28), 1));
            stack.addView(pages[index], -1, -2);
        }
        select(selected);
    }

    private void select(int page) {
        changed.accept(page);
        for (int index = 0; index < pages.length; index++) {
            boolean active = index == page;
            pages[index].setVisibility(active ? VISIBLE : INVISIBLE);
            titles[index].setBackground(active ? Style.glass(getContext(), true) : null);
            titles[index].setTextColor(active ? Style.WHITE : 0xAAFFFFFF);
        }
    }
}

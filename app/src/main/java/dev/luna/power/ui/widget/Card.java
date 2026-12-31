package dev.luna.power.ui.widget;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import dev.luna.power.ui.theme.Style;

public class Card extends LinearLayout {
    public static final int ROW = 34;

    public Card(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setBackground(Style.glass(context, false));
        GradientDrawable rule = new GradientDrawable();
        rule.setColor(0x1FFFFFFF);
        rule.setSize(0, 1);
        setDividerDrawable(rule);
        setShowDividers(SHOW_DIVIDER_MIDDLE);
    }

    public LinearLayout line(String name, View control) {
        LinearLayout line = new LinearLayout(getContext());
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(Style.dp(getContext(), 9), 0, Style.dp(getContext(), 9), 0);
        line.addView(Style.text(getContext(), name, 12, Style.WHITE), new LayoutParams(0, -2, 1));
        line.addView(control, new LayoutParams(-2, -2));
        addView(line, new LayoutParams(-1, Style.dp(getContext(), ROW)));
        return line;
    }
}

package dev.luna.power.ui.panel;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.luna.power.ui.theme.Style;

public class Panel extends LinearLayout {
    Panel(Context context, String title, int color) {
        super(context);
        setOrientation(VERTICAL);
        int pad = Style.dp(context, 12);
        setPadding(pad, pad, pad, pad);
        setBackground(Style.box(context, Style.BACK, color));
        text(title, 16, color);
    }

    TextView text(String value, int size, int color) {
        TextView view = Style.text(getContext(), value, size, color);
        addView(view);
        return view;
    }

    TextView button(String value, Runnable action) {
        TextView view = text(value, 13, 0xFFFFFFFF);
        int pad = Style.dp(getContext(), 10);
        view.setPadding(pad, pad, pad, pad);
        ((LayoutParams) view.getLayoutParams()).topMargin = pad;
        mark(view, false);
        view.setOnClickListener(clicked -> action.run());
        return view;
    }

    void mark(TextView view, boolean active) {
        view.setBackground(Style.box(getContext(), active ? 0x66FF2E63 : Style.CARD, active ? Style.HOT : 0x44FFFFFF));
    }
}

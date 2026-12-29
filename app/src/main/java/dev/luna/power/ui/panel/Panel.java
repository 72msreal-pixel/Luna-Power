package dev.luna.power.ui.panel;

import android.content.Context;
import android.content.res.Configuration;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.theme.WingShape;
import dev.luna.power.ui.widget.Gauge;

public class Panel extends LinearLayout {
    final Gauge gauge;
    final LinearLayout cards;
    final TextView caption;

    Panel(Context context, String unit, boolean right) {
        super(context);
        boolean wide = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        setOrientation(wide ? HORIZONTAL : VERTICAL);
        setGravity(Gravity.CENTER);
        setBackground(new WingShape(context, right));
        int pad = Style.dp(context, 10), edge = Style.dp(context, 34);
        setPadding(right ? edge : pad, pad * 3, right ? pad : edge, pad);

        cards = column();
        ScrollView scroll = new ScrollView(context);
        scroll.addView(cards);
        LinearLayout meter = column();
        gauge = new Gauge(context, unit);
        meter.addView(gauge, new LayoutParams(-1, Style.dp(context, 110)));
        caption = Style.text(context, "", 11, Style.TEAL);
        caption.setGravity(Gravity.CENTER);
        meter.addView(caption);

        View[] parts = right && wide ? new View[]{meter, scroll} : wide ? new View[]{scroll, meter} : new View[]{meter, scroll};
        for (View part : parts)
            addView(part, wide ? new LayoutParams(0, -2, 1) : new LayoutParams(-1, part == scroll ? 0 : -2, part == scroll ? 1 : 0));
    }

    private LinearLayout column() {
        LinearLayout column = new LinearLayout(getContext());
        column.setOrientation(VERTICAL);
        return column;
    }

    void add(View view, int height) {
        LayoutParams params = new LayoutParams(-1, height < 0 ? height : Style.dp(getContext(), height));
        params.topMargin = Style.dp(getContext(), 8);
        cards.addView(view, params);
    }

    TextView button(String value, Runnable action) {
        TextView view = Style.text(getContext(), value, 13, Style.WHITE);
        view.setGravity(Gravity.CENTER);
        view.setBackground(Style.glass(getContext(), false));
        view.setOnClickListener(clicked -> action.run());
        add(view, 46);
        return view;
    }
}

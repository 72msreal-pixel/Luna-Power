package dev.luna.power.ui.panel;

import android.content.Context;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import dev.luna.power.core.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.theme.WingShape;
import dev.luna.power.ui.widget.Gauge;

public class Panel extends LinearLayout {
    public final Gauge gauge;
    final LinearLayout cards;

    Panel(Context context, String name, String unit, boolean right) {
        super(context);
        setGravity(Gravity.CENTER_VERTICAL);
        setBackground(new WingShape(context, right));
        int pad = Style.dp(context, 8), edge = Style.dp(context, 44);
        setPadding(right ? edge : pad, pad, right ? pad : edge, pad);

        cards = new LinearLayout(context);
        cards.setOrientation(VERTICAL);
        cards.setGravity(Gravity.CENTER);
        gauge = new Gauge(context, name, unit);
        if (!right) addView(cards, new LayoutParams(0, -1, 1.2f));
        addView(gauge, new LayoutParams(0, Style.dp(context, 250), 1));
        if (right) addView(cards, new LayoutParams(0, -1, 1.2f));
    }

    TextView tile(LinearLayout parent, String value, int icon, Runnable action) {
        TextView view = Style.text(getContext(), value, 11, Style.WHITE);
        view.setGravity(Gravity.CENTER);
        view.setCompoundDrawablesWithIntrinsicBounds(0, icon, 0, 0);
        view.setPadding(0, Style.dp(getContext(), 10), 0, 0);
        view.setBackground(Style.glass(getContext(), false));
        Style.pressable(view, action);
        LayoutParams params = new LayoutParams(0, Style.dp(getContext(), 66), 1);
        int gap = Style.dp(getContext(), 3);
        params.setMargins(gap, gap, gap, gap);
        parent.addView(view, params);
        return view;
    }

    LinearLayout row() {
        LinearLayout row = new LinearLayout(getContext());
        cards.addView(row, new LayoutParams(-1, -2));
        return row;
    }

    void run(String command, Runnable after) {
        Shell.perf(command, output -> {
            Toast.makeText(getContext(), output, Toast.LENGTH_SHORT).show();
            after.run();
        });
    }
}

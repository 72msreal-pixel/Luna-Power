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
    final LinearLayout cards, header;

    Panel(Context context, String name, String unit, boolean right, int width) {
        super(context);
        setOrientation(VERTICAL);
        setBackground(new WingShape(context, right));
        int pad = Style.dp(context, 20), edge = width / 5;
        setPadding(right ? edge : pad, pad, right ? pad : edge, pad);

        header = new LinearLayout(context);
        header.setGravity((right ? Gravity.END : Gravity.START) | Gravity.CENTER_VERTICAL);
        addView(header, new LayoutParams(-1, Style.dp(context, 40)));

        LinearLayout body = new LinearLayout(context);
        body.setGravity(Gravity.CENTER_VERTICAL);
        addView(body, new LayoutParams(-1, 0, 1));
        cards = new LinearLayout(context);
        cards.setOrientation(VERTICAL);
        gauge = new Gauge(context, name, unit);
        body.addView(gauge, new LayoutParams(0, Style.dp(context, 140), 1));
        body.addView(cards, right ? -1 : 0, new LayoutParams(Style.dp(context, 126), -2));
    }

    TextView tile(LinearLayout parent, String value, int icon, Runnable action) {
        TextView view = Style.text(getContext(), value, 11, Style.WHITE);
        view.setGravity(Gravity.CENTER);
        view.setCompoundDrawablesWithIntrinsicBounds(0, icon, 0, 0);
        view.setPadding(0, Style.dp(getContext(), 8), 0, 0);
        view.setBackground(Style.glass(getContext(), false));
        Style.pressable(view, action);
        LayoutParams params = new LayoutParams(0, Style.dp(getContext(), 58), 1);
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

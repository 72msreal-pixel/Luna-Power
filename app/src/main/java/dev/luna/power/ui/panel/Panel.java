package dev.luna.power.ui.panel;

import android.content.Context;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.anim.Loop;
import dev.luna.power.ui.overlay.Notice;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.theme.Wing;
import dev.luna.power.ui.widget.Gauge;

public class Panel extends LinearLayout {
    public final Gauge gauge;
    final LinearLayout cards, header;
    private final Loop motion = new Loop(this::tick);

    Panel(Context context, String name, String unit, boolean right, int width) {
        super(context);
        setOrientation(VERTICAL);
        setBackground(new Wing(context, right, motion));
        int pad = Style.dp(context, 20), edge = width / 5;
        setPadding(right ? edge : pad, pad, right ? pad : edge, pad);

        header = new LinearLayout(context);
        header.setGravity((right ? Gravity.END : Gravity.START) | Gravity.CENTER_VERTICAL);
        addView(header, new LayoutParams(-1, Style.dp(context, 40)));

        LinearLayout body = new LinearLayout(context);
        addView(body, new LayoutParams(-1, 0, 1));
        cards = Style.column(context);
        gauge = new Gauge(context, name, unit, motion);
        body.addView(gauge, new LayoutParams(0, Style.dp(context, 130), 1));
        LayoutParams side = new LayoutParams(Style.dp(context, 124), -2);
        side.gravity = Gravity.CENTER_VERTICAL;
        body.addView(cards, right ? -1 : 0, side);
    }

    @Override
    public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        motion.play(visible);
    }

    private void tick() {
        getBackground().invalidateSelf();
        gauge.invalidate();
    }

    ImageView tile(LinearLayout parent, String value, int image, int width, int height, Runnable action) {
        LinearLayout box = Style.column(getContext());
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView view = Style.icon(getContext(), image, value, action);
        box.addView(view, new LayoutParams(Style.dp(getContext(), width), Style.dp(getContext(), height)));
        TextView label = Style.text(getContext(), value, 10, Style.WHITE);
        label.setPadding(0, Style.dp(getContext(), 3), 0, Style.dp(getContext(), 6));
        label.setGravity(Gravity.CENTER);
        box.addView(label);
        parent.addView(box, new LayoutParams(0, -2, 1));
        return view;
    }

    LinearLayout row(LinearLayout parent) {
        LinearLayout row = new LinearLayout(getContext());
        parent.addView(row, new LayoutParams(-1, -2));
        return row;
    }

    void run(String command, Runnable after) {
        Shell.perf(command, output -> {
            Notice.show(getContext(), output);
            after.run();
        });
    }
}

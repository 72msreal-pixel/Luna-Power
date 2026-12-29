package dev.luna.power.ui.panel;

import android.content.Context;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import dev.luna.power.core.loop.Loop;
import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.theme.Wing;
import dev.luna.power.ui.widget.Gauge;

public class Panel extends LinearLayout {
    public final Gauge gauge;
    final LinearLayout cards, header;
    private final Runnable glow = this::invalidate;

    Panel(Context context, String name, String unit, boolean right, int width) {
        super(context);
        setOrientation(VERTICAL);
        setBackground(new Wing(context, right));
        int pad = Style.dp(context, 20), edge = width / 5;
        setPadding(right ? edge : pad, pad, right ? pad : edge, pad);

        header = new LinearLayout(context);
        header.setGravity((right ? Gravity.END : Gravity.START) | Gravity.CENTER_VERTICAL);
        addView(header, new LayoutParams(-1, Style.dp(context, 40)));

        LinearLayout body = new LinearLayout(context);
        addView(body, new LayoutParams(-1, 0, 1));
        cards = new LinearLayout(context);
        cards.setOrientation(VERTICAL);
        gauge = new Gauge(context, name, unit);
        body.addView(gauge, new LayoutParams(0, Style.dp(context, 130), 1));
        LayoutParams side = new LayoutParams(Style.dp(context, 124), -2);
        side.gravity = Gravity.CENTER_VERTICAL;
        body.addView(cards, right ? -1 : 0, side);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        Loop.every(Loop.FRAME, glow);
    }

    @Override
    protected void onDetachedFromWindow() {
        Loop.stop(glow);
        super.onDetachedFromWindow();
    }

    ImageView icon(int image, String label, Runnable action) {
        ImageView view = new ImageView(getContext());
        view.setImageResource(image);
        view.setContentDescription(label);
        view.setScaleType(ImageView.ScaleType.CENTER);
        view.setBackground(Style.glass(getContext(), false));
        Style.pressable(view, action);
        return view;
    }

    ImageView tile(LinearLayout parent, String value, int image, int width, int height, Runnable action) {
        LinearLayout box = new LinearLayout(getContext());
        box.setOrientation(VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView view = icon(image, value, action);
        box.addView(view, new LayoutParams(Style.dp(getContext(), width), Style.dp(getContext(), height)));
        TextView label = Style.text(getContext(), value, 10, Style.WHITE);
        label.setPadding(0, Style.dp(getContext(), 3), 0, Style.dp(getContext(), 6));
        label.setGravity(Gravity.CENTER);
        box.addView(label);
        parent.addView(box, new LayoutParams(0, -2, 1));
        return view;
    }

    LinearLayout row() {
        LinearLayout row = new LinearLayout(getContext());
        cards.addView(row, new LayoutParams(-1, -2));
        return row;
    }

    void highlight(String query, ImageView[] tiles, String... values) {
        Shell.perf(query, current -> {
            for (int index = 0; index < tiles.length; index++)
                tiles[index].setBackground(Style.glass(getContext(), values[index].equals(current)));
        });
    }

    void run(String command, Runnable after) {
        Shell.perf(command, output -> {
            Toast.makeText(getContext(), output, Toast.LENGTH_SHORT).show();
            after.run();
        });
    }
}

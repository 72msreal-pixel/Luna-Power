package dev.luna.power.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import dev.luna.power.R;
import dev.luna.power.core.Shell;

public class PanelView extends LinearLayout {
    private static final String[][] MODES = {
        {"battery", "Tiết kiệm pin"},
        {"balance", "Cân bằng"},
        {"performance", "Hiệu năng"},
        {"extreme", "Tối đa"},
    };

    private final Toggle[] toggles = new Toggle[MODES.length];

    public PanelView(Context context, Runnable onClose) {
        super(context);
        setOrientation(VERTICAL);
        setPadding(dp(10), dp(10), dp(10), dp(4));
        setBackground(Glass.shape(context, 26, Glass.CARD));

        LinearLayout header = row();
        header.setPadding(dp(6), 0, 0, dp(10));
        header.addView(icon(R.drawable.zap), new LayoutParams(dp(22), dp(22)));
        TextView title = label("Luna Power", 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(dp(10), 0, 0, 0);
        header.addView(title, new LayoutParams(0, -2, 1));
        ImageView close = icon(R.drawable.x);
        close.setContentDescription("Tắt bong bóng");
        close.setPadding(dp(8), dp(8), dp(8), dp(8));
        close.setBackground(Glass.shape(context, 16, Glass.ITEM));
        close.setOnClickListener(view -> onClose.run());
        header.addView(close, new LayoutParams(dp(32), dp(32)));
        addView(header);

        for (int index = 0; index < MODES.length; index++) addMode(index);
        highlight();
    }

    private void addMode(int index) {
        LinearLayout item = row();
        item.setPadding(dp(14), dp(11), dp(12), dp(11));
        item.setBackground(Glass.shape(getContext(), 16, Glass.ITEM));
        item.addView(label(MODES[index][1], 14), new LayoutParams(0, -2, 1));
        toggles[index] = new Toggle(getContext());
        item.addView(toggles[index], new LayoutParams(dp(42), dp(22)));
        item.setOnClickListener(view -> Shell.perf(MODES[index][0], output -> {
            Toast.makeText(getContext(), output, Toast.LENGTH_SHORT).show();
            highlight();
        }));
        LayoutParams params = new LayoutParams(-1, -2);
        params.bottomMargin = dp(6);
        addView(item, params);
    }

    private void highlight() {
        Shell.perf("current", current -> {
            for (int index = 0; index < MODES.length; index++)
                toggles[index].set(MODES[index][0].equals(current));
        });
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    private ImageView icon(int resource) {
        ImageView view = new ImageView(getContext());
        view.setImageResource(resource);
        return view;
    }

    private TextView label(String text, int size) {
        TextView view = new TextView(getContext());
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        return view;
    }

    private int dp(int value) {
        return Glass.dp(getContext(), value);
    }
}

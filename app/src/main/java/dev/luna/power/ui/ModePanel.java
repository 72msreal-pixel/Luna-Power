package dev.luna.power.ui;

import android.content.Context;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import dev.luna.power.R;
import dev.luna.power.core.Shell;

public class ModePanel extends Card {
    private static final String[][] MODES = {
        {"battery", "Tiết kiệm pin"},
        {"balance", "Cân bằng"},
        {"performance", "Hiệu năng"},
        {"extreme", "Tối đa"},
    };

    private final Toggle[] toggles = new Toggle[MODES.length];

    public ModePanel(Context context, Runnable onClose) {
        super(context);
        ImageView close = icon(R.drawable.x);
        close.setContentDescription("Tắt bong bóng");
        close.setPadding(dp(7), dp(7), dp(7), dp(7));
        close.setBackground(Glass.shape(context, 15, Glass.ITEM));
        close.setOnClickListener(view -> onClose.run());
        header(R.drawable.zap, "Luna Power").addView(close, new LayoutParams(dp(30), dp(30)));

        for (int index = 0; index < MODES.length; index++) addMode(index);
        highlight();
    }

    private void addMode(int index) {
        LinearLayout item = item(HORIZONTAL);
        item.addView(label(MODES[index][1], 13), new LayoutParams(0, -2, 1));
        toggles[index] = new Toggle(getContext());
        item.addView(toggles[index], new LayoutParams(dp(42), dp(22)));
        item.setOnClickListener(view -> Shell.perf(MODES[index][0], output -> {
            toast(output);
            highlight();
        }));
    }

    private void highlight() {
        Shell.perf("current", current -> {
            for (int index = 0; index < MODES.length; index++)
                toggles[index].set(MODES[index][0].equals(current));
        });
    }

    private void toast(String text) {
        Toast.makeText(getContext(), text, Toast.LENGTH_SHORT).show();
    }
}

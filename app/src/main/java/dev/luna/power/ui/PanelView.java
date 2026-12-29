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
        {"battery", "Tiết kiệm pin", "Mát máy, lâu hết pin"},
        {"balance", "Cân bằng", "Thiết lập gốc"},
        {"performance", "Hiệu năng", "Phản hồi nhanh"},
        {"extreme", "Tối đa", "Xung cao, máy nóng"},
    };

    private final LinearLayout[] tiles = new LinearLayout[MODES.length];
    private final TextView info;
    private final Runnable monitor = new Runnable() {
        @Override
        public void run() {
            Shell.perf("info", output -> info.setText(output.replace(";", "\n").trim()));
            postDelayed(this, 2500);
        }
    };

    public PanelView(Context context, Runnable onClose) {
        super(context);
        setOrientation(VERTICAL);
        setPadding(dp(14), dp(12), dp(14), dp(14));
        setBackground(Glass.shape(context, 28, 0xD9262040, 0xD90F1A26));

        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = label("Luna Power", 18, 1);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LayoutParams(0, -2, 1));
        ImageView close = new ImageView(context);
        close.setImageResource(R.drawable.x);
        close.setContentDescription("Tắt bong bóng");
        close.setPadding(dp(8), dp(8), dp(8), dp(8));
        close.setBackground(Glass.shape(context, 17, 0x33FFFFFF, 0x14FFFFFF));
        close.setOnClickListener(view -> onClose.run());
        header.addView(close, new LayoutParams(dp(34), dp(34)));
        addView(header);

        LinearLayout row = null;
        for (int index = 0; index < MODES.length; index++) {
            if (index % 2 == 0) {
                row = new LinearLayout(context);
                addView(row);
            }
            tiles[index] = tile(MODES[index]);
            LayoutParams params = new LayoutParams(0, -1, 1);
            params.setMargins(dp(4), dp(8), dp(4), 0);
            row.addView(tiles[index], params);
        }

        info = label("", 11, 0.7f);
        info.setTypeface(Typeface.MONOSPACE);
        info.setPadding(dp(4), dp(12), dp(4), 0);
        addView(info);
        highlight();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        post(monitor);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(monitor);
        super.onDetachedFromWindow();
    }

    private LinearLayout tile(String[] mode) {
        LinearLayout tile = new LinearLayout(getContext());
        tile.setOrientation(VERTICAL);
        tile.setPadding(dp(12), dp(10), dp(12), dp(10));
        paint(tile, false);
        tile.addView(label(mode[1], 14, 1));
        tile.addView(label(mode[2], 11, 0.65f));
        tile.setOnClickListener(view -> {
            view.setScaleX(0.93f);
            view.setScaleY(0.93f);
            view.animate().scaleX(1).scaleY(1).setDuration(200);
            Shell.perf(mode[0], output -> {
                Toast.makeText(getContext(), output, Toast.LENGTH_SHORT).show();
                highlight();
            });
        });
        return tile;
    }

    private void highlight() {
        Shell.perf("current", current -> {
            for (int index = 0; index < MODES.length; index++)
                paint(tiles[index], MODES[index][0].equals(current));
        });
    }

    private void paint(LinearLayout tile, boolean active) {
        tile.setBackground(Glass.shape(getContext(), 18,
            active ? 0xCC8F7BFF : 0x26FFFFFF, active ? 0x995B3FD6 : 0x0DFFFFFF));
    }

    private TextView label(String text, int size, float alpha) {
        TextView view = new TextView(getContext());
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        view.setAlpha(alpha);
        return view;
    }

    private int dp(int value) {
        return Glass.dp(getContext(), value);
    }
}

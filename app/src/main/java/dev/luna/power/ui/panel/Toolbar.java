package dev.luna.power.ui.panel;

import android.content.Context;
import android.widget.ImageView;
import android.widget.LinearLayout;

import dev.luna.power.R;
import dev.luna.power.ui.theme.Style;

public class Toolbar extends LinearLayout {
    public Toolbar(Context context, Runnable hide, Runnable exit) {
        super(context);
        add(R.drawable.hide, "Ẩn bảng", hide);
        add(R.drawable.leave, "Tắt bong bóng", exit);
    }

    private void add(int icon, String label, Runnable action) {
        ImageView view = new ImageView(getContext());
        view.setImageResource(icon);
        view.setContentDescription(label);
        view.setScaleType(ImageView.ScaleType.CENTER);
        view.setBackground(Style.glass(getContext(), true));
        Style.pressable(view, action);
        LayoutParams params = new LayoutParams(Style.dp(getContext(), 44), Style.dp(getContext(), 44));
        params.setMargins(Style.dp(getContext(), 4), Style.dp(getContext(), 4), Style.dp(getContext(), 4), 0);
        addView(view, params);
    }
}

package dev.luna.power.ui;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ScrollView;

public class GameMenu extends FrameLayout {
    private final View left, right;
    private final int width;

    public GameMenu(Context context, Runnable onDismiss, Runnable onClose) {
        super(context);
        width = Math.min(Glass.dp(context, 230),
            context.getResources().getDisplayMetrics().widthPixels / 2 - Glass.dp(context, 16));
        setBackgroundColor(0x55000000);
        setOnClickListener(view -> onDismiss.run());
        left = side(new ModePanel(context, onClose), Gravity.START);
        right = side(new StatsPanel(context), Gravity.END);
        offset(left, -1);
        offset(right, 1);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        setAlpha(0);
        animate().alpha(1).setDuration(180);
        slide(left, 0);
        slide(right, 0);
    }

    public void dismiss(Runnable end) {
        setOnClickListener(null);
        slide(left, -1);
        slide(right, 1);
        animate().alpha(0).setDuration(200).withEndAction(end);
    }

    private View side(View panel, int edge) {
        ScrollView holder = new ScrollView(getContext());
        holder.addView(panel);
        LayoutParams params = new LayoutParams(width, -2, edge | Gravity.CENTER_VERTICAL);
        int margin = Glass.dp(getContext(), 8);
        params.setMargins(margin, margin, margin, margin);
        addView(holder, params);
        return holder;
    }

    private void offset(View side, int direction) {
        side.setTranslationX(direction * (width + Glass.dp(getContext(), 24)));
    }

    private void slide(View side, int direction) {
        side.animate().translationX(direction * (width + Glass.dp(getContext(), 24)))
            .setDuration(240).setInterpolator(new DecelerateInterpolator());
    }
}

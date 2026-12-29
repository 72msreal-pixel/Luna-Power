package dev.luna.power.ui.panel;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.luna.power.R;
import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Toggle;

class GamePage extends LinearLayout {
    private static final int ROW = 34, VISIBLE_SCALES = 4;
    private static final String[] SCALES = {"100", "90", "80", "70", "60", "50", "40", "30"};

    private final Panel panel;
    private final Toggle keep, clean, smooth;
    private final TextView value;
    private PopupWindow menu;
    private String scale = "100";
    private int changes;

    GamePage(Context context, Panel panel, Runnable pick) {
        super(context);
        this.panel = panel;
        setOrientation(VERTICAL);
        keep = new Toggle(context);
        clean = new Toggle(context);
        smooth = new Toggle(context);
        value = Style.text(context, "", 12, Style.TEAL);
        value.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.down, 0);
        value.setCompoundDrawablePadding(Style.dp(context, 2));
        value.setGravity(Gravity.CENTER_VERTICAL);
        show(scale);

        line(card(null, 0), "Thêm app", Style.image(context, R.drawable.plus), pick);
        line(card("GAME ĐANG MỞ", 6), "Độ nét", value, this::dropdown);

        LinearLayout all = card("MỌI APP ĐÃ THÊM", 6);
        line(all, "Giữ nền", keep, () -> flip(keep, "gamekeep"));
        divider(all);
        line(all, "Dọn khi vào", clean, () -> flip(clean, "gameclean"));
        divider(all);
        line(all, "Vuốt mượt", smooth, () -> flip(smooth, "gamesmooth"));
    }

    void refresh() {
        int seen = changes;
        Shell.perf("gamestate", output -> {
            if (seen != changes || !output.matches("[01] [01] [01] \\d+ [01]")) return;
            String[] parts = output.split(" ");
            keep.set(parts[1].equals("1"));
            clean.set(parts[2].equals("1"));
            show(parts[3]);
            smooth.set(parts[4].equals("1"));
        });
    }

    private void show(String scale) {
        this.scale = scale;
        value.setText(scale + "%");
    }

    private void flip(Toggle toggle, String command) {
        toggle.set(!toggle.isOn());
        send(command + (toggle.isOn() ? " 1" : " 0"));
    }

    private void send(String command) {
        changes++;
        panel.run(command, this::refresh);
    }

    private LinearLayout card(String title, int gap) {
        if (title != null) {
            TextView caption = Style.caption(getContext(), title, 9);
            caption.setPadding(Style.dp(getContext(), 2), Style.dp(getContext(), gap), 0, Style.dp(getContext(), 4));
            addView(caption);
        }
        LinearLayout card = Style.column(getContext());
        card.setBackground(Style.glass(getContext(), false));
        addView(card, new LayoutParams(-1, -2));
        return card;
    }

    private void line(LinearLayout card, String name, View control, Runnable action) {
        LinearLayout line = new LinearLayout(getContext());
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(Style.dp(getContext(), 9), 0, Style.dp(getContext(), 9), 0);
        line.addView(Style.text(getContext(), name, 12, Style.WHITE), new LayoutParams(0, -2, 1));
        line.addView(control, new LayoutParams(-2, -2));
        Style.pressable(line, action);
        card.addView(line, new LayoutParams(-1, Style.dp(getContext(), ROW)));
    }

    private void divider(LinearLayout card) {
        View divider = new View(getContext());
        divider.setBackgroundColor(0x1FFFFFFF);
        card.addView(divider, new LayoutParams(-1, 1));
    }

    private void dropdown() {
        Context context = getContext();
        View anchor = (View) value.getParent().getParent();
        LinearLayout list = Style.column(context);
        ScrollView scroll = new ScrollView(context);
        scroll.setBackground(Style.popup(context));
        scroll.setClipToOutline(true);
        scroll.addView(list);

        int height = Style.dp(context, ROW) * VISIBLE_SCALES + VISIBLE_SCALES - 1;
        menu = new PopupWindow(scroll, anchor.getWidth(), height);
        menu.setOutsideTouchable(true);
        for (String option : SCALES) {
            if (list.getChildCount() > 0) divider(list);
            line(list, option + "%", Style.image(context, option.equals(scale) ? R.drawable.check : 0), () -> {
                menu.dismiss();
                show(option);
                send("gamescale " + option);
            });
        }
        menu.showAsDropDown(anchor, 0, Style.dp(context, 4));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refresh();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (menu != null) menu.dismiss();
        super.onDetachedFromWindow();
    }
}

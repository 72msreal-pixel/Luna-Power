package dev.luna.power.ui.panel;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Toggle;

class GamePage extends LinearLayout {
    private static final int VISIBLE_SCALES = 4;
    private static final String[] SCALES = {"100", "90", "80", "70", "60", "50", "40", "30"};

    private final Panel panel;
    private final Toggle keep, clean;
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
        value = Style.text(context, "", 12, Style.TEAL);
        show(scale);

        line(card(null, 0), "Thêm app", Style.text(context, "＋", 16, Style.TEAL), pick);
        line(card("GAME ĐANG MỞ", 10), "Độ nét", value, this::dropdown);

        LinearLayout all = card("MỌI APP ĐÃ THÊM", 10);
        line(all, "Giữ nền", keep, () -> flip(keep, "gamekeep"));
        divider(all);
        line(all, "Dọn khi vào", clean, () -> flip(clean, "gameclean"));
    }

    void refresh() {
        int seen = changes;
        Shell.perf("gamestate", output -> {
            if (seen != changes || !output.matches("[01] [01] [01] \\d+")) return;
            String[] parts = output.split(" ");
            keep.set(parts[1].equals("1"));
            clean.set(parts[2].equals("1"));
            show(parts[3]);
        });
    }

    private void show(String scale) {
        this.scale = scale;
        value.setText(scale + "% ▾");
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
            TextView caption = Style.text(getContext(), title, 9, Style.TEAL);
            caption.setLetterSpacing(0.08f);
            caption.setPadding(Style.dp(getContext(), 2), Style.dp(getContext(), gap), 0, Style.dp(getContext(), 4));
            addView(caption);
        }
        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(VERTICAL);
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
        card.addView(line, new LayoutParams(-1, Style.dp(getContext(), 38)));
    }

    private void divider(LinearLayout card) {
        View divider = new View(getContext());
        divider.setBackgroundColor(0x1FFFFFFF);
        card.addView(divider, new LayoutParams(-1, 1));
    }

    private void dropdown() {
        Context context = getContext();
        View anchor = (View) value.getParent();
        int item = Style.dp(context, 32), side = Style.dp(context, 9);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(VERTICAL);
        ScrollView scroll = new ScrollView(context);
        scroll.setBackground(Style.popup(context));
        scroll.setClipToOutline(true);
        scroll.addView(list);

        menu = new PopupWindow(scroll, anchor.getWidth(), item * VISIBLE_SCALES + VISIBLE_SCALES - 1);
        menu.setOutsideTouchable(true);
        for (String option : SCALES) {
            boolean current = option.equals(scale);
            TextView view = Style.text(context, option + "%", 12, current ? Style.TEAL : Style.WHITE);
            view.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            view.setPadding(side, 0, side, 0);
            if (current) view.setBackgroundColor(0x1FFFFFFF);
            Style.pressable(view, () -> {
                menu.dismiss();
                show(option);
                send("gamescale " + option);
            });
            if (list.getChildCount() > 0) divider(list);
            list.addView(view, new LayoutParams(-1, item));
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

package dev.luna.power.ui.panel;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Toggle;

class GamePage extends LinearLayout {
    private static final String[] SCALES = {"100", "80", "70", "60"};

    private final Panel panel;
    private final Toggle keep, clean;
    private boolean added;
    private final TextView value;
    private PopupWindow menu;
    private String scale = "100";

    GamePage(Context context, Panel panel, Runnable pick) {
        super(context);
        this.panel = panel;
        setOrientation(VERTICAL);
        keep = new Toggle(context);
        clean = new Toggle(context);
        value = Style.text(context, "100% ▾", 12, Style.TEAL);

        line(card(null, 0), "Thêm app", Style.text(context, "＋", 16, Style.TEAL), pick);
        line(card("GAME ĐANG MỞ", 10), "Độ nét", value, this::dropdown);

        LinearLayout all = card("MỌI APP ĐÃ THÊM", 10);
        line(all, "Giữ nền", keep, () -> send("gamekeep"));
        divider(all);
        line(all, "Dọn khi vào", clean, () -> send("gameclean"));
    }

    void refresh() {
        Shell.perf("gamestate", output -> {
            if (!output.matches("[01] [01] [01] \\d+")) return;
            String[] parts = output.split(" ");
            added = parts[0].equals("1");
            keep.set(parts[1].equals("1"));
            clean.set(parts[2].equals("1"));
            scale = parts[3];
            value.setText(scale + "% ▾");
        });
    }

    private void send(String command) {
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
        if (!added) {
            Toast.makeText(context, "Hãy thêm app đang mở trước", Toast.LENGTH_SHORT).show();
            return;
        }
        int width = Style.dp(context, 74), item = Style.dp(context, 30), pad = Style.dp(context, 4);
        LinearLayout list = new LinearLayout(context);
        list.setOrientation(VERTICAL);
        list.setPadding(pad, pad, pad, pad);
        GradientDrawable back = new GradientDrawable();
        back.setColor(0xF81B1736);
        back.setCornerRadius(Style.dp(context, 8));
        back.setStroke(Style.dp(context, 1), Style.TEAL);
        list.setBackground(back);

        menu = new PopupWindow(list, width, item * SCALES.length + pad * 2);
        menu.setOutsideTouchable(true);
        for (String option : SCALES) {
            TextView view = Style.text(context, option + "%", 12, Style.WHITE);
            view.setGravity(Gravity.CENTER);
            if (option.equals(scale)) view.setBackground(Style.glass(context, true));
            Style.pressable(view, () -> {
                menu.dismiss();
                send("gamescale " + option);
            });
            list.addView(view, new LayoutParams(-1, item));
        }
        View anchor = (View) value.getParent();
        menu.showAsDropDown(anchor, anchor.getWidth() - width, 0);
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

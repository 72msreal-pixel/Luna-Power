package dev.luna.power.ui.panel;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Toggle;

class GamePage extends LinearLayout {
    private static final String[] SCALES = {"100", "80", "70", "60"};

    private final Panel panel;
    private final Toggle keep, clean;
    private final TextView value;
    private final LinearLayout options;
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
        LinearLayout open = card("GAME ĐANG MỞ", 10);
        line(open, "Độ nét", value, this::dropdown);
        options = options(open);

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

    private LinearLayout options(LinearLayout card) {
        Context context = getContext();
        LinearLayout row = new LinearLayout(context);
        int pad = Style.dp(context, 4);
        row.setPadding(pad, 0, pad, pad);
        row.setVisibility(GONE);
        for (String option : SCALES) {
            TextView view = Style.text(context, option, 11, Style.WHITE);
            view.setGravity(Gravity.CENTER);
            Style.pressable(view, () -> {
                row.setVisibility(GONE);
                show(option);
                send("gamescale " + option);
            });
            row.addView(view, new LayoutParams(0, Style.dp(context, 28), 1));
        }
        card.addView(row);
        return row;
    }

    private void dropdown() {
        for (int index = 0; index < SCALES.length; index++)
            options.getChildAt(index).setBackground(SCALES[index].equals(scale) ? Style.glass(getContext(), true) : null);
        options.setVisibility(options.getVisibility() == VISIBLE ? GONE : VISIBLE);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refresh();
    }
}

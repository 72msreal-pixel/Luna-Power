package dev.luna.power.ui.panel;

import android.content.Context;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.function.Function;

import dev.luna.power.R;
import dev.luna.power.core.root.Shell;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Card;
import dev.luna.power.ui.widget.Toggle;

class GamePage extends LinearLayout {
    private static final int VISIBLE_SCALES = 4;

    /** A per-game value picked from a drop-down. */
    private final class Choice {
        final TextView view = Style.text(getContext(), "", 12, Style.TEAL);
        final String command;
        final String[] options;
        final Function<String, String> label;
        String current;

        Choice(String command, Function<String, String> label, String... options) {
            this.command = command;
            this.label = label;
            this.options = options;
            view.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.down, 0);
            view.setCompoundDrawablePadding(Style.dp(getContext(), 2));
            view.setGravity(Gravity.CENTER_VERTICAL);
            show("100");
        }

        void show(String option) {
            current = option;
            view.setText(label.apply(option));
        }
    }

    private final Panel panel;
    private final Toggle keep, clean;
    private final Choice scale, gain;
    private final ImageView add;
    private View menu;
    private int changes;

    GamePage(Context context, Panel panel, Runnable pick) {
        super(context);
        this.panel = panel;
        setOrientation(VERTICAL);
        keep = new Toggle(context);
        clean = new Toggle(context);
        scale = new Choice("gamescale", percent -> percent + "%",
            "100", "90", "80", "70", "60", "50", "40", "30");
        gain = new Choice("gamegain", percent -> percent.equals("100") ? "Tắt" : "x" + Integer.parseInt(percent) / 100f,
            "100", "120", "140", "160", "200", "250", "300");

        add = Style.image(context, R.drawable.plus);
        line(card(null, 0), "Thêm app", add, pick);
        Card game = card("GAME ĐANG MỞ", 6);
        line(game, "Độ nét", scale.view, () -> dropdown(scale));
        line(game, "Bù vuốt", gain.view, () -> dropdown(gain));

        Card all = card("MỌI APP ĐÃ THÊM", 6);
        line(all, "Giữ nền", keep, () -> flip(keep, "gamekeep"));
        line(all, "Dọn khi vào", clean, () -> flip(clean, "gameclean"));
    }

    void refresh() {
        int seen = changes;
        Shell.perf("gamestate", output -> {
            if (seen != changes || !output.matches("[01] [01] [01] \\d+ \\d+")) return;
            String[] parts = output.split(" ");
            keep.set(parts[1].equals("1"));
            clean.set(parts[2].equals("1"));
            scale.show(parts[3]);
            gain.show(parts[4]);
        });
    }

    void picking(boolean on) {
        add.setImageResource(on ? R.drawable.minus : R.drawable.plus);
    }

    private void flip(Toggle toggle, String command) {
        toggle.set(!toggle.isOn());
        send(command + (toggle.isOn() ? " 1" : " 0"));
    }

    private void send(String command) {
        changes++;
        panel.run(command, this::refresh);
    }

    private Card card(String title, int gap) {
        if (title != null) {
            TextView caption = Style.caption(getContext(), title, 9);
            caption.setPadding(Style.dp(getContext(), 2), Style.dp(getContext(), gap), 0, Style.dp(getContext(), 4));
            addView(caption);
        }
        Card card = new Card(getContext());
        addView(card, new LayoutParams(-1, -2));
        return card;
    }

    private void line(Card card, String name, View control, Runnable action) {
        Style.pressable(card.line(name, control), action);
    }

    private void dropdown(Choice choice) {
        Context context = getContext();
        View anchor = (View) choice.view.getParent();
        Card list = new Card(context);
        list.setBackground(null);
        ScrollView scroll = new ScrollView(context);
        scroll.setBackground(Style.popup(context));
        scroll.setClipToOutline(true);
        scroll.addView(list);

        int height = Style.dp(context, Card.ROW) * VISIBLE_SCALES + VISIBLE_SCALES - 1;
        closeMenu();
        for (String option : choice.options) {
            line(list, choice.label.apply(option), Style.image(context, option.equals(choice.current) ? R.drawable.check : 0), () -> {
                closeMenu();
                choice.show(option);
                send(choice.command + " " + option);
            });
        }

        FrameLayout root = (FrameLayout) getRootView();
        // Not getLocationInWindow: the pressed row is still scaled to 88% here, which shifts it.
        Rect spot = new Rect(0, 0, anchor.getWidth(), anchor.getHeight());
        root.offsetDescendantRectToMyCoords(anchor, spot);
        int gap = Style.dp(context, 4), below = spot.bottom + gap;

        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(anchor.getWidth(), height);
        place.leftMargin = spot.left;
        place.topMargin = below + height <= root.getHeight() ? below : Math.max(0, spot.top - height - gap);

        FrameLayout shade = new FrameLayout(context);
        shade.setOnClickListener(view -> closeMenu());
        shade.addView(scroll, place);
        root.addView(shade, -1, -1);
        menu = shade;
    }

    private void closeMenu() {
        if (menu == null) return;
        ((ViewGroup) menu.getParent()).removeView(menu);
        menu = null;
    }

    @Override
    public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible) refresh();
        else post(this::closeMenu);
    }
}

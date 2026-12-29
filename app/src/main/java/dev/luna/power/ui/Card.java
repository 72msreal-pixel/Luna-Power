package dev.luna.power.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class Card extends LinearLayout {
    public Card(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setClickable(true);
        setPadding(dp(10), dp(10), dp(10), dp(8));
        setBackground(Glass.shape(context, 22, Glass.CARD));
    }

    LinearLayout header(int resource, String text) {
        LinearLayout header = row();
        header.setPadding(dp(4), 0, 0, dp(8));
        header.addView(icon(resource), new LayoutParams(dp(20), dp(20)));
        TextView title = label(text, 15);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(dp(8), 0, 0, 0);
        header.addView(title, new LayoutParams(0, -2, 1));
        addView(header);
        return header;
    }

    LinearLayout item(int orientation) {
        LinearLayout item = row();
        item.setOrientation(orientation);
        item.setPadding(dp(12), dp(9), dp(10), dp(9));
        item.setBackground(Glass.shape(getContext(), 14, Glass.ITEM));
        LayoutParams params = new LayoutParams(-1, -2);
        params.bottomMargin = dp(6);
        addView(item, params);
        return item;
    }

    ImageView icon(int resource) {
        ImageView view = new ImageView(getContext());
        view.setImageResource(resource);
        return view;
    }

    TextView label(String text, int size) {
        TextView view = new TextView(getContext());
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        return view;
    }

    int dp(int value) {
        return Glass.dp(getContext(), value);
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }
}

package dev.luna.power.ui.panel;

import android.content.Context;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.luna.power.core.stats.Thermal;
import dev.luna.power.ui.anim.Ticker;
import dev.luna.power.ui.theme.Style;
import dev.luna.power.ui.widget.Card;

class TempPage extends ScrollView {
    private static final int HOT = 0xFFFFC857;

    private final TextView[] values = new TextView[Thermal.Sensor.values().length];
    private final Ticker monitor = new Ticker(this, 2000, () -> Thermal.read(getContext(), this::show));

    TempPage(Context context) {
        super(context);
        Card card = new Card(context);
        addView(card, -1, -2);
        for (Thermal.Sensor sensor : Thermal.Sensor.values()) {
            TextView value = Style.text(context, "", 12, Style.TEAL);
            values[sensor.ordinal()] = value;
            card.line(sensor.label, value).setVisibility(GONE);
        }
    }

    private void show(float[] temps) {
        for (Thermal.Sensor sensor : Thermal.Sensor.values()) {
            float temp = temps[sensor.ordinal()];
            TextView value = values[sensor.ordinal()];
            ((View) value.getParent()).setVisibility(temp > 0 ? VISIBLE : GONE);
            value.setText(Thermal.format(temp));
            value.setTextColor(temp >= sensor.limit ? HOT : Style.TEAL);
        }
    }

    @Override
    public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        monitor.play(visible);
    }
}

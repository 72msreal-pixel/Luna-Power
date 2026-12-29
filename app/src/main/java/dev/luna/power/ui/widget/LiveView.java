package dev.luna.power.ui.widget;

import android.content.Context;
import android.view.View;

import dev.luna.power.core.loop.Loop;

abstract class LiveView extends View {
    private final Runnable job = this::tick;

    LiveView(Context context) {
        super(context);
    }

    void play(long every) {
        Loop.every(every, job);
    }

    void rest() {
        Loop.stop(job);
    }

    void tick() {
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        rest();
        super.onDetachedFromWindow();
    }
}

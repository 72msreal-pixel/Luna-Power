package dev.luna.power.ui.anim;

import android.content.Context;
import android.os.PowerManager;
import android.view.View;

public final class Ticker implements Runnable {
    private final View view;
    private final long interval;
    private final Runnable task;

    public Ticker(View view, long interval, Runnable task) {
        this.view = view;
        this.interval = interval;
        this.task = task;
    }

    public void play(boolean on) {
        view.removeCallbacks(this);
        if (on) view.post(this);
    }

    @Override
    public void run() {
        Context context = view.getContext();
        if (context.getSystemService(PowerManager.class).isInteractive()) task.run();
        view.postDelayed(this, interval);
    }
}

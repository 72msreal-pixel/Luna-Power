package dev.luna.power.ui.anim;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

public final class Loop implements Runnable {
    private static final long FRAME = 33;
    private static final Handler main = new Handler(Looper.getMainLooper());

    private final Runnable redraw;
    private long played, since;
    private boolean running;

    public Loop(Runnable redraw) {
        this.redraw = redraw;
    }

    public void play(boolean on) {
        if (on == running) return;
        running = on;
        long now = SystemClock.uptimeMillis();
        if (on) {
            since = now;
            main.postDelayed(this, FRAME);
        } else {
            played += now - since;
            main.removeCallbacks(this);
        }
    }

    public float at(long period) {
        long time = running ? played + SystemClock.uptimeMillis() - since : played;
        return time % period / (float) period;
    }

    @Override
    public void run() {
        redraw.run();
        main.postDelayed(this, FRAME);
    }
}

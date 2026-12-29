package dev.luna.power.core.loop;

import android.os.SystemClock;
import android.view.Choreographer;

import java.util.concurrent.CopyOnWriteArrayList;

public final class Loop implements Choreographer.FrameCallback {
    public static final long FRAME = 33, SECOND = 1000;
    private static final long SLACK = 4;
    private static final Loop self = new Loop();

    private final CopyOnWriteArrayList<Job> jobs = new CopyOnWriteArrayList<>();
    private boolean paused;

    private static final class Job {
        final Runnable action;
        final long every;
        long due;

        Job(Runnable action, long every) {
            this.action = action;
            this.every = every;
        }
    }

    public static void every(long every, Runnable action) {
        stop(action);
        self.jobs.add(new Job(action, every));
        self.schedule(0);
    }

    public static void stop(Runnable action) {
        for (Job job : self.jobs)
            if (job.action == action) self.jobs.remove(job);
    }

    public static void pause(boolean paused) {
        self.paused = paused;
        self.schedule(0);
    }

    private void schedule(long delay) {
        Choreographer choreographer = Choreographer.getInstance();
        choreographer.removeFrameCallback(this);
        if (!paused && !jobs.isEmpty()) choreographer.postFrameCallbackDelayed(this, delay);
    }

    @Override
    public void doFrame(long nanos) {
        long now = SystemClock.uptimeMillis(), next = Long.MAX_VALUE;
        for (Job job : jobs) {
            if (now < job.due - SLACK) continue;
            job.due = now + job.every;
            job.action.run();
        }
        for (Job job : jobs) next = Math.min(next, job.due);
        schedule(Math.max(0, next - now - SLACK));
    }
}

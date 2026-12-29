package dev.luna.power.core;

import android.app.ActivityManager;
import android.content.Context;

public class Memory {
    public final float[] history = new float[60];
    public int count;
    private final ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();

    public void sample(Context context) {
        context.getSystemService(ActivityManager.class).getMemoryInfo(info);
        System.arraycopy(history, 1, history, 0, history.length - 1);
        history[history.length - 1] = (info.totalMem - info.availMem) / 1e9f;
        count = Math.min(count + 1, history.length);
    }

    public String summary() {
        return String.format("RAM %.2f / %.1f GB", history[history.length - 1], info.totalMem / 1e9);
    }
}

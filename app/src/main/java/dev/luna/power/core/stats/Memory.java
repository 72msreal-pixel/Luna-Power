package dev.luna.power.core.stats;

public class Memory {
    private static final float GB_PER_KB = 1024 / 1e9f;

    public final float[] history = new float[60];
    public int count;
    private float total;

    public void sample() {
        long ram = Native.ram();
        total = Native.max(ram) * GB_PER_KB;
        System.arraycopy(history, 1, history, 0, history.length - 1);
        history[history.length - 1] = Native.now(ram) * GB_PER_KB;
        count = Math.min(count + 1, history.length);
    }

    public String summary() {
        return String.format("RAM %.2f / %.1f GB", history[history.length - 1], total);
    }
}

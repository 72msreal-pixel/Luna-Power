package dev.luna.power.core.stats;

public final class Native {
    static {
        System.loadLibrary("luna");
    }

    public static native long cpu();

    public static native long gpu();

    public static native float[] trace();

    public static native float[] dial(float x, float y, float radius);

    public static native float[] honeycomb(float width, float height, float size);

    public static long now(long reading) {
        return reading >>> 32;
    }

    public static long max(long reading) {
        return reading & 0xFFFFFFFFL;
    }
}

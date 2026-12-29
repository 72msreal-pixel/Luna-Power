package dev.luna.power.core;

import java.util.function.IntConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FpsMeter {
    private static final Pattern SAMPLE = Pattern.compile("Parcel\\(([0-9a-f]{8})[\\s\\S]*\\n(\\d+)$");

    private long frames = -1;
    private long time;

    public void sample(IntConsumer result) {
        Shell.run("service call SurfaceFlinger 1013; date +%s%N", output -> {
            Matcher match = SAMPLE.matcher(output);
            if (!match.find()) return;
            long count = Long.parseLong(match.group(1), 16);
            long now = Long.parseLong(match.group(2));
            if (frames >= 0 && now > time && count >= frames)
                result.accept(Math.round((count - frames) * 1e9f / (now - time)));
            frames = count;
            time = now;
        });
    }
}

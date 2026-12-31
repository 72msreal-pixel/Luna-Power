package dev.luna.power.core.root;

import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class Shell {
    private static final String SCRIPT = "sh /data/adb/modules/perfboost/perf.sh ";
    private static final String FAILED = "Lỗi: kiểm tra quyền root và module";
    private static final String END = "__end__";
    private static final ExecutorService worker = Executors.newSingleThreadExecutor();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static Process root;
    private static Writer input;
    private static BufferedReader reader;

    public static void perf(String argument) {
        perf(argument, output -> {});
    }

    public static void perf(String argument, Consumer<String> result) {
        run(SCRIPT + argument, result);
    }

    public static void run(String command, Consumer<String> result) {
        worker.execute(() -> {
            String output = exec(command);
            main.post(() -> result.accept(output));
        });
    }

    private static String exec(String command) {
        try {
            if (root == null) start();
            input.write(command + " </dev/null 2>&1; echo " + END + "$?\n");
            input.flush();
            String last = null, line;
            while ((line = reader.readLine()) != null) {
                int end = line.indexOf(END);
                if (end != 0) last = end < 0 ? line : line.substring(0, end);
                if (end >= 0) return last != null && line.endsWith(END + 0) ? last : FAILED;
            }
        } catch (IOException ignored) {
        }
        stop();
        return FAILED;
    }

    private static void start() throws IOException {
        root = new ProcessBuilder("su").redirectErrorStream(true).start();
        input = new OutputStreamWriter(root.getOutputStream());
        reader = new BufferedReader(new InputStreamReader(root.getInputStream()));
    }

    private static void stop() {
        if (root != null) root.destroy();
        root = null;
    }
}

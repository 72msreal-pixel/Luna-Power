package dev.luna.power.core.root;

import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class Shell {
    private static final String SCRIPT = "sh /data/adb/modules/perfboost/perf.sh ";
    private static final String FAILED = "Lỗi: kiểm tra quyền root và module";
    private static final ExecutorService worker = Executors.newSingleThreadExecutor();
    private static final Handler main = new Handler(Looper.getMainLooper());

    public static void perf(String argument, Consumer<String> result) {
        worker.execute(() -> {
            String output = exec(SCRIPT + argument);
            main.post(() -> result.accept(output));
        });
    }

    private static String exec(String command) {
        try {
            Process process = new ProcessBuilder("su", "-c", command).redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line = reader.readLine();
                return process.waitFor() == 0 && line != null ? line : FAILED;
            }
        } catch (IOException | InterruptedException error) {
            return FAILED;
        }
    }
}

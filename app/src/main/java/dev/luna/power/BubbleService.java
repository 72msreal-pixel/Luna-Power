package dev.luna.power;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.function.Consumer;

public class BubbleService extends Service {
    private static final String SCRIPT = "sh /data/adb/modules/perfboost/perf.sh ";
    private static final String[][] MODES = {
        {"battery", "Tiết kiệm pin"},
        {"balance", "Cân bằng"},
        {"performance", "Hiệu năng"},
        {"extreme", "Tối đa"},
    };

    private final Handler main = new Handler(Looper.getMainLooper());
    private WindowManager windows;
    private ImageView bubble;
    private LinearLayout panel;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windows = getSystemService(WindowManager.class);
        startForeground(1, notice());
        showBubble();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int id) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        closePanel();
        windows.removeView(bubble);
        super.onDestroy();
    }

    private Notification notice() {
        getSystemService(NotificationManager.class)
            .createNotificationChannel(new NotificationChannel("bubble", "Bong bóng", NotificationManager.IMPORTANCE_LOW));
        return new Notification.Builder(this, "bubble")
            .setSmallIcon(R.drawable.wifi)
            .setContentTitle("Luna Power đang chạy")
            .build();
    }

    private void showBubble() {
        bubble = new ImageView(this);
        bubble.setImageResource(R.drawable.wifi);
        bubble.setPadding(dp(13), dp(13), dp(13), dp(13));
        bubble.setBackground(glass(dp(26), 0x66FFFFFF));

        WindowManager.LayoutParams params = window(dp(52), dp(52));
        params.gravity = Gravity.TOP | Gravity.START;
        params.y = dp(120);

        int slop = ViewConfiguration.get(this).getScaledTouchSlop();
        bubble.setOnTouchListener(new View.OnTouchListener() {
            private float downX, downY;
            private int startX, startY;
            private boolean dragged;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                float dx = event.getRawX() - downX, dy = event.getRawY() - downY;
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = event.getRawX();
                        downY = event.getRawY();
                        startX = params.x;
                        startY = params.y;
                        dragged = false;
                        break;
                    case MotionEvent.ACTION_MOVE:
                        dragged |= Math.hypot(dx, dy) > slop;
                        if (!dragged) break;
                        params.x = startX + (int) dx;
                        params.y = startY + (int) dy;
                        windows.updateViewLayout(view, params);
                        break;
                    case MotionEvent.ACTION_UP:
                        if (!dragged) openPanel();
                        break;
                }
                return true;
            }
        });
        windows.addView(bubble, params);
    }

    private void openPanel() {
        if (panel != null) {
            closePanel();
            return;
        }
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(14), dp(16), dp(8));
        panel.setBackground(glass(dp(24), 0xB3161826));
        panel.addView(label("Luna Power", 18));
        for (String[] mode : MODES) addButton(mode[1], mode[0], () -> select(mode[0]));
        addButton("Tắt bong bóng", null, () -> stopSelf());
        WindowManager.LayoutParams params = window(dp(260), WindowManager.LayoutParams.WRAP_CONTENT);
        if (Build.VERSION.SDK_INT >= 31) {
            params.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
            params.setBlurBehindRadius(dp(18));
        }
        windows.addView(panel, params);
        highlight();
    }

    private void closePanel() {
        if (panel == null) return;
        windows.removeView(panel);
        panel = null;
    }

    private void addButton(String text, String tag, Runnable action) {
        TextView button = label(text, 15);
        button.setTag(tag);
        button.setBackground(glass(dp(14), 0x22FFFFFF));
        button.setOnClickListener(view -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = dp(6);
        panel.addView(button, params);
    }

    private TextView label(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        view.setPadding(dp(12), dp(8), dp(12), dp(8));
        return view;
    }

    private void select(String mode) {
        su(mode, output -> {
            Toast.makeText(this, output, Toast.LENGTH_SHORT).show();
            highlight();
        });
    }

    private void highlight() {
        su("current", current -> {
            if (panel == null) return;
            for (String[] mode : MODES)
                panel.findViewWithTag(mode[0]).setBackground(glass(dp(14), mode[0].equals(current) ? 0x997864FF : 0x22FFFFFF));
        });
    }

    private void su(String argument, Consumer<String> result) {
        new Thread(() -> {
            String output = exec(SCRIPT + argument);
            main.post(() -> result.accept(output));
        }).start();
    }

    private String exec(String command) {
        String failed = "Lỗi: kiểm tra quyền root và module";
        try {
            Process process = new ProcessBuilder("su", "-c", command).redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line = reader.readLine();
                return process.waitFor() == 0 && line != null ? line : failed;
            }
        } catch (IOException | InterruptedException error) {
            return failed;
        }
    }

    private GradientDrawable glass(int radius, int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        shape.setStroke(dp(1), 0x55FFFFFF);
        return shape;
    }

    private WindowManager.LayoutParams window(int width, int height) {
        return new WindowManager.LayoutParams(width, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

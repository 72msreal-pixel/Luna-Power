package dev.luna.power;

import android.animation.ValueAnimator;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;

import dev.luna.power.ui.BubbleView;
import dev.luna.power.ui.Glass;
import dev.luna.power.ui.PanelView;

public class BubbleService extends Service {
    private WindowManager windows;
    private BubbleView bubble;
    private PanelView panel;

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
        if (panel != null) windows.removeView(panel);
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
        bubble = new BubbleView(this);
        WindowManager.LayoutParams params = window(Glass.dp(this, 72), Glass.dp(this, 72));
        params.gravity = Gravity.TOP | Gravity.START;
        params.y = Glass.dp(this, 120);

        int slop = ViewConfiguration.get(this).getScaledTouchSlop();
        bubble.setOnTouchListener(new View.OnTouchListener() {
            private float downX, downY;
            private int startX, startY;
            private boolean dragged;
            private ValueAnimator snap;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                float dx = event.getRawX() - downX, dy = event.getRawY() - downY;
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (snap != null) snap.cancel();
                        downX = event.getRawX();
                        downY = event.getRawY();
                        startX = params.x;
                        startY = params.y;
                        dragged = false;
                        bubble.press(true);
                        break;
                    case MotionEvent.ACTION_MOVE:
                        dragged |= Math.hypot(dx, dy) > slop;
                        if (!dragged) break;
                        params.x = startX + (int) dx;
                        params.y = startY + (int) dy;
                        windows.updateViewLayout(bubble, params);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        bubble.press(false);
                        if (dragged) snap = snapToEdge(params);
                        else if (event.getAction() == MotionEvent.ACTION_UP) togglePanel();
                        break;
                }
                return true;
            }
        });
        windows.addView(bubble, params);
    }

    private ValueAnimator snapToEdge(WindowManager.LayoutParams params) {
        int width = getResources().getDisplayMetrics().widthPixels;
        int target = params.x + params.width / 2 < width / 2 ? 0 : width - params.width;
        ValueAnimator animator = ValueAnimator.ofInt(params.x, target);
        animator.setDuration(280);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(value -> {
            params.x = (int) value.getAnimatedValue();
            if (bubble.isAttachedToWindow()) windows.updateViewLayout(bubble, params);
        });
        animator.start();
        return animator;
    }

    private void togglePanel() {
        if (panel != null) {
            PanelView closing = panel;
            panel = null;
            closing.animate().alpha(0).scaleX(0.85f).scaleY(0.85f).setDuration(150)
                .withEndAction(() -> windows.removeView(closing));
            return;
        }
        panel = new PanelView(this, () -> stopSelf());
        int width = Math.min(Glass.dp(this, 300), getResources().getDisplayMetrics().widthPixels);
        WindowManager.LayoutParams params = window(width, WindowManager.LayoutParams.WRAP_CONTENT);
        if (Build.VERSION.SDK_INT >= 31) {
            params.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
            params.setBlurBehindRadius(Glass.dp(this, 18));
        }
        panel.setAlpha(0);
        panel.setScaleX(0.85f);
        panel.setScaleY(0.85f);
        windows.addView(panel, params);
        panel.animate().alpha(1).scaleX(1).scaleY(1).setDuration(220).setInterpolator(new DecelerateInterpolator());
    }

    private WindowManager.LayoutParams window(int width, int height) {
        return new WindowManager.LayoutParams(width, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
    }
}

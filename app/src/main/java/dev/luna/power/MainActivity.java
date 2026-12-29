package dev.luna.power;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Toast;

import dev.luna.power.core.root.Shell;

public class MainActivity extends Activity {
    @Override
    protected void onResume() {
        super.onResume();
        Shell.perf("keep", output -> open());
    }

    private void open() {
        if (Settings.canDrawOverlays(this)) {
            startForegroundService(new Intent(this, BubbleService.class));
            finish();
            return;
        }
        Toast.makeText(this, "Bật quyền hiển thị trên ứng dụng khác cho Luna Power", Toast.LENGTH_LONG).show();
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
    }
}

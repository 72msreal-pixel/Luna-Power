package dev.luna.power.core.stats;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dev.luna.power.core.root.Shell;

public final class Thermal {
    public enum Sensor {
        BATTERY("Pin", 42, "(?!)"),
        CPU("CPU", 75, "cpu|big|little|soc_max"),
        GPU("GPU", 75, "gpu|g3d|mfg"),
        SKIN("Thân máy", 42, "skin|shell|surface|quiet|mtktsap|ap_ntc"),
        RAM("RAM", 70, "ddr|dram"),
        MODEM("Modem", 70, "^md\\d|modem|mdm|mtktsmd|nrpa|pa_ntc"),
        CHARGER("Sạc", 55, "^chg_temp$");

        public final String label;
        public final int limit;
        private final Pattern types;

        Sensor(String label, int limit, String types) {
            this.label = label;
            this.limit = limit;
            this.types = Pattern.compile(types);
        }
    }

    private static final String SCAN = "for zone in /sys/class/thermal/thermal_zone*; do "
        + "read type < $zone/type && read temp < $zone/temp && echo -n \"$type=$temp \"; done 2>/dev/null; "
        + "read temp 2>/dev/null < /sys/class/power_supply/battery/chg_temp && echo -n \"chg_temp=${temp}00 \"; echo";
    private static final Pattern ZONE = Pattern.compile("([^ =]+)=(\\d+)");
    private static boolean rooted = true;

    public static void read(Context context, Consumer<float[]> result) {
        if (!rooted) {
            result.accept(peaks(context, ""));
            return;
        }
        Shell.run(SCAN, output -> {
            rooted = ZONE.matcher(output).find();
            result.accept(peaks(context, output));
        });
    }

    public static Intent battery(Context context) {
        return context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    public static float celsius(Intent battery) {
        return battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f;
    }

    public static String format(float temp) {
        return String.format("%.1f°C", temp);
    }

    private static float[] peaks(Context context, String output) {
        float[] peaks = new float[Sensor.values().length];
        Matcher zone = ZONE.matcher(output);
        while (zone.find()) {
            String type = zone.group(1).toLowerCase(Locale.ROOT);
            float temp = Long.parseLong(zone.group(2));
            if (temp > 1000) temp /= 1000;
            else if (temp > 200) temp /= 10;
            if (temp >= 150) continue;
            for (Sensor sensor : Sensor.values()) {
                if (!sensor.types.matcher(type).find()) continue;
                peaks[sensor.ordinal()] = Math.max(peaks[sensor.ordinal()], temp);
                break;
            }
        }
        Intent battery = battery(context);
        if (battery != null) peaks[Sensor.BATTERY.ordinal()] = celsius(battery);
        return peaks;
    }
}

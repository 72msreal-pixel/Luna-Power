package dev.luna.power.core;

public final class KeepAlive {
    private static final String FLAG = "/data/adb/perfboost/overlay";
    private static final String APP = "dev.luna.power";

    public static void enable() {
        Shell.run("mkdir -p /data/adb/perfboost && touch " + FLAG
            + "; cmd deviceidle whitelist +" + APP
            + "; cmd appops set " + APP + " RUN_ANY_IN_BACKGROUND allow", output -> {});
    }

    public static void disable() {
        Shell.run("rm -f " + FLAG, output -> {});
    }
}

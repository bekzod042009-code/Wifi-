package com.j2.wifibridge;

import android.os.Build;

public final class DeviceInfo {

    private DeviceInfo() {
    }

    public static String describe() {
        String text = "Model: " + Build.MANUFACTURER + " " + Build.MODEL
                + "\nAndroid: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")"
                + "\nIlova: " + BuildInfo.VERSION;
        if (!Build.MODEL.toUpperCase(java.util.Locale.US).startsWith("SM-J200")) {
            text += "\nEslatma: ilova SM-J200H uchun mo'ljallangan.";
        }
        return text;
    }
}

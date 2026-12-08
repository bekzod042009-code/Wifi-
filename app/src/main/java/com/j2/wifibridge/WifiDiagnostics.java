package com.j2.wifibridge;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;

import java.lang.reflect.Method;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;

/** Wi-Fi va hotspot holatini faqat o'qiydi, hech qanday sozlamani o'zgartirmaydi. */
public class WifiDiagnostics {

    public enum Hotspot { ON, OFF, UNKNOWN }

    private final WifiManager wifi;
    private final ConnectivityManager connectivity;

    public WifiDiagnostics(Context context) {
        Context app = context.getApplicationContext();
        wifi = (WifiManager) app.getSystemService(Context.WIFI_SERVICE);
        connectivity = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    public boolean isWifiEnabled() {
        return wifi != null && wifi.isWifiEnabled();
    }

    /** Ulangan Wi-Fi tarmog'i yoki null. */
    @SuppressWarnings("deprecation")
    public Network wifiNetwork() {
        if (connectivity == null) return null;
        for (Network network : connectivity.getAllNetworks()) {
            NetworkCapabilities caps = connectivity.getNetworkCapabilities(network);
            NetworkInfo info = connectivity.getNetworkInfo(network);
            if (caps != null && info != null && info.isConnected()
                    && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    && !caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                return network;
            }
        }
        return null;
    }

    public boolean isWifiConnected() {
        return wifiNetwork() != null;
    }

    @SuppressWarnings("deprecation")
    public String describeWifi() {
        if (!isWifiEnabled()) return "Wi-Fi o'chirilgan";
        if (!isWifiConnected()) return "Wi-Fi yoqilgan, tarmoqqa ulanmagan";
        WifiInfo info = wifi.getConnectionInfo();
        if (info == null) return "Wi-Fi tarmog'iga ulangan";
        String ssid = info.getSSID();
        if (ssid == null || ssid.contains("unknown ssid")) ssid = "(nomi yashirin)";
        return "Ulangan: " + ssid.replace("\"", "")
                + "\nSignal: " + info.getRssi() + " dBm, tezlik: " + info.getLinkSpeed() + " Mbit/s";
    }

    /** Android 5.1 da ochiq API yo'q, shuning uchun yashirin metod o'qiladi. */
    public Hotspot hotspotState() {
        try {
            Method method = wifi.getClass().getDeclaredMethod("isWifiApEnabled");
            method.setAccessible(true);
            return (Boolean) method.invoke(wifi) ? Hotspot.ON : Hotspot.OFF;
        } catch (Exception e) {
            return Hotspot.UNKNOWN;
        }
    }

    /** Faol tarmoq interfeyslari va IPv4 manzillari (diagnostika uchun). */
    public String interfaces() {
        StringBuilder out = new StringBuilder();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback()) continue;
                for (InetAddress address : Collections.list(ni.getInetAddresses())) {
                    if (address instanceof Inet4Address) {
                        out.append(ni.getName()).append(": ")
                                .append(address.getHostAddress()).append('\n');
                    }
                }
            }
        } catch (Exception e) {
            return "O'qib bo'lmadi";
        }
        return out.length() == 0 ? "Faol interfeys yo'q" : out.toString().trim();
    }
}

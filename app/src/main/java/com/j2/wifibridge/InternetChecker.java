package com.j2.wifibridge;

import android.net.Network;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

/** Internetni aynan Wi-Fi tarmog'i orqali tekshiradi (mobil internet hisobga olinmaydi). */
public final class InternetChecker {

    public enum Result { OK, PORTAL, NONE, NO_WIFI }

    private static final String[] URLS = {
            "http://connectivitycheck.gstatic.com/generate_204",
            "http://clients3.google.com/generate_204"
    };

    private InternetChecker() {
    }

    /** Tarmoq so'rovi yuboradi: asosiy oqimda chaqirmang. */
    public static Result check(Network wifi) {
        if (wifi == null) return Result.NO_WIFI;
        boolean portal = false;
        for (String url : URLS) {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) wifi.openConnection(new URL(url));
                connection.setConnectTimeout(4000);
                connection.setReadTimeout(4000);
                connection.setUseCaches(false);
                connection.setInstanceFollowRedirects(false);
                int code = connection.getResponseCode();
                if (code == 204) return Result.OK;
                if (code == 200 || (code >= 300 && code < 400)) portal = true;
            } catch (IOException e) {
                // keyingi manzilni sinaymiz
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
        return portal ? Result.PORTAL : Result.NONE;
    }

    public static String describe(Result result) {
        switch (result) {
            case OK:
                return "Wi-Fi orqali internet bor";
            case PORTAL:
                return "Tarmoq kirish sahifasini talab qilyapti (internet hali ochiq emas)";
            case NO_WIFI:
                return "Wi-Fi tarmog'i yo'q, tekshirilmadi";
            default:
                return "Wi-Fi orqali internet yo'q";
        }
    }
}

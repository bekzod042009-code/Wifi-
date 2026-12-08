package com.j2.wifibridge;

/**
 * "Wi-Fi + Hotspot bir vaqtda" sinovining mantig'i. Android'ga bog'liq emas.
 * Har bir o'lchov add() ga beriladi; natija chiqmaguncha RUNNING qaytadi.
 */
public class RepeaterTest {

    public enum Verdict { RUNNING, BOTH_ACTIVE, WIFI_DROPPED, HOTSPOT_NOT_ENABLED, HOTSPOT_STOPPED }

    /** Hotspot yoqilishini kutish vaqti. */
    static final long WAIT_MS = 180_000;
    /** Hotspot yoqilgach kuzatish vaqti. */
    static final long OBSERVE_MS = 30_000;

    private final long startedAt;
    private long hotspotSince = -1;
    private long wifiLostSince = -1;

    public RepeaterTest(long now) {
        startedAt = now;
    }

    public boolean isObserving() {
        return hotspotSince >= 0;
    }

    public Verdict add(long now, boolean hotspotOn, boolean wifiConnected) {
        if (hotspotSince < 0) {
            if (!hotspotOn) {
                return now - startedAt >= WAIT_MS ? Verdict.HOTSPOT_NOT_ENABLED : Verdict.RUNNING;
            }
            hotspotSince = now;
        } else if (!hotspotOn) {
            return Verdict.HOTSPOT_STOPPED;
        }

        if (wifiConnected) {
            wifiLostSince = -1;
        } else if (wifiLostSince < 0) {
            wifiLostSince = now;
        }

        if (now - hotspotSince < OBSERVE_MS) return Verdict.RUNNING;
        return wifiLostSince < 0 ? Verdict.BOTH_ACTIVE : Verdict.WIFI_DROPPED;
    }
}

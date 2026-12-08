package com.j2.wifibridge;

import static org.junit.Assert.assertEquals;

import com.j2.wifibridge.RepeaterTest.Verdict;

import org.junit.Test;

public class RepeaterTestTest {

    private static final long END = RepeaterTest.OBSERVE_MS;

    @Test
    public void bothStayActive() {
        RepeaterTest t = new RepeaterTest(0);
        assertEquals(Verdict.RUNNING, t.add(0, true, true));
        assertEquals(Verdict.BOTH_ACTIVE, t.add(END, true, true));
    }

    @Test
    public void wifiDrops() {
        RepeaterTest t = new RepeaterTest(0);
        t.add(0, true, false);
        assertEquals(Verdict.WIFI_DROPPED, t.add(END, true, false));
    }

    @Test
    public void briefReconnectIsNotAFailure() {
        RepeaterTest t = new RepeaterTest(0);
        t.add(0, true, false);
        t.add(5000, true, true);
        assertEquals(Verdict.BOTH_ACTIVE, t.add(END, true, true));
    }

    @Test
    public void hotspotNeverEnabled() {
        RepeaterTest t = new RepeaterTest(0);
        assertEquals(Verdict.RUNNING, t.add(1000, false, true));
        assertEquals(Verdict.HOTSPOT_NOT_ENABLED, t.add(RepeaterTest.WAIT_MS, false, true));
    }

    @Test
    public void hotspotTurnedOffDuringObservation() {
        RepeaterTest t = new RepeaterTest(0);
        t.add(0, true, true);
        assertEquals(Verdict.HOTSPOT_STOPPED, t.add(2000, false, true));
    }
}

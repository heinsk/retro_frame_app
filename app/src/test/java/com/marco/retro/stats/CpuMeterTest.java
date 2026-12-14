package com.marco.retro.stats;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CpuMeterTest {
    @Test
    public void reportsBusyShareBetweenTwoReadings() {
        CpuMeter meter = new CpuMeter();
        assertEquals(ResourceSnapshot.UNKNOWN, meter.update("cpu  100 0 100 800 0 0 0 0"));
        assertEquals(25, meter.update("cpu  120 0 105 875 0 0 0 0"));
    }

    @Test
    public void isUnknownWhenTheFileCannotBeRead() {
        assertEquals(ResourceSnapshot.UNKNOWN, new CpuMeter().update(null));
    }
}

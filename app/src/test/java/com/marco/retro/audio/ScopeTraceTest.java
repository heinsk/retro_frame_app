package com.marco.retro.audio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ScopeTraceTest {
    @Test
    public void followsTheLoudnessOfTheLoopWithLittleMemory() {
        short[] loop = new short[ChipSynth.SAMPLE_RATE * 2];
        for (int i = ChipSynth.SAMPLE_RATE; i < loop.length; i++) {
            loop[i] = (short) (i % 100 < 50 ? 16000 : -16000);
        }
        ScopeTrace trace = new ScopeTrace(loop);
        float[] wave = new float[ScopeTrace.POINTS];
        assertEquals(0, trace.read(0, wave), .001f);
        assertTrue(trace.read(loop.length - 1, wave) > .4f);
        assertTrue(trace.bytes() < loop.length * 2 / 8);
    }
}

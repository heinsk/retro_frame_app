package com.marco.retro.audio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SoundTraceTest {
    @Test
    public void followsTheLoudnessOfTheLoopWithLittleMemory() {
        short[] loop = new short[ChipSynth.SAMPLE_RATE * 2];
        for (int i = ChipSynth.SAMPLE_RATE; i < loop.length; i++) {
            loop[i] = (short) (i % 100 < 50 ? 16000 : -16000);
        }
        SoundTrace trace = new SoundTrace(loop);
        float[] wave = new float[SoundTrace.POINTS];
        assertEquals(0, trace.read(0, wave), .001f);
        assertTrue(trace.read(loop.length - 1, wave) > .4f);
        assertTrue(trace.bytes() < loop.length * 2 / 8);
    }

    @Test
    public void putsALowNoteInTheLowBands() {
        short[] loop = new short[ChipSynth.SAMPLE_RATE];
        for (int i = 0; i < loop.length; i++) {
            loop[i] = (short) (16000 * Math.sin(2 * Math.PI * 100 * i / ChipSynth.SAMPLE_RATE));
        }
        float[] bands = new float[SoundTrace.BANDS];
        new SoundTrace(loop).readBands(0, bands);
        int strongest = 0;
        for (int i = 1; i < bands.length; i++) {
            strongest = bands[i] > bands[strongest] ? i : strongest;
        }
        assertTrue(strongest < SoundTrace.BANDS / 4);
    }
}

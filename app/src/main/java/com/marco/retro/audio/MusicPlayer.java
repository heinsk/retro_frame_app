package com.marco.retro.audio;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loops one tune at a time. All the work happens in a background thread, so the
 * animations do not stop while a tune is synthesized. Only the tune that is
 * playing is kept in memory, about one megabyte at most, plus its small
 * {@link SoundTrace} for the scenes that draw the sound.
 */
public final class MusicPlayer {
    private static final float VOLUME = .6f;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    /** Guards the track and its trace, which the drawing thread also reads. */
    private final Object lock = new Object();
    private AudioTrack track;
    private SoundTrace trace;
    private int length;
    private int playing = MusicChoice.OFF;

    /** Plays the tune at this position, or silence with {@link MusicChoice#OFF}. */
    public void play(final int tune) {
        if (worker.isShutdown()) {
            return;
        }
        worker.execute(new Runnable() {
            @Override
            public void run() {
                change(tune);
            }
        });
    }

    /**
     * @param wave receives the waveform being played, {@link SoundTrace#POINTS} values
     * @return the loudness between 0 and 1, or a negative number when it is silent
     */
    public float read(float[] wave) {
        synchronized (lock) {
            if (trace == null) {
                return -1;
            }
            return trace.read(track.getPlaybackHeadPosition() % length, wave);
        }
    }

    /**
     * @param bands receives the spectrum being played, {@link SoundTrace#BANDS} values
     * @return false when it is silent
     */
    public boolean readBands(float[] bands) {
        synchronized (lock) {
            if (trace == null) {
                return false;
            }
            trace.readBands(track.getPlaybackHeadPosition() % length, bands);
            return true;
        }
    }

    public void stop() {
        play(MusicChoice.OFF);
    }

    /** Stops and releases the player, which cannot be used afterwards. */
    public void close() {
        stop();
        worker.shutdown();
    }

    private void change(int tune) {
        if (tune == playing) {
            return;
        }
        release();
        if (tune == MusicChoice.OFF) {
            return;
        }
        short[] loop = MusicChoice.tune(tune).render();
        SoundTrace picture = new SoundTrace(loop);
        AudioTrack next = null;
        try {
            next = new AudioTrack(AudioManager.STREAM_MUSIC, ChipSynth.SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, loop.length * 2,
                    AudioTrack.MODE_STATIC);
            next.write(loop, 0, loop.length);
            next.setLoopPoints(0, loop.length, -1);
            next.setVolume(VOLUME);
            next.play();
        } catch (IllegalArgumentException | IllegalStateException unavailable) {
            // Without sound the frame must keep working.
            if (next != null) {
                next.release();
            }
            return;
        }
        synchronized (lock) {
            track = next;
            trace = picture;
            length = loop.length;
        }
        playing = tune;
    }

    private void release() {
        synchronized (lock) {
            trace = null;
            if (track != null) {
                track.release();
                track = null;
            }
        }
        playing = MusicChoice.OFF;
    }
}

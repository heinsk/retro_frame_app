package com.marco.retro.audio;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Loops one tune at a time. All the work happens in a background thread, so the
 * animations do not stop while a tune is synthesized. Each tune is synthesized
 * once and kept, which takes about half a megabyte per tune.
 */
public final class MusicPlayer {
    private static final float VOLUME = .6f;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final short[][] loops = new short[Tune.ALL.length][];
    private AudioTrack track;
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
        if (loops[tune] == null) {
            loops[tune] = ChipSynth.render(Tune.ALL[tune]);
        }
        short[] loop = loops[tune];
        try {
            track = new AudioTrack(AudioManager.STREAM_MUSIC, ChipSynth.SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, loop.length * 2,
                    AudioTrack.MODE_STATIC);
            track.write(loop, 0, loop.length);
            track.setLoopPoints(0, loop.length, -1);
            track.setVolume(VOLUME);
            track.play();
            playing = tune;
        } catch (IllegalArgumentException | IllegalStateException unavailable) {
            // Without sound the frame must keep working.
            release();
        }
    }

    private void release() {
        if (track != null) {
            track.release();
            track = null;
        }
        playing = MusicChoice.OFF;
    }
}

package com.marco.retro.player;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;

public class PlaylistTest {
    @Test
    public void keepsOnlySelectedPositionsInOrder() {
        assertArrayEquals(new int[] {0, 2}, Playlist.of(new boolean[] {true, false, true}));
    }

    @Test
    public void playsEverythingWhenNothingIsSelected() {
        assertArrayEquals(new int[] {0, 1}, Playlist.of(new boolean[] {false, false}));
    }
}

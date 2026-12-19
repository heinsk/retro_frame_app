package com.marco.retro.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ScenePlayerTest {
    @Test
    public void wrapsAroundInBothDirections() {
        ScenePlayer player = new ScenePlayer(3, 1000, 0);
        player.previous(0);
        assertEquals(2, player.index());
        player.next(0);
        assertEquals(0, player.index());
    }

    @Test
    public void advancesOnlyAfterTheInterval() {
        ScenePlayer player = new ScenePlayer(3, 1000, 0);
        assertFalse(player.tick(999));
        assertTrue(player.tick(1000));
        assertEquals(1, player.index());
    }

    @Test
    public void manualChangeRestartsTheCountdown() {
        ScenePlayer player = new ScenePlayer(3, 1000, 0);
        player.next(900);
        assertFalse(player.tick(1500));
        assertTrue(player.tick(1900));
    }

    @Test
    public void pinnedSceneNeverAdvancesByItselfButStillObeysSwipes() {
        ScenePlayer player = new ScenePlayer(3, 1000, 0);
        player.setPinned(true, 0);
        assertFalse(player.tick(5000));
        assertEquals(0, player.index());
        player.next(5000);
        assertEquals(1, player.index());
        assertFalse(player.tick(99000));
    }

    @Test
    public void releasingThePinRestartsTheCountdown() {
        ScenePlayer player = new ScenePlayer(3, 1000, 0);
        player.setPinned(true, 0);
        player.setPinned(false, 5000);
        assertFalse(player.tick(5500));
        assertTrue(player.tick(6000));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsAnEmptyCatalog() {
        new ScenePlayer(0, 1000, 0);
    }
}

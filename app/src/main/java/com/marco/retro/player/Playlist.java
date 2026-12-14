package com.marco.retro.player;

/** Turns the user's selection into the ordered list of animations to play. */
public final class Playlist {
    private Playlist() {
    }

    /**
     * @param selected one flag per animation of the catalog
     * @return the selected positions, or every position when none is selected
     */
    public static int[] of(boolean[] selected) {
        int count = 0;
        for (boolean isSelected : selected) {
            if (isSelected) {
                count++;
            }
        }
        boolean all = count == 0;
        int[] playlist = new int[all ? selected.length : count];
        int next = 0;
        for (int i = 0; i < selected.length; i++) {
            if (all || selected[i]) {
                playlist[next++] = i;
            }
        }
        return playlist;
    }
}

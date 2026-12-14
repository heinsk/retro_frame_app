package com.marco.retro.stats;

/** Provides the latest known use of the device resources. */
public interface ResourceSource {
    /** Must return quickly, because it is called while drawing. */
    ResourceSnapshot latest();
}

package com.marco.retro.stats;

/**
 * Use of the device resources at one moment, with its texts already formatted
 * so that drawing it does not allocate memory. It is not modified once published.
 */
public final class ResourceSnapshot {
    public static final int HISTORY = 40;
    /** Value of a percentage that the device does not report. */
    public static final int UNKNOWN = -1;

    public int ramPercent = UNKNOWN;
    public int storagePercent = UNKNOWN;
    public int cpuPercent = UNKNOWN;
    public int batteryPercent = UNKNOWN;
    public String ramText = "leyendo...";
    public String storageText = "leyendo...";
    public String cpuText = "leyendo...";
    public String batteryText = "leyendo...";
    public String uptimeText = "--";
    public String appMemoryText = "--";
    public String systemText = "Android";
    /** RAM percentages, oldest first; only the last {@link #historyCount} are valid. */
    public final int[] history = new int[HISTORY];
    public int historyCount;
}

package com.marco.retro.stats;

/** Computes processor use from consecutive readings of the first line of {@code /proc/stat}. */
public final class CpuMeter {
    private long previousTotal = -1;
    private long previousIdle;

    /**
     * @param line for example {@code "cpu  user nice system idle iowait irq softirq steal"}
     * @return use since the previous reading, 0..100, or {@link ResourceSnapshot#UNKNOWN}
     */
    public int update(String line) {
        if (line == null || !line.startsWith("cpu ")) {
            return ResourceSnapshot.UNKNOWN;
        }
        String[] fields = line.trim().split("\\s+");
        if (fields.length < 6) {
            return ResourceSnapshot.UNKNOWN;
        }
        long total = 0;
        // Guest time (fields 9 and 10) is already included in user time.
        for (int i = 1; i < fields.length && i <= 8; i++) {
            total += Long.parseLong(fields[i]);
        }
        long idle = Long.parseLong(fields[4]) + Long.parseLong(fields[5]);
        long elapsed = total - previousTotal;
        long rested = idle - previousIdle;
        boolean first = previousTotal < 0;
        previousTotal = total;
        previousIdle = idle;
        if (first || elapsed <= 0) {
            return ResourceSnapshot.UNKNOWN;
        }
        return (int) Math.max(0, Math.min(100, 100 * (elapsed - rested) / elapsed));
    }
}

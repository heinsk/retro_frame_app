package com.marco.retro.stats;

import com.marco.retro.R;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Debug;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Reads the device resources in a background thread. It only works while
 * somebody asks for the data, and it needs no permissions.
 */
public final class SystemMonitor implements ResourceSource {
    private static final long PERIOD_MILLIS = 1000;
    private static final float GIGABYTE = 1024f * 1024 * 1024;

    private final Context context;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final CpuMeter cpu = new CpuMeter();
    private final String processor;
    private final Runnable sample = new Runnable() {
        @Override
        public void run() {
            latest = read(latest);
            busy = false;
        }
    };
    private volatile ResourceSnapshot latest = new ResourceSnapshot();
    private volatile boolean busy;
    private long requestedAt;

    public SystemMonitor(Context context) {
        this.context = context.getApplicationContext();
        this.processor = describeProcessor();
    }

    @Override
    public ResourceSnapshot latest() {
        long now = SystemClock.uptimeMillis();
        if (!worker.isShutdown() && !busy && now - requestedAt >= PERIOD_MILLIS) {
            requestedAt = now;
            busy = true;
            worker.execute(sample);
        }
        return latest;
    }

    /** Ends the background thread; the monitor cannot be used afterwards. */
    public void close() {
        worker.shutdown();
    }

    private ResourceSnapshot read(ResourceSnapshot previous) {
        ResourceSnapshot now = new ResourceSnapshot();
        readRam(now);
        readStorage(now);
        readCpu(now);
        readBattery(now);
        long minutes = SystemClock.elapsedRealtime() / 60000;
        now.uptimeText = String.format(Locale.US, "%d d %02d h %02d m", minutes / 1440, minutes / 60 % 24, minutes % 60);
        now.appMemoryText = Debug.getPss() / 1024 + " MB";
        now.systemText = "Android " + Build.VERSION.RELEASE;
        addToHistory(previous, now);
        return now;
    }

    private void readRam(ResourceSnapshot now) {
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        ((ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(memory);
        long used = memory.totalMem - memory.availMem;
        now.ramPercent = percent(used, memory.totalMem);
        now.ramText = gigabytes(used, memory.totalMem);
    }

    private void readStorage(ResourceSnapshot now) {
        StatFs disk = new StatFs(Environment.getDataDirectory().getPath());
        long total = disk.getTotalBytes();
        long used = total - disk.getAvailableBytes();
        now.storagePercent = percent(used, total);
        now.storageText = gigabytes(used, total);
    }

    private void readCpu(ResourceSnapshot now) {
        String line = firstLine("/proc/stat");
        now.cpuPercent = cpu.update(line);
        // Android 8 and newer do not let apps read the processor use.
        now.cpuText = line == null ? context.getString(R.string.unavailable) : processor;
    }

    private void readBattery(ResourceSnapshot now) {
        Intent battery = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery == null) {
            now.batteryText = context.getString(R.string.unavailable);
            return;
        }
        now.batteryPercent = percent(battery.getIntExtra(BatteryManager.EXTRA_LEVEL, 0),
                battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
        boolean plugged = battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
        int temperature = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10;
        now.batteryText = context.getString(plugged ? R.string.battery_plugged : R.string.battery_in_use) + " · " + temperature + " °C";
    }

    private static void addToHistory(ResourceSnapshot previous, ResourceSnapshot now) {
        int size = ResourceSnapshot.HISTORY;
        System.arraycopy(previous.history, 1, now.history, 0, size - 1);
        now.history[size - 1] = now.ramPercent;
        // The first reading of a previous snapshot is not real data.
        now.historyCount = Math.min(size, previous.historyCount + 1);
    }

    private String describeProcessor() {
        String text = context.getString(R.string.cores, Runtime.getRuntime().availableProcessors());
        String kilohertz = firstLine("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq");
        if (kilohertz != null) {
            text += String.format(Locale.US, " · %.1f GHz", Long.parseLong(kilohertz.trim()) / 1e6f);
        }
        return text;
    }

    /** @return the first line of a system file, or null if it cannot be read. */
    private static String firstLine(String path) {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            return reader.readLine();
        } catch (IOException unreadable) {
            return null;
        }
    }

    private static int percent(long part, long total) {
        return total <= 0 ? ResourceSnapshot.UNKNOWN : (int) (100 * part / total);
    }

    private String gigabytes(long used, long total) {
        return context.getString(R.string.gigabytes, used / GIGABYTE, total / GIGABYTE);
    }
}

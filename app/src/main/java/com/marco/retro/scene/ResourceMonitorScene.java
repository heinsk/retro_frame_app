package com.marco.retro.scene;

import android.graphics.Typeface;
import com.marco.retro.stats.ResourceSnapshot;
import com.marco.retro.stats.ResourceSource;

/** Holographic display of the real use of the device resources. */
final class ResourceMonitorScene extends CanvasScene {
    private static final int HIGH_RAM = 85;
    private static final float CX = 320;
    private static final float CY = 165;
    /** Radius, width, turns per second and segments of each ring. */
    private static final float[][] RINGS = {{128, 3, .2f, 3}, {112, 8, -.5f, 5}, {94, 4, .9f, 2}, {78, 12, -.3f, 9}};
    private static final String STABLE = "TODOS LOS SISTEMAS ESTABLES";
    private static final String WARNING = "ATENCIÓN: MEMORIA CASI LLENA";

    private final ResourceSource source;
    private ResourceSnapshot shown;
    private String ramValue = "--", storageValue = "--", cpuValue = "--", batteryValue = "--";
    private String message = "";
    private String fullMessage = STABLE;

    ResourceMonitorScene(ResourceSource source) {
        this.source = source;
    }

    @Override
    void render(float t) {
        refresh(source.latest());
        box(0, 0, 640, 400, linear(0, 0, 0, 400, 0xFF0D0524, 0xFF3A0F5E, 0xFF12001F));
        perspectiveGrid(t, 7, 22, 315, .55f, 1.5f);
        seg(0, 315, 640, 315, PINK, 2);
        rings(t);
        gauge(shown.ramPercent);
        bar(40, "MEMORIA RAM", shown.ramPercent, ramValue, shown.ramText, PINK);
        bar(110, "ALMACENAM.", shown.storagePercent, storageValue, shown.storageText, YEL);
        bar(180, "PROCESADOR", shown.cpuPercent, cpuValue, shown.cpuText, CYAN);
        bar(250, "BATERÍA", shown.batteryPercent, batteryValue, shown.batteryText, VIO);
        history();
        detail(154, "ENCENDIDA HACE", shown.uptimeText);
        detail(202, "MEMORIA DE LA APP", shown.appMemoryText);
        detail(250, "SISTEMA", shown.systemText);
        typeMessage(t);
    }

    /** Builds the texts only when there is a new reading. */
    private void refresh(ResourceSnapshot snapshot) {
        if (snapshot == shown) {
            return;
        }
        shown = snapshot;
        ramValue = percentText(snapshot.ramPercent);
        storageValue = percentText(snapshot.storagePercent);
        cpuValue = percentText(snapshot.cpuPercent);
        batteryValue = percentText(snapshot.batteryPercent);
        fullMessage = snapshot.ramPercent > HIGH_RAM ? WARNING : STABLE;
    }

    private static String percentText(int percent) {
        return percent == ResourceSnapshot.UNKNOWN ? "--" : percent + "%";
    }

    private void rings(float t) {
        for (int n = 0; n < RINGS.length; n++) {
            float[] ring = RINGS[n];
            int color = n == 0 ? PINK : n == 1 ? VIO : n == 2 ? CYAN : withAlpha(.55f, YEL);
            int segments = (int) ring[3];
            for (int i = 0; i < segments; i++) {
                float start = t * ring[2] + i * 2 * PI / segments;
                arc(CX, CY, ring[0], color, ring[1], start, start + 2 * PI / segments * .65f);
            }
        }
    }

    /** Central dial with the RAM in use. */
    private void gauge(int percent) {
        for (int i = 0; i < 50; i++) {
            float a = -PI / 2 + i * 2 * PI / 50;
            boolean on = i < percent / 2;
            float end = on ? 68 : 58;
            seg(CX + cos(a) * 52, CY + sin(a) * 52, CX + cos(a) * end, CY + sin(a) * end,
                    on ? (percent > HIGH_RAM ? PINK : CYAN) : 0xFF4B2A7A, 3);
        }
        center(ramValue, CX, CY + 8, WHITE, 32, Typeface.MONOSPACE);
        center("RAM EN USO", CX, CY + 28, YEL, 11, Typeface.MONOSPACE);
    }

    private void bar(float y, String name, int percent, String value, String detail, int color) {
        text(name, 18, y, color, 13);
        text(value, 116, y, WHITE, 13);
        for (int k = 0; k < 13; k++) {
            box(18 + k * 10, y + 7, 8, 10, k < Math.round(percent * .13f) ? color : 0xFF2A1045);
        }
        text(detail, 18, y + 30, VIO, 11);
    }

    private void history() {
        text("HISTORIAL RAM", 488, 40, YEL, 13);
        for (int i = 0; i <= 4; i++) {
            seg(488, 56 + i * 16, 622, 56 + i * 16, withAlpha(.25f, VIO), 1);
        }
        for (int i = ResourceSnapshot.HISTORY - shown.historyCount + 1; i < ResourceSnapshot.HISTORY; i++) {
            seg(488 + (i - 1) * 3.4f, 120 - shown.history[i - 1] * .64f, 488 + i * 3.4f,
                    120 - shown.history[i] * .64f, CYAN, 2);
        }
    }

    private void detail(float y, String name, String value) {
        text(name, 488, y, VIO, 11);
        text(value, 488, y + 18, WHITE, 15);
    }

    private void typeMessage(float t) {
        int length = Math.min(fullMessage.length(), (int) ((t % 6) * 22));
        if (message.length() != length || !fullMessage.startsWith(message)) {
            message = fullMessage.substring(0, length);
        }
        center(message, CX + 2, 344, PINK, 16, Typeface.MONOSPACE);
        center(message, CX, 342, CYAN, 16, Typeface.MONOSPACE);
    }
}

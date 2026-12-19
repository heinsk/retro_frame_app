package com.marco.retro.scene;

/**
 * An 80s home computer with a BASIC prompt, inside a plastic monitor. Commands
 * type themselves, the border flashes while a program loads and, with music, a
 * row of LEDs on the monitor follows the beat.
 */
final class TerminalScene extends MonitorScene {
    private static final int ROWS = 19, GREEN = 0xFF3DFF62, HALO = 0xFF00FF3C, SCREEN = 0xFF040E07, BORDER = 0xFF12401F;
    private static final int[] STRIPES = {0xFFFF3B3B, 0xFF3BFF6E, 0xFF3B7BFF, 0xFFFFF03B, 0xFFFF3BE8, 0xFF3BFFF0};
    private static final float PANEL_X = 78, PANEL_W = 804, LEFT = 90, TOP = 118, LINE = 21, TYPING = 60, PRINTING = .09f, HOLD = 4;
    private static final float FLASH = 1.1f;
    /**
     * Lines of the session. A leading "~" marks a line typed by the user, "^" starts a
     * new page of the screen and "@" flashes the border, as when a program loads.
     */
    private static final String[] SCRIPT = {
            "^MS-DOS 3.30  RETRO EDITION", "", "~C:\\>TURBO",
            "^TURBO PASCAL 7.0   FILE: QUICK.PAS", "",
            "~program QuickDemo;", "~var a: array[1..8] of integer; i: integer;", "",
            "~procedure Sort(l, r: integer);", "~var i, j, p, t: integer;", "~begin",
            "~  i := l; j := r; p := a[(l + r) div 2];", "~  repeat",
            "~    while a[i] < p do inc(i);", "~    while a[j] > p do dec(j);",
            "~    if i <= j then begin", "~      t := a[i]; a[i] := a[j]; a[j] := t;",
            "~      inc(i); dec(j);", "~    end;", "~  until i > j;",
            "~  if l < j then Sort(l, j);", "~  if i < r then Sort(i, r);", "~end;", "",
            "~begin", "~  for i := 1 to 8 do a[i] := (i * 5) mod 9;", "~  Sort(1, 8);",
            "~  for i := 1 to 8 do write(a[i], ' ');", "~end.", "",
            "@COMPILING ... 25 LINES, 1184 BYTES", "RUNNING ...", "1 2 3 4 5 6 7 8",
            "^~C:\\>EDIT QUICK.CPP", "^EDITOR   FILE: QUICK.CPP", "",
            "~#include <iostream>", "~#include <utility>", "",
            "~void quick(int* a, int l, int r) {", "~  int i = l, j = r, p = a[(l + r) / 2];",
            "~  while (i <= j) {", "~    while (a[i] < p) i++;", "~    while (a[j] > p) j--;",
            "~    if (i <= j) std::swap(a[i++], a[j--]);", "~  }",
            "~  if (l < j) quick(a, l, j);", "~  if (i < r) quick(a, i, r);", "~}", "",
            "~int main() {", "~  int a[] = {5, 1, 6, 2, 7, 3, 8, 4};", "~  quick(a, 0, 7);",
            "~  for (int x : a) std::cout << x << ' ';", "~}",
            "^~C:\\>G++ QUICK.CPP -O2 -o QUICK", "@0 ERRORS, 0 WARNINGS", "~C:\\>QUICK",
            "1 2 3 4 5 6 7 8", "C:\\>"};

    private final char[][] lines = new char[SCRIPT.length][];
    private final boolean[] typed = new boolean[SCRIPT.length], page = new boolean[SCRIPT.length];
    private final boolean[] flash = new boolean[SCRIPT.length];
    private final float[] starts = new float[SCRIPT.length];
    private final float cycle;

    TerminalScene(SoundSource sound) {
        super(sound);
        float time = .8f;
        for (int i = 0; i < SCRIPT.length; i++) {
            String line = SCRIPT[i];
            while (line.length() > 0 && "~^@".indexOf(line.charAt(0)) >= 0) {
                char mark = line.charAt(0);
                typed[i] |= mark == '~';
                page[i] |= mark == '^';
                flash[i] |= mark == '@';
                line = line.substring(1);
            }
            lines[i] = line.toCharArray();
            time += typed[i] ? .25f : 0;
            starts[i] = time;
            time += typed[i] ? lines[i].length / TYPING + .3f : PRINTING;
            time += flash[i] ? FLASH : 0;
        }
        cycle = time + HOLD;
    }

    @Override
    void screen(float t) {
        box(PANEL_X, 90, PANEL_W, 420, SCREEN);
        // The lit phosphor makes the whole glass glow a little, strongest in the middle.
        box(PANEL_X, 90, PANEL_W, 420, radial(480, 300, 40, 490, 0x4000FF3C, 0x1400FF3C, 0x0000FF3C));
        session(t % cycle);
    }

    /** Dark green normally; colored stripes while the program loads, as on the old machines. */
    @Override
    void border(float t) {
        float local = t % cycle;
        boolean loading = false;
        for (int i = 0; i < lines.length; i++) {
            loading |= flash[i] && local >= starts[i] && local <= starts[i] + FLASH;
        }
        if (!loading) {
            box(X0, Y0, X1 - X0, Y1 - Y0, BORDER);
            return;
        }
        for (float y = Y0; y < Y1; y += 6) {
            box(X0, y, X1 - X0, 6, STRIPES[(int) (random() * STRIPES.length)]);
        }
    }

    /** Types and prints the lines that are due at this moment of the session. */
    private void session(float local) {
        int shown = 0;
        while (shown < lines.length && starts[shown] <= local) {
            shown++;
        }
        // The brightness of the beam wavers a little all the time.
        float flicker = .94f + .06f * sin(local * 43);
        int first = Math.max(0, shown - ROWS);
        for (int i = first; i < shown; i++) {
            if (page[i]) {
                first = i;
            }
        }
        for (int i = first; i < shown; i++) {
            float y = TOP + (i - first) * LINE;
            int count = lines[i].length;
            boolean last = i == shown - 1;
            if (last) {
                count = Math.min(count, (int) ((local - starts[i]) * (typed[i] ? TYPING : 45)));
            }
            if (count > 0) {
                // Green light bleeds sideways around each letter, like a real tube; then the letter itself.
                label(lines[i], count, LEFT - 2.4f, y, withAlpha(.34f * flicker, HALO), 21);
                label(lines[i], count, LEFT + 2.4f, y, withAlpha(.34f * flicker, HALO), 21);
                label(lines[i], count, LEFT, y, withAlpha(flicker, GREEN), 21);
            }
            if (last && (count < lines[i].length || (int) (local * 2.2f) % 2 == 0)) {
                box(LEFT + count * 12.6f - 2, y - 19, 16, 24, withAlpha(.25f, HALO));
                box(LEFT + count * 12.6f + 1, y - 17, 12, 20, GREEN);
            }
        }
        if (local > cycle - 1.1f) {
            box(PANEL_X, 90, PANEL_W, 420, withAlpha(Math.min(1, (local - cycle + 1.1f) / 1f), SCREEN));
        }
    }
}

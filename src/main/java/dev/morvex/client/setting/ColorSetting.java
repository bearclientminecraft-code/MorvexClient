package dev.morvex.client.setting;

import dev.morvex.client.theme.Theme;

import java.util.Arrays;

/** A colour picked from a fixed palette of swatches (opaque ARGB). Config text is "#RRGGBB". */
public final class ColorSetting extends Setting<Integer> {
    private final int[] palette;
    private final int def;
    private int value;

    public ColorSetting(String name, int def, int... palette) {
        super(name);
        this.palette = palette.clone();
        this.def = def | 0xFF000000;
        this.value = this.def;
    }

    public int[] palette() { return palette.clone(); }
    public int paletteSize() { return palette.length; }
    public int swatch(int i) { return palette[i]; }
    /** Index of the swatch equal to the current value, or -1. */
    public int selected() {
        for (int i = 0; i < palette.length; i++) if ((palette[i] | 0xFF000000) == value) return i;
        return -1;
    }

    @Override public Integer get() { return value; }
    @Override public void set(Integer v) { if (v != null) value = v | 0xFF000000; }

    @Override public String serialize() { return String.format("#%06X", value & 0xFFFFFF); }
    @Override public void deserialize(String s) {
        try { value = Theme.parseColor(s.trim()) | 0xFF000000; } catch (IllegalArgumentException ignored) {}
    }

    @Override public String toString() { return "ColorSetting" + Arrays.toString(palette); }
}

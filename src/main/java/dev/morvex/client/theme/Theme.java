package dev.morvex.client.theme;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Colour palette. Text format (one per line, '#' or '//' starts a comment line):
 * <pre>
 *   name = My theme
 *   accent = #E5322D          (RRGGBB, opaque)
 *   panel  = #262A2FB0        (RRGGBBAA, CSS order: alpha LAST)
 * </pre>
 * Unknown keys are reported in {@link #warnings()} and ignored; missing keys keep their default.
 */
public final class Theme {
    private final Map<ThemeColor, Integer> colors = new EnumMap<>(ThemeColor.class);
    private final List<String> warnings = new ArrayList<>();
    private String name = "Morvex";
    private boolean glass = true;   // true: panels use the frosted-glass render effect; false: flat translucent fills

    public Theme() { for (ThemeColor c : ThemeColor.values()) colors.put(c, c.def); }

    public String name() { return name; }
    public void name(String n) { name = n; }
    public boolean glass() { return glass; }
    public void glass(boolean g) { glass = g; }
    public int get(ThemeColor c) { return colors.get(c); }
    public void set(ThemeColor c, int argb) { colors.put(c, argb); }
    public List<String> warnings() { return List.copyOf(warnings); }

    public static Theme parse(String text) {
        Theme t = new Theme();
        int n = 0;
        for (String raw : text.split("\\R")) {
            n++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) continue;
            int eq = line.indexOf('=');
            if (eq < 0) { t.warnings.add("line " + n + ": expected key = value"); continue; }
            String key = line.substring(0, eq).trim(), val = line.substring(eq + 1).trim();
            if (key.equalsIgnoreCase("name")) { t.name = val; continue; }
            if (key.equalsIgnoreCase("glass")) { t.glass = Boolean.parseBoolean(val); continue; }
            ThemeColor c = ThemeColor.byKey(key);
            if (c == null) { t.warnings.add("line " + n + ": unknown key '" + key + "'"); continue; }
            try {
                t.colors.put(c, parseColor(val));
            } catch (IllegalArgumentException e) {
                t.warnings.add("line " + n + ": bad colour '" + val + "'");
            }
        }
        return t;
    }

    /** "#RRGGBB" -> opaque; "#RRGGBBAA" -> with alpha. Returns ARGB. */
    public static int parseColor(String s) {
        String h = s.startsWith("#") ? s.substring(1) : s;
        if (h.length() != 6 && h.length() != 8) throw new IllegalArgumentException(s);
        long v = Long.parseLong(h, 16);
        if (h.length() == 6) return 0xFF000000 | (int) v;
        int rgb = (int) (v >> 8), a = (int) (v & 0xFF);
        return (a << 24) | rgb;
    }

    public String toText() {
        StringBuilder sb = new StringBuilder("name = ").append(name).append('\n').append("glass = ").append(glass).append('\n');
        for (ThemeColor c : ThemeColor.values()) {
            int v = colors.get(c);
            sb.append(c.key).append(" = #")
                .append(String.format("%06X%02X", v & 0xFFFFFF, v >>> 24)).append('\n');
        }
        return sb.toString();
    }
}

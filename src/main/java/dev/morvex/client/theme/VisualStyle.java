package dev.morvex.client.theme;

/** Overall look of the menu. Dark and Light are flat translucent fills; Liquid Glass uses the render's frosted glass. */
public enum VisualStyle {
    DARK("Dark"), LIGHT("Light"), LIQUID_GLASS("Liquid Glass");

    public final String title;

    VisualStyle(String title) { this.title = title; }

    public static String[] titles() {
        VisualStyle[] v = values();
        String[] out = new String[v.length];
        for (int i = 0; i < v.length; i++) out[i] = v[i].title;
        return out;
    }

    public static VisualStyle byTitle(String t) {
        for (VisualStyle s : values()) if (s.title.equalsIgnoreCase(t)) return s;
        return DARK;
    }
}

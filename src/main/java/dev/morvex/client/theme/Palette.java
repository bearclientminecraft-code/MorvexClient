package dev.morvex.client.theme;

/**
 * Six base colours (opaque RGB) a client theme is made of. Accent and BrightAccent are two shades of ONE hue
 * (a darker and a lighter one), not unrelated colours; {@link ThemeBuilder} also derives a soft tint and a glow from them.
 */
public record Palette(int background, int surface, int secondary, int accent, int brightAccent, int text) {
    private static final int OPAQUE = 0xFF000000;

    /** The base Morvex theme. */
    public static final Palette MORVEX = new Palette(
        0xFF0B0709, 0xFF160B0F, 0xFF281017, 0xFFA80027, 0xFFD10B38, 0xFFF2ECEE);

    /**
     * A whole palette from one picked colour: accent shades keep its hue, the dark surfaces are tinted with the same hue,
     * text is a very slightly tinted off-white. {@code shade} in -1..1 makes the accent darker (-) or lighter (+).
     */
    public static Palette fromAccent(int rgb, float shade) {
        float[] hsb = java.awt.Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
        float h = hsb[0], s = hsb[1], v = hsb[2];
        float k = 1f + 0.35f * Math.max(-1f, Math.min(1f, shade));
        int accent = hsb(h, s, clamp(v * 0.8f * k));
        int bright = hsb(h, s * 0.95f, clamp(v * k));
        return new Palette(
            hsb(h, 0.42f, 0.045f), hsb(h, 0.50f, 0.085f), hsb(h, 0.55f, 0.16f),
            accent, bright, hsb(h, 0.04f, 0.95f));
    }

    private static int hsb(float h, float s, float v) { return java.awt.Color.HSBtoRGB(h, clamp(s), clamp(v)) | OPAQUE; }
    private static float clamp(float v) { return v < 0f ? 0f : Math.min(v, 1f); }
}

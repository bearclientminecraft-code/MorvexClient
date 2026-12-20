package dev.morvex.client.theme;

import dev.morvex.render.core.Color;

/** Turns a {@link Palette} plus a {@link VisualStyle} into the full set of menu colours. */
public final class ThemeBuilder {
    private ThemeBuilder() {}

    private static final int WHITE = 0xFFFFFFFF, BLACK = 0xFF000000;

    public static Theme build(String name, VisualStyle style, Palette p) {
        Theme t = new Theme();
        t.name(name + " / " + style.title);
        t.glass(style == VisualStyle.LIQUID_GLASS);

        int accent = p.accent() | BLACK, bright = p.brightAccent() | BLACK;
        int dark = Color.lerp(accent, p.background() | BLACK, 0.35f);

        t.set(ThemeColor.ACCENT, accent);
        t.set(ThemeColor.ACCENT_BRIGHT, bright);
        t.set(ThemeColor.ACCENT_DARK, dark);
        t.set(ThemeColor.ACCENT_GLOW, Color.withAlpha(bright, 0x66));
        t.set(ThemeColor.ACCENT_SOFT, Color.withAlpha(accent, 0x33));
        t.set(ThemeColor.LOGO, bright);

        if (style == VisualStyle.LIGHT) {
            int bg = Color.lerp(WHITE, accent, 0.20f), surface = Color.lerp(WHITE, accent, 0.12f);
            int secondary = Color.lerp(WHITE, accent, 0.28f), ink = Color.lerp(BLACK, accent, 0.18f);
            t.set(ThemeColor.PANEL, Color.withAlpha(surface, 0xE8));
            t.set(ThemeColor.PANEL_BORDER, Color.withAlpha(ink, 0x28));
            t.set(ThemeColor.HEADER_TEXT, Color.withAlpha(ink, 0xB0));
            t.set(ThemeColor.TEXT_ON, ink);
            t.set(ThemeColor.TEXT_OFF, Color.withAlpha(ink, 0x78));
            t.set(ThemeColor.TEXT_DIM, Color.withAlpha(ink, 0x90));
            t.set(ThemeColor.ROW_HOVER, Color.withAlpha(ink, 0x0F));
            t.set(ThemeColor.ROW_ACTIVE, Color.withAlpha(accent, 0x30));
            t.set(ThemeColor.SWITCH_OFF, Color.lerp(secondary, ink, 0.22f));
            t.set(ThemeColor.SWITCH_KNOB, WHITE);
            t.set(ThemeColor.CHIP_ON, Color.withAlpha(accent, 0x45));
            t.set(ThemeColor.CHIP_OFF, Color.withAlpha(ink, 0x12));
            t.set(ThemeColor.TRACK, Color.withAlpha(ink, 0x28));
            t.set(ThemeColor.SEARCH_BG, Color.withAlpha(bg, 0xEE));
            t.set(ThemeColor.SEARCH_TEXT, Color.withAlpha(ink, 0xA0));
            t.set(ThemeColor.LOGO, accent);
            t.set(ThemeColor.SHADOW, Color.withAlpha(ink, 0x40));
            return t;
        }

        int text = p.text() | BLACK, secondary = p.secondary() | BLACK, surface = p.surface() | BLACK;
        boolean glass = style == VisualStyle.LIQUID_GLASS;
        // the panel itself is a deep shade of the accent hue (dark red for Morvex), not near-black
        int panel = Color.lerp(surface, dark, 0.5f);
        t.set(ThemeColor.PANEL, Color.withAlpha(panel, glass ? 0x66 : 0xEE));
        t.set(ThemeColor.PANEL_BORDER, glass ? Color.withAlpha(Color.lerp(text, bright, 0.35f), 0x50) : Color.withAlpha(Color.lerp(panel, bright, 0.40f), 0xB0));
        t.set(ThemeColor.HEADER_TEXT, Color.withAlpha(text, 0xC8));
        t.set(ThemeColor.TEXT_ON, text);
        t.set(ThemeColor.TEXT_OFF, Color.withAlpha(text, 0x66));
        t.set(ThemeColor.TEXT_DIM, Color.withAlpha(text, 0x80));
        t.set(ThemeColor.ROW_HOVER, Color.withAlpha(text, glass ? 0x16 : 0x10));
        t.set(ThemeColor.ROW_ACTIVE, Color.withAlpha(accent, glass ? 0x80 : 0x7A));
        t.set(ThemeColor.SWITCH_OFF, Color.lerp(panel, text, glass ? 0.30f : 0.22f));
        t.set(ThemeColor.SWITCH_KNOB, text);
        t.set(ThemeColor.CHIP_ON, Color.withAlpha(bright, 0x55));
        t.set(ThemeColor.CHIP_OFF, glass ? Color.withAlpha(text, 0x14) : Color.withAlpha(Color.lerp(panel, BLACK, 0.35f), 0xC0));
        t.set(ThemeColor.TRACK, glass ? Color.withAlpha(text, 0x30) : Color.lerp(panel, text, 0.16f));
        t.set(ThemeColor.SEARCH_BG, Color.withAlpha(panel, glass ? 0x66 : 0xF2));
        t.set(ThemeColor.SEARCH_TEXT, Color.withAlpha(text, 0x99));
        t.set(ThemeColor.SHADOW, Color.withAlpha(p.background() | BLACK, 0x99));
        return t;
    }
}

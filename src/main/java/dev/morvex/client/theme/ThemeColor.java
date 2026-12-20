package dev.morvex.client.theme;

/** Every colour the menu uses. Keys are what a theme file refers to. Defaults match the reference (dark glass + red). */
public enum ThemeColor {
    PANEL("panel", 0xB0262A2F),               // column background (translucent, glass shows through)
    PANEL_BORDER("panel_border", 0x22FFFFFF),
    HEADER_TEXT("header_text", 0xB8FFFFFF),
    TEXT_ON("text_on", 0xFFFFFFFF),           // enabled module name
    TEXT_OFF("text_off", 0x70C4C8D0),         // disabled module name
    TEXT_DIM("text_dim", 0x80B0B4BC),         // setting labels, bind label
    ROW_HOVER("row_hover", 0x14FFFFFF),
    ROW_ACTIVE("row_active", 0x2EFFFFFF),     // background of an enabled row
    ACCENT("accent", 0xFFE5322D),             // red: switch ON, enabled-row stripe, slider fill
    ACCENT_GLOW("accent_glow", 0x66E5322D),
    ACCENT_DARK("accent_dark", 0xFFB02420),     // deeper shade of the accent (gradient end, pressed)
    ACCENT_BRIGHT("accent_bright", 0xFFFF5A52), // lighter shade (switch ON, highlights, logo)
    ACCENT_SOFT("accent_soft", 0x33E5322D),     // faint tint of the accent (soft backgrounds)
    SWITCH_OFF("switch_off", 0xFF4A4D55),
    SWITCH_KNOB("switch_knob", 0xFFFFFFFF),
    CHIP_ON("chip_on", 0x33FFFFFF),
    CHIP_OFF("chip_off", 0x14FFFFFF),
    TRACK("track", 0x33FFFFFF),
    SEARCH_BG("search_bg", 0xB0262A2F),
    SEARCH_TEXT("search_text", 0x90FFFFFF),
    LOGO("logo", 0xFFFFFFFF),
    SHADOW("shadow", 0x66000000);

    public final String key;
    public final int def;

    ThemeColor(String key, int def) { this.key = key; this.def = def; }

    public static ThemeColor byKey(String k) {
        for (ThemeColor c : values()) if (c.key.equalsIgnoreCase(k)) return c;
        return null;
    }
}

package dev.morvex.client.gui;

import dev.morvex.render.core.Easing;

/**
 * Layout numbers measured from the reference screenshot (1000694944.png, 720 px wide), in GUI pixels.
 * Assumption to verify in stage 2: 1 screenshot px ~ 1 GUI px. All five columns are ALWAYS the same size;
 * content that does not fit is clipped and scrolled (wheel or Up/Down), the header stays fixed. No header icons.
 */
public final class GuiMetrics {
    private GuiMetrics() {}

    public static final float COL_W = 108f;          // column width
    public static final float COL_H = 230f;          // column height (was 280, -50 by request)
    public static final float GAP = 5f;              // gap between columns
    public static final float RADIUS = 9f;           // column corner radius
    public static final float PAD = 6f;              // inner padding
    public static final float HEADER_H = 26f;        // category title area
    public static final float ROW_H = 16.5f;         // module row height (compact)
    public static final float ROW_GAP = 2f;          // small gap between modules; pitch = ROW_H + ROW_GAP = 18.5
    public static final float ROW_RADIUS = 5f;
    public static final float SWITCH_W = 16f, SWITCH_H = 9f;
    public static final float SEARCH_W = 104f, SEARCH_H = 24f;
    public static final float SEARCH_GAP = 26f;      // from the bottom of the columns to the search pill
    public static final float TITLE_SIZE = 7f, ROW_TEXT_SIZE = 7f, SMALL_TEXT_SIZE = 6f;   // Inter, smaller and more compact

    // Chips of Mode/Multi settings (like the Aura target picker: animals / mobs / player): tight gap, small rounding.
    public static final float CHIP_H = 11f;
    public static final float CHIP_GAP = 2f;
    public static final float CHIP_RADIUS = 4f;
    public static final float CHIP_TEXT_SIZE = 6f;
    public static final float BIND_TEXT_SIZE = 3.5f; // bind letter next to the switch (30% smaller than 5)
    public static final float BIND_GAP = 2f;       // distance from the bind letter to the switch

    // Module switch animation: linear-ish, NO overshoot (BACK_OUT removed).
    public static final Easing SWITCH_EASING = Easing.LINEAR;
    public static final float SWITCH_MS = 140f;

    public static float totalWidth() { return 5 * COL_W + 4 * GAP; }
}

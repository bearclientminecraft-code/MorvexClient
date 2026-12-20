package dev.morvex.client.theme;

import java.util.ArrayList;
import java.util.List;

/**
 * Ready-made client themes. To add one, append an entry to {@link #ALL}; it shows up as a chip in Themes Editor.
 * "Custom" is not in the list: it is built from the colour the player picks.
 */
public final class ClientThemes {
    private ClientThemes() {}

    public record Entry(String name, Palette palette) {}

    public static final String CUSTOM = "Custom";

    public static final List<Entry> ALL = List.of(
        new Entry("Morvex", Palette.MORVEX)
    );

    /** Swatches of the "Custom color" picker: one pleasant, evenly spread colour per hue family. */
    public static final int[] CUSTOM_PALETTE = {
        0xFFD10B38, 0xFFF2802D, 0xFFF5B83D, 0xFFA8D93A, 0xFF3DBE6B, 0xFF1FB5A6,
        0xFF2EC4E6, 0xFF3B82F6, 0xFF6366F1, 0xFF9B5DE5, 0xFFD946EF, 0xFFF472B6
    };

    public static String defaultName() { return ALL.get(0).name(); }

    /** Names for the chip row: every ready-made theme, then Custom. */
    public static String[] chipNames() {
        List<String> n = new ArrayList<>();
        for (Entry e : ALL) n.add(e.name());
        n.add(CUSTOM);
        return n.toArray(new String[0]);
    }

    public static Palette find(String name) {
        for (Entry e : ALL) if (e.name().equalsIgnoreCase(name)) return e.palette();
        return ALL.get(0).palette();
    }
}

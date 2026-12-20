package dev.morvex.render.mc.text;

import java.awt.Font;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * A font family backed by java.awt fonts.
 * Looks for /assets/morvex_render/fonts/NAME-Regular.otf or .ttf (OTF wins), -Bold, -Italic, -BoldItalic on the classpath.
 * Missing Regular -> falls back to the JVM logical font (default "SansSerif"), which covers Latin and
 * Cyrillic on common systems but looks different per OS. Missing variants are synthesized from Regular.
 * Ship your own TTFs (with Cyrillic glyphs) for identical output everywhere.
 */
public final class FontFamily {
    private static final String[] SUFFIX = {"Regular", "Bold", "Italic", "BoldItalic"};

    private final String name;
    private final Font[] base = new Font[4];
    private final boolean[] provided = new boolean[4];
    private final boolean usesFallback;

    private FontFamily(String name, String logicalFallback) {
        this.name = name;
        for (int i = 0; i < 4; i++) {
            Font f = loadResource(name + "-" + SUFFIX[i] + ".otf");        // the original OpenType file first
            if (f == null) f = loadResource(name + "-" + SUFFIX[i] + ".ttf");
            if (f != null) { base[i] = f; provided[i] = true; }
        }
        if (base[0] == null) {
            base[0] = new Font(logicalFallback, Font.PLAIN, 12);
            usesFallback = true;
        } else {
            usesFallback = false;
        }
        for (int i = 1; i < 4; i++) if (base[i] == null) base[i] = base[0];
    }

    public static FontFamily load(String name, String logicalFallback) { return new FontFamily(name, logicalFallback); }

    public String name() { return name; }
    public boolean usesFallback() { return usesFallback; }

    /** Derives a font at the given pixel size with kerning enabled. */
    public Font derive(FontStyle style, float pixelSize) {
        int i = style.index();
        Font f;
        if (provided[i]) {
            f = base[i].deriveFont(Font.PLAIN, pixelSize);
        } else {
            int flags = (style.bold() ? Font.BOLD : 0) | (style.italic() ? Font.ITALIC : 0);
            f = base[i].deriveFont(flags, pixelSize);
        }
        Map<TextAttribute, Object> attrs = new HashMap<>();
        attrs.put(TextAttribute.KERNING, TextAttribute.KERNING_ON);
        return f.deriveFont(attrs);
    }

    private static Font loadResource(String file) {
        String path = "/assets/morvex_render/fonts/" + file;
        try (InputStream in = FontFamily.class.getResourceAsStream(path)) {
            if (in == null) return null;
            return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (IOException | java.awt.FontFormatException e) {
            dev.morvex.render.mc.MorvexLog.LOG.warn("Could not load font {}: {}", path, e.toString());
            return null;
        }
    }
}

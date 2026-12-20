package dev.morvex.client.modules;

import dev.morvex.client.module.Category;
import dev.morvex.client.module.Module;
import dev.morvex.client.setting.ColorSetting;
import dev.morvex.client.setting.ModeSetting;
import dev.morvex.client.setting.SliderSetting;
import dev.morvex.client.theme.ClientThemes;
import dev.morvex.client.theme.Palette;
import dev.morvex.client.theme.Theme;
import dev.morvex.client.theme.ThemeBuilder;
import dev.morvex.client.theme.VisualStyle;

import java.util.Objects;

/**
 * Misc / ThemesEditor: owns the menu theme.
 * 1) Visual theme: Dark, Light or Liquid Glass (the render's frosted glass).
 * 2) Client theme: a ready-made palette (Morvex) or Custom.
 * 3) Custom: pick one colour from the palette; accents (a darker and a lighter shade of that hue), surfaces and glow all follow it.
 * While the module is switched off the menu falls back to theme.txt / the built-in default theme (see MorvexClient#theme).
 */
public final class ThemesEditorModule extends Module {
    public static final String NAME = "ThemesEditor";

    private final ModeSetting visual = add(new ModeSetting("Visual theme", VisualStyle.DARK.title, VisualStyle.titles()));
    private final ModeSetting client = add(new ModeSetting("Client theme", ClientThemes.defaultName(), ClientThemes.chipNames()));
    private final ColorSetting custom = add(new ColorSetting("Custom color", ClientThemes.CUSTOM_PALETTE[0], ClientThemes.CUSTOM_PALETTE)
        .<ColorSetting>visibleWhen(this::isCustom));
    private final SliderSetting shade = add(new SliderSetting("Accent shade", 0f, -100f, 100f, 5f)
        .<SliderSetting>visibleWhen(this::isCustom));

    private Theme cached;
    private int cachedKey;

    public ThemesEditorModule() {
        super(NAME, "Menu theme: Dark / Light / Liquid Glass, client themes, custom colour", Category.MISC);
        setEnabledSilently(true);
    }

    private boolean isCustom() { return client.is(ClientThemes.CUSTOM); }

    public VisualStyle style() { return VisualStyle.byTitle(visual.get()); }

    /** The theme for the current settings; rebuilt only when a setting changed. */
    public Theme theme() {
        int key = Objects.hash(visual.index(), client.index(), custom.get(), shade.get());
        if (cached == null || key != cachedKey) {
            Palette p = isCustom() ? Palette.fromAccent(custom.get(), shade.get() / 100f) : ClientThemes.find(client.get());
            cached = ThemeBuilder.build(isCustom() ? ClientThemes.CUSTOM : client.get(), style(), p);
            cachedKey = key;
        }
        return cached;
    }
}

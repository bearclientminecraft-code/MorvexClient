package dev.morvex.client.modules;

import dev.morvex.client.gui.GuiMetrics;
import dev.morvex.client.module.Category;
import dev.morvex.client.module.Module;
import dev.morvex.client.setting.KeySetting;
import dev.morvex.client.setting.SliderSetting;

/**
 * Misc / GuiEditor: edits the look of the menu itself.
 * Animation speed (25..200 %, 100 = normal), Menu opacity (0..100), Corner radius (0..100, 50 = as in the reference),
 * Menu key (opens/closes the menu, default Right Shift).
 * The menu reads the EFFECTIVE values below; while the module is switched off the defaults are used.
 * Opacity scales only the alpha of panel backgrounds (columns, search pill), so text and switches stay readable at 0.
 */
public final class GuiEditorModule extends Module {
    public static final String NAME = "GuiEditor";
    public static final float DEFAULT_SPEED = 100f, DEFAULT_OPACITY = 100f, DEFAULT_ROUNDNESS = 50f;
    /** GLFW_KEY_RIGHT_SHIFT. */
    public static final int DEFAULT_MENU_KEY = 344;

    private final SliderSetting speed = add(new SliderSetting("Animation speed", DEFAULT_SPEED, 25f, 200f, 5f));
    private final SliderSetting opacity = add(new SliderSetting("Menu opacity", DEFAULT_OPACITY, 0f, 100f, 1f));
    private final SliderSetting roundness = add(new SliderSetting("Corner radius", DEFAULT_ROUNDNESS, 0f, 100f, 1f));

    private final KeySetting menuKey = add(new KeySetting("Menu key", DEFAULT_MENU_KEY));

    public GuiEditorModule() {
        super(NAME, "Menu editor: animation speed, opacity, corner radius", Category.MISC);
        setEnabledSilently(true);
    }

    /** Key that opens and closes the menu. Always the chosen value, even while the module is switched off (otherwise the menu could not be reopened with the key shown). */
    public int menuKey() { return menuKey.get(); }

    public float animationSpeedPercent() { return enabled() ? speed.get() : DEFAULT_SPEED; }

    /** Scales an animation duration: speed 200 -> half the time, 50 -> twice the time. */
    public float durationMs(float baseMs) { return baseMs * 100f / animationSpeedPercent(); }

    /** 0..1 multiplier for the alpha of panel backgrounds. */
    public float opacity() { return (enabled() ? opacity.get() : DEFAULT_OPACITY) / 100f; }

    /** 1.0 = reference rounding; 0 = square; 2.0 = double. */
    public float roundness() { return (enabled() ? roundness.get() : DEFAULT_ROUNDNESS) / 50f; }

    public float columnRadius() { return Math.min(GuiMetrics.RADIUS * roundness(), GuiMetrics.COL_W / 2f); }
    public float chipRadius() { return Math.min(GuiMetrics.CHIP_RADIUS * roundness(), GuiMetrics.CHIP_H / 2f); }
    public float rowRadius() { return Math.min(GuiMetrics.ROW_RADIUS * roundness(), GuiMetrics.ROW_H / 2f); }
}

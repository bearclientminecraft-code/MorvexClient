package dev.morvex.client;

import dev.morvex.client.bind.BindManager;
import dev.morvex.client.bind.InputState;
import dev.morvex.client.config.ConfigManager;
import dev.morvex.client.gui.ClickGuiScreen;
import dev.morvex.client.module.ModuleManager;
import dev.morvex.client.modules.BuiltinModules;
import dev.morvex.client.modules.GuiEditorModule;
import dev.morvex.client.modules.ThemesEditorModule;
import dev.morvex.client.theme.Theme;
import dev.morvex.render.mc.RenderCore;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.MouseHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLMouse;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Client entry point. Owns the module registry, binds, config and theme.
 * PORT-VERIFY (not compiled against 26.3): InputConstants#isKeyDown(Window,int), Window#handle(),
 * ClientTickEvents.END_CLIENT_TICK; names follow the 1.21.9+ / 26.x conventions used in docs/PORTING_26_3.md.
 */
public final class MorvexClient implements ClientModInitializer {
    private static ModuleManager modules;
    private static BindManager binds;
    private static ConfigManager config;
    private static Theme fileTheme = new Theme();   // theme.txt / built-in default; used while ThemesEditor is off

    public static ModuleManager modules() { return modules; }
    public static BindManager binds() { return binds; }
    public static ConfigManager config() { return config; }
    public static GuiEditorModule guiEditor() { return (GuiEditorModule) modules.get(GuiEditorModule.NAME); }
    public static ThemesEditorModule themesEditor() { return (ThemesEditorModule) modules.get(ThemesEditorModule.NAME); }
    /** The menu theme: built by ThemesEditor while it is on, otherwise theme.txt or the default. */
    public static Theme theme() {
        ThemesEditorModule te = modules == null ? null : themesEditor();
        return te != null && te.enabled() ? te.theme() : fileTheme;
    }
    public static void theme(Theme t) { fileTheme = t; }

    private static Path dir() { return FabricLoader.getInstance().getConfigDir().resolve("morvex"); }

    private boolean openKeyWasDown;
    /** Set when the menu was closed by its key: do not reopen until that key is released. */
    private static boolean suppressOpen;

    public static void menuClosed() { suppressOpen = true; }

    /** Re-reads theme.txt (if present); called every time the menu opens. */
    public static void reloadTheme() {
        try {
            Path themeFile = dir().resolve("theme.txt");
            if (Files.exists(themeFile)) fileTheme = Theme.parse(Files.readString(themeFile));
        } catch (Exception e) {
            dev.morvex.render.mc.MorvexLog.LOG.warn("Morvex theme reload failed: {}", e.toString());
        }
    }

    @Override
    public void onInitializeClient() {
        RenderCore core = RenderCore.init();           // idempotent: the render mod's own entrypoint may run first

        modules = new ModuleManager();
        BuiltinModules.register(modules);
        binds = new BindManager(modules);
        config = new ConfigManager(modules);

        try {
            config.load(dir().resolve("config.txt"));
            Path themeFile = dir().resolve("theme.txt");
            if (Files.exists(themeFile)) fileTheme = Theme.parse(Files.readString(themeFile));
        } catch (Exception e) {
            dev.morvex.render.mc.MorvexLog.LOG.warn("Morvex config/theme load failed: {}", e.toString());
        }

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> save());
    }

    public static void save() {
        try { config.save(dir().resolve("config.txt")); }
        catch (Exception e) { dev.morvex.render.mc.MorvexLog.LOG.warn("Morvex config save failed: {}", e.toString()); }
    }

    private void tick(Minecraft mc) {
        if (mc.getWindow() == null) return;
        InputState in = new InputState() {
            @Override public boolean keyDown(int k) { return InputConstants.isKeyDown(k); }
            @Override public boolean mouseDown(int b) {
                MouseHandler mouse = mc.mouseHandler;
                if (b == 0) return mouse.isLeftPressed();
                if (b == 1) return mouse.isRightPressed();
                if (b == 2) return mouse.isMiddlePressed();
                return (SDLMouse.SDL_GetMouseState((java.nio.FloatBuffer) null, (java.nio.FloatBuffer) null) & (1 << b)) != 0;
            }
        };
        binds.tick(in, mc.gui.screen() != null);

        boolean down = in.keyDown(guiEditor().menuKey());
        if (!down) suppressOpen = false;
        if (down && !openKeyWasDown && !suppressOpen && mc.gui.screen() == null && mc.level != null) {
            mc.setScreenAndShow(new ClickGuiScreen());    // PORT-VERIFY: 26.2+ name (setScreen before)
        }
        openKeyWasDown = down;
    }
}

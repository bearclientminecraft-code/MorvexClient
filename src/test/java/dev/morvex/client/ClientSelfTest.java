package dev.morvex.client;

import dev.morvex.client.bind.Bind;
import dev.morvex.client.bind.BindManager;
import dev.morvex.client.bind.InputState;
import dev.morvex.client.config.ConfigManager;
import dev.morvex.client.module.Category;
import dev.morvex.client.module.Module;
import dev.morvex.client.module.ModuleManager;
import dev.morvex.client.gui.GuiMetrics;
import dev.morvex.client.modules.BuiltinModules;
import dev.morvex.client.modules.GuiEditorModule;
import dev.morvex.client.setting.*;
import dev.morvex.client.theme.ClientThemes;
import dev.morvex.client.theme.Theme;
import dev.morvex.client.theme.ThemeColor;

import dev.morvex.render.core.Color;

import java.util.*;

/** Dependency-free checks: gradle selfTestClient (no Minecraft needed). Uses throw-away test modules. */
public final class ClientSelfTest {
    static final class ThemeBrightness { static float lum(int c) { return 0.3f * Color.r(c) + 0.59f * Color.g(c) + 0.11f * Color.b(c); } }

    static int checks, fails;

    static void ok(boolean c, String what) {
        checks++;
        if (!c) { fails++; System.out.println("FAIL: " + what); }
    }

    static final class Keys implements InputState {
        final Set<Integer> keys = new HashSet<>(), mouse = new HashSet<>();
        public boolean keyDown(int k) { return keys.contains(k); }
        public boolean mouseDown(int b) { return mouse.contains(b); }
    }

    static final class T extends Module {
        int ons, offs;
        final SliderSetting slider = new SliderSetting("Radius", 3f, 0f, 6f, 0.5f);
        final ModeSetting mode = new ModeSetting("Hit type", "Fast", "Normal", "Fast");
        T(String name, Category c, boolean bindable) {
            super(name, "test", c);
            add(slider); add(mode);
            setBindable(bindable);
        }
        @Override protected void onEnable() { ons++; }
        @Override protected void onDisable() { offs++; }
    }

    public static void main(String[] a) {
        // built-in modules: only GuiEditor (Misc)
        ModuleManager empty = new ModuleManager();
        BuiltinModules.register(empty);
        ok(empty.all().size() == 2 && empty.in(Category.MISC).size() == 2, "GuiEditor and ThemesEditor are built in");
        for (Category c : Category.values()) if (c != Category.MISC) ok(empty.in(c).isEmpty(), c + " empty");
        ok(empty.search("x").isEmpty() && empty.search("").size() == 2, "search on built-ins");

        // GuiEditor
        GuiEditorModule ge = (GuiEditorModule) empty.get("guieditor");
        ok(ge != null && ge.enabled() && ge.settings().size() == 4, "GuiEditor present with 4 settings");
        ok(ge.bindable(), "GuiEditor can be bound");
        ok(ge.animationSpeedPercent() == 100f && ge.opacity() == 1f && ge.roundness() == 1f, "GuiEditor defaults");
        ok(ge.columnRadius() == GuiMetrics.RADIUS && ge.durationMs(200f) == 200f, "default radius and duration");
        SliderSetting gSpeed = (SliderSetting) ge.settings().get(0), gOp = (SliderSetting) ge.settings().get(1), gRad = (SliderSetting) ge.settings().get(2);
        gSpeed.set(200f);
        ok(ge.durationMs(200f) == 100f, "speed 200 halves durations");
        gSpeed.set(10f);
        ok(gSpeed.get() == 25f && ge.durationMs(200f) == 800f, "speed clamps at 25 -> 4x slower");
        gOp.set(0f);
        ok(ge.opacity() == 0f, "opacity 0");
        gOp.set(250f);
        ok(ge.opacity() == 1f, "opacity clamps at 100");
        gOp.set(40f);
        ok(Math.abs(ge.opacity() - 0.4f) < 1e-6f, "opacity 40 -> 0.4");
        gRad.set(0f);
        ok(ge.columnRadius() == 0f && ge.rowRadius() == 0f, "radius 0 = square");
        gRad.set(100f);
        ok(ge.columnRadius() == 18f && ge.rowRadius() == GuiMetrics.ROW_H / 2f, "radius 100: doubled, rows capped to a pill");
        ge.setEnabled(false);
        ok(ge.opacity() == 1f && ge.roundness() == 1f && ge.durationMs(200f) == 200f, "module off -> defaults");
        ge.setEnabled(true);
        ok(ge.opacity() == 0.4f, "module on -> own values again");
        ok(Category.EMPTY_TEXT.equals("No modules in this category yet") && Category.NOTHING_FOUND.equals("Nothing found"), "empty and no-result texts");

        // menu key
        dev.morvex.client.setting.KeySetting mk = (dev.morvex.client.setting.KeySetting) ge.settings().get(3);
        ok(ge.menuKey() == 344 && mk.label().equals("RSHIFT"), "menu key defaults to Right Shift");
        mk.set(70);
        ok(ge.menuKey() == 70 && mk.label().equals("F"), "menu key can be changed");
        mk.set(256);
        ok(ge.menuKey() == 344, "ESC is refused as menu key");
        mk.set(70); ge.setEnabled(false);
        ok(ge.menuKey() == 70, "menu key survives module off");
        ge.setEnabled(true);
        String keyDump = new ConfigManager(empty).dump();
        mk.reset();
        new ConfigManager(empty).apply(keyDump);
        ok(ge.menuKey() == 70, "menu key config roundtrip");
        mk.deserialize("abc");
        ok(ge.menuKey() == 70, "bad menu key text ignored");
        mk.reset();
        ok(ge.menuKey() == 344, "menu key reset");

        ModuleManager mm = new ModuleManager();
        T aura = new T("Aura", Category.COMBAT, true), sprint = new T("AutoSprint", Category.MOVEMENT, true),
          shadows = new T("Shadows", Category.VISUAL, true), tshadow = new T("TextShadow", Category.VISUAL, true),
          service = new T("Service", Category.MISC, false);
        for (Module m : List.of(aura, sprint, shadows, tshadow, service)) mm.register(m);
        try { mm.register(new T("aura", Category.COMBAT, true)); ok(false, "duplicate must throw"); } catch (IllegalArgumentException e) { ok(true, ""); }
        ok(mm.in(Category.VISUAL).size() == 2 && mm.in(Category.PLAYER).isEmpty(), "category lists");

        // toggle callbacks
        aura.toggle(); aura.toggle(); aura.setEnabled(false);
        ok(aura.ons == 1 && aura.offs == 1 && !aura.enabled(), "toggle runs hooks once, no repeat when unchanged");

        // settings
        ok(aura.slider.get() == 3f, "slider default");
        aura.slider.set(1000f);
        ok(aura.slider.get() == 6f, "slider clamps");
        aura.slider.setFraction(0.25f);
        ok(aura.slider.get() == 1.5f && aura.slider.display().equals("1.5"), "fraction + display");
        aura.mode.next();
        ok(aura.mode.is("Normal"), "mode wraps");
        aura.mode.set("NOPE");
        ok(aura.mode.is("Normal"), "unknown mode ignored");
        MultiSetting ms = new MultiSetting("Targets", List.of("Players", "Mobs", "Animals"), List.of("Players", "x"));
        ok(ms.has("Players") && !ms.has("x"), "multi defaults filter unknown");
        ms.toggle("Mobs"); ms.toggle("Players");
        ok(ms.has("Mobs") && !ms.has("Players"), "multi toggle");
        ms.deserialize("Animals, Mobs, bogus");
        ok(ms.get().size() == 2, "multi deserialize");
        BoolSetting bs = new BoolSetting("A", false), dep = new BoolSetting("B", true).visibleWhen(bs::on);
        ok(!dep.visible(), "hidden while A off");
        bs.set(true);
        ok(dep.visible(), "visible when A on");

        // search
        ok(mm.search("").size() == 5, "empty query = all");
        ok(mm.search("SH").get(0).name().equals("Shadows"), "prefix first");
        ok(mm.search("tsh").get(0).name().equals("TextShadow"), "contains");
        ok(mm.search("zzz").isEmpty(), "no match");
        ok(mm.search("tsw").stream().anyMatch(m -> m.name().equals("TextShadow")), "subsequence");

        // bind labels
        ok(Bind.NONE.label().equals("-"), "unbound -> dash");
        ok(Bind.key(82).label().equals("R") && Bind.key(65).label().equals("A"), "letters");
        ok(Bind.key(340).label().equals("LSHIFT") && Bind.key(291).label().equals("F2"), "special keys");
        ok(Bind.mouse(3).label().equals("MOUSE 4") && Bind.mouse(4).label().equals("MOUSE 5"), "MOUSE 4 / MOUSE 5");
        ok(Bind.mouse(2).label().equals("WHEEL") && Bind.mouseAllowed(2), "wheel click can be bound and is labelled WHEEL");
        ok(aura.bindLabel().equals("-"), "module shows dash when unbound");
        aura.bind(Bind.key(82));
        ok(aura.bindLabel().equals("R"), "module shows letter when bound");
        aura.bind(Bind.mouse(4));
        ok(aura.bindLabel().equals("MOUSE 5"), "module shows MOUSE 5");
        aura.bind(Bind.NONE);

        // forbidden: ESC, LMB, RMB
        ok(Bind.key(256).equals(Bind.NONE), "ESC cannot be a bind");
        ok(Bind.mouse(0).equals(Bind.NONE) && Bind.mouse(1).equals(Bind.NONE), "LMB / RMB cannot be binds");
        ok(Bind.parse("key:256").equals(Bind.NONE) && Bind.parse("mouse:0").equals(Bind.NONE) && Bind.parse("mouse:1").equals(Bind.NONE), "parse refuses forbidden");
        ok(Bind.parse(Bind.key(82).serialize()).equals(Bind.key(82)) && Bind.parse("mouse:3").equals(Bind.mouse(3)), "parse roundtrip");
        ok(Bind.parse("garbage").equals(Bind.NONE) && Bind.parse("key:xx").equals(Bind.NONE), "parse bad");

        // non-bindable module
        ok(!service.bindable() && aura.bindable(), "bindable flags");
        service.bind(Bind.key(82));
        ok(!service.bind().isBound(), "non-bindable ignores bind");
        ok(service.bindLabel().isEmpty(), "non-bindable has NO label (not even dash)");

        // bind manager
        BindManager bm = new BindManager(mm);
        Keys in = new Keys();
        shadows.bind(Bind.key(82));
        bm.tick(in, false);
        in.keys.add(82); bm.tick(in, false);
        ok(shadows.enabled(), "press toggles on");
        bm.tick(in, false);
        ok(shadows.enabled(), "held key does not retrigger");
        in.keys.clear(); bm.tick(in, false);
        in.keys.add(82); bm.tick(in, true);
        ok(shadows.enabled(), "blocked while screen open");
        in.keys.clear(); bm.tick(in, false);
        in.keys.add(82); bm.tick(in, false);
        ok(!shadows.enabled(), "toggles off");
        tshadow.bind(Bind.mouse(3));
        in.keys.clear(); bm.tick(in, false);
        in.mouse.add(3); bm.tick(in, false);
        ok(tshadow.enabled(), "mouse bind toggles");

        // listening
        bm.startListening(service);
        ok(bm.listening() == null, "cannot listen for non-bindable");
        bm.startListening(tshadow);
        ok(bm.captureKey(70) && tshadow.bind().equals(Bind.key(70)) && bm.listening() == null, "capture key");
        bm.startListening(tshadow);
        ok(bm.captureMouse(4) && tshadow.bind().equals(Bind.mouse(4)), "capture mouse 5");
        bm.startListening(tshadow);
        ok(bm.captureMouse(0) && tshadow.bind().equals(Bind.mouse(4)) && bm.listening() == null, "LMB cancels, bind kept");
        bm.startListening(tshadow);
        ok(bm.captureMouse(1) && tshadow.bind().equals(Bind.mouse(4)) && bm.listening() == null, "RMB cancels, bind kept");
        bm.startListening(tshadow);
        bm.captureKey(BindManager.KEY_ESCAPE);
        ok(tshadow.bind().equals(Bind.mouse(4)) && bm.listening() == null, "ESC cancels, bind kept");
        bm.startListening(tshadow);
        bm.captureKey(BindManager.KEY_BACKSPACE);
        ok(!tshadow.bind().isBound() && tshadow.bindLabel().equals("-"), "BACKSPACE clears -> dash");
        ok(!bm.captureKey(65) && !bm.captureMouse(3), "not listening -> not consumed");
        tshadow.bind(Bind.key(70));
        bm.startListening(tshadow);
        boolean before = tshadow.enabled();
        in.keys.clear(); bm.tick(in, false); in.keys.add(70); bm.tick(in, false);
        ok(tshadow.enabled() == before, "binds do not fire while listening");
        bm.stopListening();

        // Themes Editor
        dev.morvex.client.modules.ThemesEditorModule te = (dev.morvex.client.modules.ThemesEditorModule) empty.get("themeseditor");
        ok(te != null && te.enabled() && te.category() == Category.MISC && te.settings().size() == 4, "ThemesEditor in Misc with 4 settings");
        ModeSetting visualS = (ModeSetting) te.settings().get(0), clientS = (ModeSetting) te.settings().get(1);
        ColorSetting colorS = (ColorSetting) te.settings().get(2);
        SliderSetting shadeS = (SliderSetting) te.settings().get(3);
        ok(visualS.modes().equals(List.of("Dark", "Light", "Liquid Glass")) && visualS.is("Dark"), "visual themes");
        ok(clientS.modes().equals(List.of("Morvex", "Custom")) && clientS.is("Morvex"), "client themes: Morvex + Custom");
        ok(!colorS.visible() && !shadeS.visible(), "custom colour hidden while a ready-made theme is chosen");
        Theme dk = te.theme();
        ok(dk.get(ThemeColor.ACCENT) == 0xFFA80027 && dk.get(ThemeColor.ACCENT_BRIGHT) == 0xFFD10B38, "Morvex accents A80027 / D10B38");
        ok(dk.get(ThemeColor.TEXT_ON) == 0xFFF2ECEE && !dk.glass(), "Morvex text, Dark is flat");
        ok(te.theme() == dk, "theme cached while settings are unchanged");
        visualS.set("Liquid Glass");
        Theme lg = te.theme();
        ok(lg != dk && lg.glass() && Color.a(lg.get(ThemeColor.PANEL)) < Color.a(dk.get(ThemeColor.PANEL)), "Liquid Glass: glass on, panel more transparent");
        visualS.set("Light");
        Theme lt = te.theme();
        ok(!lt.glass() && Color.r(lt.get(ThemeColor.PANEL)) > 200 && Color.r(lt.get(ThemeColor.TEXT_ON)) < 80, "Light: bright panel, dark text");
        clientS.set("Custom");
        ok(colorS.visible() && shadeS.visible(), "custom colour shown for Custom");
        visualS.set("Dark");
        for (int sw : ClientThemes.CUSTOM_PALETTE) {
            colorS.set(sw);
            Theme ct = te.theme();
            float[] ha = java.awt.Color.RGBtoHSB(Color.r(ct.get(ThemeColor.ACCENT)), Color.g(ct.get(ThemeColor.ACCENT)), Color.b(ct.get(ThemeColor.ACCENT)), null);
            float[] hb = java.awt.Color.RGBtoHSB(Color.r(sw), Color.g(sw), Color.b(sw), null);
            float dh = Math.abs(ha[0] - hb[0]); dh = Math.min(dh, 1f - dh);
            ok(dh < 0.03f, "accent keeps the picked hue: " + Integer.toHexString(sw));
            ok(ThemeBrightness.lum(ct.get(ThemeColor.ACCENT_BRIGHT)) >= ThemeBrightness.lum(ct.get(ThemeColor.ACCENT)), "bright accent is lighter: " + Integer.toHexString(sw));
        }
        shadeS.set(100f); int litB = te.theme().get(ThemeColor.ACCENT_BRIGHT);
        shadeS.set(-100f); int dimB = te.theme().get(ThemeColor.ACCENT_BRIGHT);
        ok(ThemeBrightness.lum(litB) > ThemeBrightness.lum(dimB), "accent shade slider lightens / darkens");
        colorS.set(0x3B82F6);
        ok(colorS.serialize().equals("#3B82F6") && colorS.selected() == 7, "colour serialises, swatch selected");
        String themeDump = new ConfigManager(empty).dump();
        colorS.set(0xD10B38); clientS.set("Morvex"); visualS.set("Dark"); shadeS.set(0f);
        new ConfigManager(empty).apply(themeDump);
        ok(clientS.is("Custom") && colorS.get() == 0xFF3B82F6 && visualS.is("Dark"), "theme settings config roundtrip");
        Theme gl = new Theme(); gl.glass(false);
        ok(!Theme.parse(gl.toText()).glass() && Theme.parse("glass = true").glass(), "glass flag in theme file");
        te.setEnabled(false);
        ok(!te.enabled(), "ThemesEditor can be switched off (menu falls back to file/default theme)");
        te.setEnabled(true);

        // config roundtrip
        aura.bind(Bind.key(66)); aura.slider.set(4f); aura.mode.set("Fast"); aura.setEnabled(true);
        String dump = new ConfigManager(mm).dump();
        ModuleManager mm2 = new ModuleManager();
        T aura2 = new T("Aura", Category.COMBAT, true);
        mm2.register(aura2);
        new ConfigManager(mm2).apply(dump);
        ok(aura2.bind().equals(Bind.key(66)) && aura2.slider.get() == 4f && aura2.mode.is("Fast") && aura2.enabled(), "config roundtrip");
        new ConfigManager(mm2).apply("garbage\n=x\nAura.Radius = abc\nNope.enabled = true\nAura.bind = mouse:0");
        ok(aura2.slider.get() == 4f && !aura2.bind().isBound(), "bad lines ignored, forbidden bind dropped");

        // theme
        ok(new Theme().get(ThemeColor.ACCENT) == 0xFFE5322D, "default accent red");
        Theme p = Theme.parse("# c\nname = Test\naccent = #00FF00\npanel = #11223344\nbogus = #fff\nlogo = zz\nno equals");
        ok(p.name().equals("Test") && p.get(ThemeColor.ACCENT) == 0xFF00FF00 && p.get(ThemeColor.PANEL) == 0x44112233, "theme parse");
        ok(p.get(ThemeColor.TEXT_ON) == ThemeColor.TEXT_ON.def, "missing key keeps default");
        ok(p.warnings().size() == 3, "3 warnings: " + p.warnings());
        Theme round = Theme.parse(p.toText());
        boolean same = true;
        for (ThemeColor c : ThemeColor.values()) same &= round.get(c) == p.get(c);
        ok(same, "theme text roundtrip");

        System.out.println(checks + " checks, " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}

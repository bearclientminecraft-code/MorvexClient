package dev.morvex.client.gui;

import dev.morvex.client.MorvexClient;
import dev.morvex.client.bind.Bind;
import dev.morvex.client.bind.BindManager;
import dev.morvex.client.module.Category;
import dev.morvex.client.module.Module;
import dev.morvex.client.modules.GuiEditorModule;
import dev.morvex.client.setting.BoolSetting;
import dev.morvex.client.setting.ColorSetting;
import dev.morvex.client.setting.KeySetting;
import dev.morvex.client.setting.ModeSetting;
import dev.morvex.client.setting.MultiSetting;
import dev.morvex.client.setting.SliderSetting;
import dev.morvex.client.theme.Theme;
import dev.morvex.client.theme.ThemeColor;
import dev.morvex.render.core.AnimationRenderer;
import dev.morvex.render.core.Color;
import dev.morvex.render.core.CornerRadii;
import dev.morvex.render.core.Easing;
import dev.morvex.render.mc.Render2D;
import dev.morvex.render.mc.RenderCore;
import dev.morvex.render.mc.TextRenderer;
import dev.morvex.render.mc.text.FontStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;      // PORT-VERIFY: package of the 26.x input events
import net.minecraft.client.input.KeyEvent;            // PORT-VERIFY
import net.minecraft.client.input.MouseButtonEvent;    // PORT-VERIFY
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Click GUI: five equal glass columns, module rows, expandable settings, search pill (stages 2 + 3).
 * Drawing records "hit" rectangles; input handlers test the mouse against the hits of the last drawn frame,
 * so clicks always match exactly what is on screen.
 *
 * Mouse: LMB toggles a module (or a setting), RMB expands settings, MMB starts bind capture.
 * Keys: Up/Down scroll the column under the cursor (Visual if none), wheel scrolls the column under the cursor,
 * printable characters go to the search, Backspace edits it, ESC or the menu key closes the menu.
 * The menu key is GuiEditor's "Menu key" setting (default Right Shift); it also opens the menu (see MorvexClient).
 */
public final class ClickGuiScreen extends Screen {
    private static final Category[] CATS = Category.values();
    private static final int VISUAL = Category.VISUAL.ordinal();
    private static final String ICON_FONT = "MorvexCut";
    private static final float SCROLL_STEP = 22f;
    private static final int MAX_QUERY = 24;
    private static final int KEY_ESCAPE = 256, KEY_BACKSPACE = 259, KEY_DELETE = 261, KEY_DOWN = 264, KEY_UP = 265;

    /** Stable animation key (records have value equality). */
    private record K(Object owner, String what) {}

    private enum Kind { ROW, BOOL, SLIDER, CHIP_MODE, CHIP_MULTI, KEY, SWATCH }

    /** Clickable area: rect (x,y,w,h) limited by clip rect (cx,cy,cw,ch). tx/tw are the slider track. */
    private record Hit(Kind kind, float x, float y, float w, float h, float cx, float cy, float cw, float ch,
                       Object target, String option, float tx, float tw) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h
                && px >= cx && px < cx + cw && py >= cy && py < cy + ch;
        }
    }

    // ---- state ----
    private final float[] scrollTarget = new float[CATS.length];     // where each column wants to be (px)
    private final float[] maxScroll = new float[CATS.length];        // measured while drawing
    private final float[][] colRect = new float[CATS.length][4];     // x, y, w, h of each column
    private final Set<Module> expanded = new HashSet<>();            // modules with open settings
    private String query = "";                                       // search text
    private final List<Hit> hits = new ArrayList<>();
    private KeySetting capturing;                                    // key setting waiting for a key
    private SliderSetting dragging;                                  // slider being dragged
    private float dragTx, dragTw;

    // ---- per-frame context ----
    private Render2D r;
    private TextRenderer t;
    private Theme th;
    private AnimationRenderer anim;
    private GuiEditorModule ge;
    private float alpha;
    private int mx, my;
    private float hcx, hcy, hcw, hch;                                // current hit clip

    public ClickGuiScreen() {
        super(Component.literal("Morvex"));
        MorvexClient.reloadTheme();                                  // theme file is re-read on every open
    }

    @Override public boolean isPauseScreen() { return false; }

    /** No vanilla dimming: the scene stays sharp so the glass/blur has something to show. */
    @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {}   // PORT-VERIFY

    /** Screen closed (any way): save config, stop capturing, and do not reopen while the menu key is still held. */
    @Override
    public void removed() {                                          // PORT-VERIFY: Screen#removed
        BindManager bm = MorvexClient.binds();
        if (bm != null) bm.stopListening();
        MorvexClient.save();
        MorvexClient.menuClosed();
        super.removed();
    }

    // =========================================================================================================
    // INPUT
    // =========================================================================================================

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {     // PORT-VERIFY: signature
        int button = e.button();
        BindManager bm = MorvexClient.binds();

        if (bm.listening() != null) { bm.captureMouse(button); return true; }  // any button: bind it (LMB/RMB cancel)
        if (capturing != null) { capturing = null; return true; }              // a mouse click cancels key capture

        Hit h = hitAt(e.x(), e.y());
        if (h == null) return super.mouseClicked(e, doubleClick);

        switch (h.kind) {
            case ROW -> {
                Module m = (Module) h.target;
                if (button == 0) m.toggle();
                else if (button == 1) { if (m.hasSettings()) setExpanded(m, !expanded.contains(m)); }
                else if (button == 2) bm.startListening(m);
            }
            case BOOL -> { if (button == 0) { BoolSetting b = (BoolSetting) h.target; b.set(!b.on()); } }
            case SLIDER -> {
                if (button == 0) {
                    dragging = (SliderSetting) h.target;
                    dragTx = h.tx; dragTw = h.tw;
                    dragTo(e.x());
                }
            }
            case CHIP_MODE -> { if (button == 0) ((ModeSetting) h.target).set(h.option); }
            case CHIP_MULTI -> { if (button == 0) ((MultiSetting) h.target).toggle(h.option); }
            case KEY -> { if (button == 0) capturing = (KeySetting) h.target; }
            case SWATCH -> { if (button == 0) { ColorSetting cs = (ColorSetting) h.target; cs.set(cs.swatch(Integer.parseInt(h.option))); } }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {    // PORT-VERIFY: signature
        if (dragging != null) { dragTo(e.x()); return true; }
        return super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {                         // PORT-VERIFY: signature
        if (dragging != null) { dragging = null; return true; }
        return super.mouseReleased(e);
    }

    private void dragTo(double x) {
        if (dragging == null || dragTw <= 0f) return;
        dragging.setFraction((float) ((x - dragTx) / dragTw));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {   // PORT-VERIFY: signature
        int c = columnAt(x, y);
        if (c < 0) return super.mouseScrolled(x, y, scrollX, scrollY);
        scrollBy(c, (float) (-scrollY * SCROLL_STEP));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {                                    // PORT-VERIFY: signature
        int key = e.key();
        BindManager bm = MorvexClient.binds();

        if (bm.listening() != null) { bm.captureKey(key); return true; }       // ESC cancels, Backspace/Delete clear

        if (capturing != null) {
            if (key == KEY_ESCAPE) { /* cancel */ }
            else if (key == KEY_BACKSPACE || key == KEY_DELETE) capturing.reset();
            else if (Bind.keyAllowed(key)) capturing.set(key);
            else return true;
            capturing = null;
            return true;
        }

        if (key == KEY_ESCAPE || (key == MorvexClient.guiEditor().menuKey() && !printable(key))) {
            onClose();                                                          // PORT-VERIFY: Screen#onClose
            return true;
        }

        if (key == KEY_UP || key == KEY_DOWN) {
            int c = columnAt(mx, my);
            scrollBy(c < 0 ? VISUAL : c, key == KEY_UP ? -SCROLL_STEP : SCROLL_STEP);
            return true;
        }

        if (key == KEY_BACKSPACE && !query.isEmpty()) {
            setQuery(query.substring(0, query.length() - 1));
            return true;
        }
        return super.keyPressed(e);
    }

    @Override
    public boolean charTyped(CharacterEvent e) {                               // PORT-VERIFY: signature
        int cp = e.codepoint();
        if (MorvexClient.binds().listening() != null || capturing != null) return true;
        if (cp < 32 || cp == 127 || Character.isISOControl(cp)) return false;
        if (query.length() < MAX_QUERY) setQuery(query + new String(Character.toChars(cp)));
        return true;
    }

    /** Letters, digits and space are typed into the search, so they must not also close the menu. */
    private static boolean printable(int glfwKey) { return glfwKey >= 32 && glfwKey <= 96; }

    private void setQuery(String q) {
        query = q;
        java.util.Arrays.fill(scrollTarget, 0f);
    }

    private void scrollBy(int col, float delta) {
        scrollTarget[col] = Math.max(0f, Math.min(maxScroll[col], scrollTarget[col] + delta));
    }

    private int columnAt(double x, double y) {
        for (int i = 0; i < CATS.length; i++) {
            float[] c = colRect[i];
            if (x >= c[0] && x < c[0] + c[2] && y >= c[1] && y < c[1] + c[3]) return i;
        }
        return -1;
    }

    private Hit hitAt(double x, double y) {
        for (int i = hits.size() - 1; i >= 0; i--) if (hits.get(i).contains(x, y)) return hits.get(i);
        return null;
    }

    // ---- state accessors ----
    public float scroll(Category c) { return scrollTarget[c.ordinal()]; }
    public void setScroll(Category c, float px) { scrollTarget[c.ordinal()] = Math.max(0f, Math.min(maxScroll[c.ordinal()], px)); }
    public boolean isExpanded(Module m) { return expanded.contains(m); }
    public void setExpanded(Module m, boolean on) { if (on) expanded.add(m); else expanded.remove(m); }
    public String query() { return query; }

    // =========================================================================================================
    // DRAWING
    // =========================================================================================================

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        RenderCore core = RenderCore.get();
        this.r = core.render2d();
        this.t = core.text();
        this.th = MorvexClient.theme();
        this.anim = core.animation();
        this.ge = MorvexClient.guiEditor();
        this.mx = mx;
        this.my = my;
        hits.clear();

        float open = anim.animateFrom(new K(this, "open"), 0f, 1f, ge.durationMs(220f), Easing.CUBIC_OUT);
        this.alpha = Math.min(1f, open);
        float oy = (1f - open) * 10f;

        float totalW = GuiMetrics.totalWidth();
        float blockH = GuiMetrics.COL_H + GuiMetrics.SEARCH_GAP + GuiMetrics.SEARCH_H;
        float x0 = (width - totalW) / 2f;
        float y0 = (height - blockH) / 2f + oy;

        boolean noResults = !query.isBlank() && MorvexClient.modules().search(query).isEmpty();

        r.begin(g);
        for (int i = 0; i < CATS.length; i++) {
            drawColumn(CATS[i], i, x0 + i * (GuiMetrics.COL_W + GuiMetrics.GAP), y0, noResults);
        }
        drawSearch((width - GuiMetrics.SEARCH_W) / 2f, y0 + GuiMetrics.COL_H + GuiMetrics.SEARCH_GAP);
        r.end();

        super.extractRenderState(g, mx, my, delta);
    }

    // ---- colours ----
    private int col(ThemeColor c) { return Color.mulAlpha(th.get(c), alpha); }
    private int col(ThemeColor c, float a) { return Color.mulAlpha(th.get(c), alpha * a); }
    private int mix(ThemeColor a, ThemeColor b, float k) { return Color.mulAlpha(Color.lerp(th.get(a), th.get(b), k), alpha); }
    private float ms(float base) { return ge.durationMs(base); }

    /** Liquid Glass theme: the render's frosted glass; Dark / Light: a flat translucent fill. */
    private void panel(float x, float y, float w, float h, CornerRadii cr, int tint) {
        if (th.glass()) r.glass(x, y, w, h, cr, tint);
        else r.roundRect(x, y, w, h, cr, tint);
    }

    private void addHit(Kind k, float x, float y, float w, float h, Object target, String option, float tx, float tw) {
        hits.add(new Hit(k, x, y, w, h, hcx, hcy, hcw, hch, target, option, tx, tw));
    }

    // ================= column =================
    private void drawColumn(Category cat, int idx, float x, float y, boolean noResults) {
        float w = GuiMetrics.COL_W, h = GuiMetrics.COL_H, rad = ge.columnRadius();
        CornerRadii cr = CornerRadii.of(rad);
        colRect[idx][0] = x; colRect[idx][1] = y; colRect[idx][2] = w; colRect[idx][3] = h;

        r.shadow(x, y, w, h, cr, 14, 0, 4, col(ThemeColor.SHADOW));
        panel(x, y, w, h, cr, Color.mulAlpha(th.get(ThemeColor.PANEL), alpha * ge.opacity()));
        r.border(x, y, w, h, cr, 1f, col(ThemeColor.PANEL_BORDER));

        String title = cat.title();
        float ts = GuiMetrics.TITLE_SIZE;
        t.draw(r, title, x + GuiMetrics.PAD + 1f, y + (GuiMetrics.HEADER_H - t.lineHeight(ts, FontStyle.REGULAR)) / 2f,
            ts, col(ThemeColor.HEADER_TEXT));                       // left-aligned, in line with the module names

        float vx = x + GuiMetrics.PAD, vw = w - 2 * GuiMetrics.PAD;
        float vy = y + GuiMetrics.HEADER_H, vh = h - GuiMetrics.HEADER_H - GuiMetrics.PAD;
        hcx = vx; hcy = vy; hcw = vw; hch = vh;

        List<Module> mods = visibleModules(cat);
        if (mods.isEmpty()) {
            maxScroll[idx] = 0f;
            scrollTarget[idx] = 0f;
            String msg = query.isBlank() ? Category.EMPTY_TEXT : (noResults && idx == VISUAL ? Category.NOTHING_FOUND : null);
            if (msg != null) {
                r.pushClip(vx, vy, vw, vh);
                t.drawCentered(r, msg, x + w / 2f, vy + 8f, GuiMetrics.SMALL_TEXT_SIZE, col(ThemeColor.TEXT_DIM), FontStyle.REGULAR, false);
                r.popClip();
            }
            return;
        }

        float content = 0f;
        for (Module m : mods) content += ROW_PITCH() + settingsSlot(m);
        float visibleContent = content - GuiMetrics.ROW_GAP;
        maxScroll[idx] = Math.max(0f, visibleContent - vh);
        scrollTarget[idx] = Math.min(Math.max(0f, scrollTarget[idx]), maxScroll[idx]);
        float off = anim.animate(new K(this, "scroll" + idx), scrollTarget[idx], ms(130f), Easing.QUAD_OUT);
        off = Math.min(Math.max(0f, off), maxScroll[idx]);

        r.pushClip(vx, vy, vw, vh);
        float cy = vy - off;
        for (Module m : mods) {
            float slot = settingsSlot(m);
            if (cy + GuiMetrics.ROW_H + slot >= vy && cy <= vy + vh) {
                drawRow(m, vx, cy, vw, vy, vh);
                if (slot > 0f) drawSettingsPanel(m, vx, cy + GuiMetrics.ROW_H + 2f, vw, vx, vy, vw, vh);
            }
            cy += ROW_PITCH() + slot;
        }
        r.popClip();

        if (maxScroll[idx] > 0f) {
            float th2 = Math.max(10f, vh * vh / visibleContent);
            float ty = vy + (vh - th2) * (off / maxScroll[idx]);
            r.roundRect(x + w - 3f, ty, 1.5f, th2, 0.75f, col(ThemeColor.TRACK));
        }
    }

    private static float ROW_PITCH() { return GuiMetrics.ROW_H + GuiMetrics.ROW_GAP; }

    private List<Module> visibleModules(Category cat) {
        List<Module> in = MorvexClient.modules().in(cat);
        if (query.isBlank()) return in;
        Set<Module> hit = new HashSet<>(MorvexClient.modules().search(query));
        List<Module> out = new ArrayList<>();
        for (Module m : in) if (hit.contains(m)) out.add(m);
        return out;
    }

    // ================= module row =================
    private void drawRow(Module m, float x, float y, float w, float vy, float vh) {
        float h = GuiMetrics.ROW_H, rr = ge.rowRadius();
        boolean inView = my >= vy && my < vy + vh;
        boolean hovered = inView && mx >= x && mx < x + w && my >= y && my < y + h;
        addHit(Kind.ROW, x, y, w, h, m, null, 0f, 0f);

        float on = anim.animate(new K(m, "on"), m.enabled(), ms(GuiMetrics.SWITCH_MS), GuiMetrics.SWITCH_EASING);
        float hov = anim.animate(new K(m, "hover"), hovered ? 1f : 0f, ms(110f), Easing.QUAD_OUT);

        if (hov > 0.01f) r.roundRect(x, y, w, h, rr, col(ThemeColor.ROW_HOVER, hov));
        if (on > 0.01f) {
            r.roundRect(x, y, w, h, rr, col(ThemeColor.ROW_ACTIVE, on));
        }

        float sw = GuiMetrics.SWITCH_W, sh = GuiMetrics.SWITCH_H;
        float sx = x + w - sw - 5f, sy = y + (h - sh) / 2f;
        drawSwitch(sx, sy, sw, sh, on);

        float textRight = sx - 4f;
        String bind = m.bindLabel();
        boolean listening = MorvexClient.binds().isListening(m);
        if (listening) bind = "...";
        if (!bind.isEmpty()) {
            float ba = listening || m.bind().isBound() ? 1f : hov;
            if (ba > 0.01f) {
                float s = GuiMetrics.BIND_TEXT_SIZE;
                float bw = t.width(bind, s, FontStyle.REGULAR);
                t.draw(r, bind, sx - GuiMetrics.BIND_GAP - bw, y + (h - t.lineHeight(s, FontStyle.REGULAR)) / 2f, s,
                    listening ? col(ThemeColor.ACCENT_BRIGHT, ba) : col(ThemeColor.TEXT_DIM, ba * 0.7f));   // small grey label right next to the switch
                textRight = sx - GuiMetrics.BIND_GAP - bw - 4f;
            }
        }

        float s = GuiMetrics.ROW_TEXT_SIZE;
        String name = fit(m.name(), s, textRight - (x + 6f));
        t.draw(r, name, x + 6f, y + (h - t.lineHeight(s, FontStyle.REGULAR)) / 2f, s,
            mix(ThemeColor.TEXT_OFF, ThemeColor.TEXT_ON, on));
    }

    private void drawSwitch(float x, float y, float w, float h, float on) {
        r.roundRect(x, y, w, h, h / 2f, mix(ThemeColor.SWITCH_OFF, ThemeColor.ACCENT_BRIGHT, on));
        float kr = h / 2f - 1.5f;
        float kx = x + 1.5f + kr + on * (w - 3f - 2f * kr);
        r.circle(kx, y + h / 2f, kr, col(ThemeColor.SWITCH_KNOB));
    }

    private String fit(String s, float size, float maxW) {
        if (t.width(s, size, FontStyle.REGULAR) <= maxW) return s;
        String e = "...";
        int n = s.length();
        while (n > 1 && t.width(s.substring(0, n) + e, size, FontStyle.REGULAR) > maxW) n--;
        return s.substring(0, n) + e;
    }

    // ================= settings =================
    private static final float PANEL_PAD = 4f, SET_GAP = 2f, MINI_W = 12f, MINI_H = 7f;

    private float settingsSlot(Module m) {
        if (!m.hasSettings()) return 0f;
        float e = anim.animate(new K(m, "exp"), expanded.contains(m) ? 1f : 0f, ms(180f), Easing.CUBIC_OUT);
        if (e < 0.005f) return 0f;
        return (settingsHeight(m, GuiMetrics.COL_W - 2 * GuiMetrics.PAD) + 2f) * e;
    }

    private float settingsHeight(Module m, float w) {
        float inner = layoutSettings(m, 0f, 0f, w - 2 * PANEL_PAD, false, 1f);
        return inner <= 0f ? 0f : inner + 2 * PANEL_PAD;
    }

    private void drawSettingsPanel(Module m, float x, float y, float w, float vx, float vy, float vw, float vh) {
        float e = anim.animate(new K(m, "exp"), expanded.contains(m) ? 1f : 0f, ms(180f), Easing.CUBIC_OUT);
        float full = settingsHeight(m, w);
        if (full <= 0f) return;
        float shown = full * Math.min(1f, e);
        // clicks are only accepted inside the visible part of the panel and inside the column viewport
        float nx = Math.max(vx, x), ny = Math.max(vy, y);
        float nx2 = Math.min(vx + vw, x + w), ny2 = Math.min(vy + vh, y + shown);
        hcx = nx; hcy = ny; hcw = Math.max(0f, nx2 - nx); hch = Math.max(0f, ny2 - ny);

        r.pushClip(x, y, w, shown);
        r.roundRect(x, y, w, full, ge.rowRadius(), col(ThemeColor.ROW_HOVER, 0.7f * e));
        layoutSettings(m, x + PANEL_PAD, y + PANEL_PAD, w - 2 * PANEL_PAD, true, Math.min(1f, e));
        r.popClip();
        hcx = vx; hcy = vy; hcw = vw; hch = vh;
    }

    /** Lays out (and, when {@code draw}, paints and registers hits for) all visible settings. Returns the height. */
    private float layoutSettings(Module m, float x, float y, float w, boolean draw, float fade) {
        float cy = y;
        float ls = GuiMetrics.SMALL_TEXT_SIZE;
        float lh = t.lineHeight(ls, FontStyle.REGULAR);
        for (var s : m.settings()) {
            if (!s.visible()) continue;
            if (s instanceof BoolSetting b) {
                float h = MINI_H + 4f;
                if (draw) {
                    t.draw(r, fit(b.name(), ls, w - MINI_W - 6f), x, cy + (h - lh) / 2f, ls, col(ThemeColor.TEXT_DIM, fade));
                    float on = anim.animate(new K(b, "on"), b.on(), ms(GuiMetrics.SWITCH_MS), GuiMetrics.SWITCH_EASING);
                    drawMiniSwitch(x + w - MINI_W, cy + (h - MINI_H) / 2f, on, fade);
                    addHit(Kind.BOOL, x, cy, w, h, b, null, 0f, 0f);
                }
                cy += h + SET_GAP;
            } else if (s instanceof SliderSetting sl) {
                float h = lh + 7f;
                if (draw) {
                    String val = sl.display();
                    float vw = t.width(val, ls, FontStyle.REGULAR);
                    t.draw(r, fit(sl.name(), ls, w - vw - 6f), x, cy, ls, col(ThemeColor.TEXT_DIM, fade));
                    t.draw(r, val, x + w - vw, cy, ls, col(ThemeColor.TEXT_ON, fade));
                    float ty = cy + lh + 3f, kr = 2.5f, f = sl.fraction();
                    float tx = x + kr, tw = w - 2 * kr;
                    r.roundRect(tx, ty - 1f, tw, 2f, 1f, col(ThemeColor.TRACK, fade));
                    if (f > 0f) r.gradientRect(tx, ty - 1f, Math.max(2f, tw * f), 2f, CornerRadii.of(1f), col(ThemeColor.ACCENT_DARK, fade), col(ThemeColor.ACCENT_BRIGHT, fade), 0f);
                    r.circle(tx + tw * f, ty, kr, col(ThemeColor.SWITCH_KNOB, fade));
                    addHit(Kind.SLIDER, x, cy, w, h, sl, null, tx, tw);
                }
                cy += h + SET_GAP;
            } else if (s instanceof KeySetting ks) {
                float h = GuiMetrics.CHIP_H + 1f;
                if (draw) {
                    float cs = GuiMetrics.CHIP_TEXT_SIZE;
                    String v = capturing == ks ? "..." : ks.label();
                    float cw = t.width(v, cs, FontStyle.REGULAR) + 8f;
                    t.draw(r, fit(ks.name(), ls, w - cw - 6f), x, cy + (h - lh) / 2f, ls, col(ThemeColor.TEXT_DIM, fade));
                    float cx = x + w - cw, cyy = cy + (h - GuiMetrics.CHIP_H) / 2f;
                    r.roundRect(cx, cyy, cw, GuiMetrics.CHIP_H, ge.chipRadius(),
                        col(capturing == ks ? ThemeColor.CHIP_ON : ThemeColor.CHIP_OFF, fade));
                    t.draw(r, v, cx + 4f, cyy + (GuiMetrics.CHIP_H - t.lineHeight(cs, FontStyle.REGULAR)) / 2f, cs,
                        col(capturing == ks ? ThemeColor.TEXT_ON : ThemeColor.TEXT_DIM, fade));
                    addHit(Kind.KEY, x, cy, w, h, ks, null, 0f, 0f);
                }
                cy += h + SET_GAP;
            } else if (s instanceof ColorSetting cs) {
                float d = 9f, gap = 3f, label = lh + 2f;
                int per = Math.max(1, (int) ((w + gap) / (d + gap)));
                int rows = (cs.paletteSize() + per - 1) / per;
                float h = label + rows * (d + gap) - gap;
                if (draw) {
                    t.draw(r, fit(cs.name(), ls, w), x, cy, ls, col(ThemeColor.TEXT_DIM, fade));
                    int sel = cs.selected();
                    for (int i = 0; i < cs.paletteSize(); i++) {
                        float sx = x + (i % per) * (d + gap), sy = cy + label + (i / per) * (d + gap);
                        r.circle(sx + d / 2f, sy + d / 2f, d / 2f, Color.mulAlpha(cs.swatch(i), alpha * fade));
                        if (i == sel) r.ring(sx + d / 2f, sy + d / 2f, d / 2f + 1.6f, 1f, col(ThemeColor.TEXT_ON, fade));
                        addHit(Kind.SWATCH, sx, sy, d, d, cs, Integer.toString(i), 0f, 0f);
                    }
                }
                cy += h + SET_GAP;
            } else if (s instanceof ModeSetting mo) {
                cy += chipGroup(Kind.CHIP_MODE, mo.name(), mo.modes(), mo::is, mo, x, cy, w, draw, fade) + SET_GAP;
            } else if (s instanceof MultiSetting mu) {
                cy += chipGroup(Kind.CHIP_MULTI, mu.name(), mu.options(), mu::has, mu, x, cy, w, draw, fade) + SET_GAP;
            }
        }
        return cy > y ? cy - y - SET_GAP : 0f;
    }

    private float chipGroup(Kind kind, String label, List<String> options, Predicate<String> isOn, Object key,
                            float x, float y, float w, boolean draw, float fade) {
        float ls = GuiMetrics.SMALL_TEXT_SIZE, cs = GuiMetrics.CHIP_TEXT_SIZE;
        float lh = t.lineHeight(ls, FontStyle.REGULAR);
        if (draw) t.draw(r, fit(label, ls, w), x, y, ls, col(ThemeColor.TEXT_DIM, fade));
        float cy = y + lh + 2f, cx = x;
        float chipLh = t.lineHeight(cs, FontStyle.REGULAR);
        for (String o : options) {
            float cw = t.width(o, cs, FontStyle.REGULAR) + 8f;
            if (cx > x && cx + cw > x + w) { cx = x; cy += GuiMetrics.CHIP_H + GuiMetrics.CHIP_GAP; }
            if (draw) {
                float on = anim.animate(new K(key, o), isOn.test(o), ms(110f), Easing.QUAD_OUT);
                r.roundRect(cx, cy, cw, GuiMetrics.CHIP_H, ge.chipRadius(),
                    Color.mulAlpha(Color.lerp(th.get(ThemeColor.CHIP_OFF), th.get(ThemeColor.CHIP_ON), on), alpha * fade));
                t.draw(r, o, cx + 4f, cy + (GuiMetrics.CHIP_H - chipLh) / 2f, cs,
                    Color.mulAlpha(Color.lerp(th.get(ThemeColor.TEXT_DIM), th.get(ThemeColor.TEXT_ON), on), alpha * fade));
                addHit(kind, cx, cy, cw, GuiMetrics.CHIP_H, key, o, 0f, 0f);
            }
            cx += cw + GuiMetrics.CHIP_GAP;
        }
        return cy + GuiMetrics.CHIP_H - y;
    }

    private void drawMiniSwitch(float x, float y, float on, float fade) {
        r.roundRect(x, y, MINI_W, MINI_H, MINI_H / 2f,
            Color.mulAlpha(Color.lerp(th.get(ThemeColor.SWITCH_OFF), th.get(ThemeColor.ACCENT_BRIGHT), on), alpha * fade));
        float kr = MINI_H / 2f - 1.2f;
        r.circle(x + 1.2f + kr + on * (MINI_W - 2.4f - 2f * kr), y + MINI_H / 2f, kr, col(ThemeColor.SWITCH_KNOB, fade));
    }

    // ================= search pill =================
    private void drawSearch(float x, float y) {
        float w = GuiMetrics.SEARCH_W, h = GuiMetrics.SEARCH_H;
        CornerRadii cr = CornerRadii.of(h / 2f);
        r.shadow(x, y, w, h, cr, 10, 0, 3, col(ThemeColor.SHADOW));
        panel(x, y, w, h, cr, Color.mulAlpha(th.get(ThemeColor.SEARCH_BG), alpha * ge.opacity()));
        r.border(x, y, w, h, cr, 1f, col(ThemeColor.PANEL_BORDER));

        float logoSize = 15f;                                                                   // MorvexCut (capitals only)
        float logoW = t.width(ICON_FONT, "M", logoSize, FontStyle.REGULAR);
        t.draw(r, ICON_FONT, "M", x + 10f, y + (h - t.lineHeight(ICON_FONT, logoSize, FontStyle.REGULAR)) / 2f, logoSize,
            col(ThemeColor.LOGO), FontStyle.REGULAR, false);

        float s = 8f, tx = x + 10f + logoW + 8f;                                               // Inter
        boolean caret = (System.currentTimeMillis() / 500L) % 2L == 0L;
        String text = query.isEmpty() ? "Search" : fit(query, s, w - (tx - x) - 12f) + (caret ? "|" : "");
        t.draw(r, text, tx, y + (h - t.lineHeight(s, FontStyle.REGULAR)) / 2f, s, col(ThemeColor.SEARCH_TEXT));
    }
}

package dev.morvex.client.bind;

import dev.morvex.client.module.Module;
import dev.morvex.client.module.ModuleManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Two jobs: (1) every client tick, toggle modules whose key/button was just pressed;
 * (2) "listening" mode used by the menu: the next key or mouse button becomes the module's bind.
 * Listening keys: ESC cancels, BACKSPACE / DELETE clears the bind. ESC, LMB and RMB can never be binds.
 */
public final class BindManager {
    public static final int KEY_ESCAPE = Bind.KEY_ESCAPE, KEY_BACKSPACE = 259, KEY_DELETE = 261;

    private final ModuleManager modules;
    private final Map<Module, Boolean> wasDown = new HashMap<>();
    private Module listening;

    public BindManager(ModuleManager modules) { this.modules = modules; }

    /** @param blocked true while a screen/chat is open: binds do not fire, but press state is still tracked. */
    public void tick(InputState in, boolean blocked) {
        for (Module m : modules.all()) {
            Bind b = m.bind();
            if (!b.isBound()) { wasDown.remove(m); continue; }
            boolean down = b.type() == Bind.Type.KEY ? in.keyDown(b.code()) : in.mouseDown(b.code());
            boolean prev = wasDown.getOrDefault(m, false);
            wasDown.put(m, down);
            if (down && !prev && !blocked && listening == null) m.toggle();
        }
    }

    // ---- listening ----
    public Module listening() { return listening; }
    public boolean isListening(Module m) { return listening == m; }

    public void startListening(Module m) { if (m.bindable()) listening = m; }
    public void stopListening() { listening = null; }

    /** @return true if the key was consumed by listening mode. */
    public boolean captureKey(int glfwKey) {
        if (listening == null) return false;
        if (glfwKey == KEY_ESCAPE) { listening = null; return true; }
        listening.bind(glfwKey == KEY_BACKSPACE || glfwKey == KEY_DELETE ? Bind.NONE : Bind.key(glfwKey));
        listening = null;
        return true;
    }

    /** Left/right click while listening cancels (they cannot be binds). @return true if consumed by listening mode. */
    public boolean captureMouse(int glfwButton) {
        if (listening == null) return false;
        if (!Bind.mouseAllowed(glfwButton)) { listening = null; return true; }
        listening.bind(Bind.mouse(glfwButton));
        listening = null;
        return true;
    }
}

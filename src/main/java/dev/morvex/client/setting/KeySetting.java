package dev.morvex.client.setting;

import dev.morvex.client.bind.Bind;

/** A single keyboard key (GLFW code) stored as a setting, e.g. the key that opens the menu. ESC is never allowed. */
public final class KeySetting extends Setting<Integer> {
    private final int def;
    private int value;

    public KeySetting(String name, int def) {
        super(name);
        this.def = Bind.keyAllowed(def) ? def : -1;
        this.value = this.def;
    }

    public int defaultKey() { return def; }
    @Override public Integer get() { return value; }
    @Override public void set(Integer v) { value = v != null && Bind.keyAllowed(v) ? v : def; }
    public void reset() { value = def; }

    /** Short text for the menu ("RSHIFT", "R", "-" when no key). */
    public String label() { return Bind.key(value).label(); }

    @Override public String serialize() { return Integer.toString(value); }
    @Override public void deserialize(String s) {
        try { set(Integer.parseInt(s.trim())); } catch (NumberFormatException ignored) {}
    }
}

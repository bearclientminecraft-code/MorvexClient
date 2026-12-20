package dev.morvex.client.setting;

import java.util.List;
import java.util.function.Consumer;

/** Pick exactly one chip (e.g. "Тип удара": Обычный / Быстрый). */
public final class ModeSetting extends Setting<String> {
    private final List<String> modes;
    private int index;
    private Consumer<String> onChange = v -> {};

    public ModeSetting(String name, String def, String... modes) {
        super(name);
        this.modes = List.of(modes);
        this.index = Math.max(0, this.modes.indexOf(def));
    }

    public ModeSetting onChange(Consumer<String> c) { this.onChange = c; return this; }

    public List<String> modes() { return modes; }
    public int index() { return index; }
    public boolean is(String m) { return modes.get(index).equals(m); }

    @Override public String get() { return modes.get(index); }
    @Override public void set(String v) {
        int i = modes.indexOf(v);
        if (i >= 0 && i != index) { index = i; onChange.accept(v); }
    }
    public void next() { set(modes.get((index + 1) % modes.size())); }
    @Override public String serialize() { return get(); }
    @Override public void deserialize(String s) { set(s.trim()); }
}

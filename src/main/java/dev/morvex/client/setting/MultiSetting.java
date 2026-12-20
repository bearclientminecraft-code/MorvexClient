package dev.morvex.client.setting;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Any number of chips can be on (e.g. "Выбор целей"). */
public final class MultiSetting extends Setting<Set<String>> {
    private final List<String> options;
    private final Set<String> selected = new LinkedHashSet<>();

    public MultiSetting(String name, List<String> options, List<String> defaults) {
        super(name);
        this.options = new ArrayList<>(options);
        for (String d : defaults) if (this.options.contains(d)) selected.add(d);
    }

    public List<String> options() { return options; }
    public boolean has(String o) { return selected.contains(o); }
    public void toggle(String o) {
        if (!options.contains(o)) return;
        if (!selected.remove(o)) selected.add(o);
    }

    @Override public Set<String> get() { return Set.copyOf(selected); }
    @Override public void set(Set<String> v) {
        selected.clear();
        for (String o : options) if (v.contains(o)) selected.add(o);
    }
    @Override public String serialize() { return String.join(",", selected); }
    @Override public void deserialize(String s) {
        selected.clear();
        if (s.isBlank()) return;
        for (String p : s.split(",")) if (options.contains(p.trim())) selected.add(p.trim());
    }
}

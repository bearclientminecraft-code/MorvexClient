package dev.morvex.client.module;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ModuleManager {
    private final List<Module> all = new ArrayList<>();
    private final Map<Category, List<Module>> byCategory = new EnumMap<>(Category.class);

    public ModuleManager() {
        for (Category c : Category.values()) byCategory.put(c, new ArrayList<>());
    }

    public void register(Module m) {
        if (get(m.name()) != null) throw new IllegalArgumentException("Duplicate module: " + m.name());
        all.add(m);
        byCategory.get(m.category()).add(m);
    }

    public List<Module> all() { return List.copyOf(all); }

    public List<Module> in(Category c) { return List.copyOf(byCategory.get(c)); }

    public Module get(String name) {
        for (Module m : all) if (m.name().equalsIgnoreCase(name)) return m;
        return null;
    }

    /**
     * Search box logic. Empty query -> everything. Otherwise case-insensitive: names starting with the query
     * come first, then names containing it, then names whose letters appear in order ("ap" -> AutoPilot).
     */
    public List<Module> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return all();
        List<Module> out = new ArrayList<>();
        for (Module m : all) if (rank(m.name().toLowerCase(Locale.ROOT), q) < 3) out.add(m);
        out.sort(Comparator.comparingInt((Module m) -> rank(m.name().toLowerCase(Locale.ROOT), q))
            .thenComparing(Module::name, String.CASE_INSENSITIVE_ORDER));
        return out;
    }

    private static int rank(String name, String q) {
        if (name.startsWith(q)) return 0;
        if (name.contains(q)) return 1;
        int j = 0;
        for (int i = 0; i < name.length() && j < q.length(); i++) if (name.charAt(i) == q.charAt(j)) j++;
        return j == q.length() ? 2 : 3;
    }
}

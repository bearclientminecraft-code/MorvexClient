package dev.morvex.client.module;

import dev.morvex.client.bind.Bind;
import dev.morvex.client.setting.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One toggleable function. Rows in the menu are exactly these. */
public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private Bind bind = Bind.NONE;
    private boolean bindable = true;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String name() { return name; }
    public String description() { return description; }
    public Category category() { return category; }
    public List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }
    public boolean hasSettings() { return settings.stream().anyMatch(Setting::visible); }

    protected <S extends Setting<?>> S add(S setting) { settings.add(setting); return setting; }

    // ---- state ----
    public boolean enabled() { return enabled; }

    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean on) {
        if (on == enabled) return;
        enabled = on;
        if (on) onEnable(); else onDisable();
    }

    /** Sets the flag without running onEnable/onDisable (used when loading a config or syncing with real state). */
    protected void setEnabledSilently(boolean on) { enabled = on; }

    protected void onEnable() {}
    protected void onDisable() {}

    // ---- bind ----
    public Bind bind() { return bind; }

    /** Modules that must never get a bind (e.g. service entries) return false: the menu then shows no bind label at all. */
    public boolean bindable() { return bindable; }
    protected void setBindable(boolean v) { bindable = v; if (!v) bind = Bind.NONE; }

    public void bind(Bind b) { this.bind = !bindable || b == null ? Bind.NONE : b; }

    /** Text for the bind slot of the row: "-" when unbound, the key/button when bound, "" when not bindable. */
    public String bindLabel() { return bindable ? bind.label() : ""; }
}

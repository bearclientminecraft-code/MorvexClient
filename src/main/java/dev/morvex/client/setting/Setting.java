package dev.morvex.client.setting;

import java.util.function.BooleanSupplier;

/** Base of every module option. A setting can hide itself depending on other settings. */
public abstract class Setting<T> {
    private final String name;
    private BooleanSupplier visible = () -> true;

    protected Setting(String name) { this.name = name; }

    public String name() { return name; }
    public abstract T get();
    public abstract void set(T value);

    public boolean visible() { return visible.getAsBoolean(); }

    @SuppressWarnings("unchecked")
    public <S extends Setting<T>> S visibleWhen(BooleanSupplier cond) {
        this.visible = cond;
        return (S) this;
    }

    /** Value as text for config files. */
    public abstract String serialize();
    public abstract void deserialize(String s);
}

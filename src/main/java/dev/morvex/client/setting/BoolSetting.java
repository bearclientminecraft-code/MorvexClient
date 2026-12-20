package dev.morvex.client.setting;

/** Small on/off switch inside a module's expanded options. */
public final class BoolSetting extends Setting<Boolean> {
    private boolean value;
    public BoolSetting(String name, boolean def) { super(name); this.value = def; }
    @Override public Boolean get() { return value; }
    @Override public void set(Boolean v) { value = v; }
    public boolean on() { return value; }
    @Override public String serialize() { return Boolean.toString(value); }
    @Override public void deserialize(String s) { value = Boolean.parseBoolean(s.trim()); }
}

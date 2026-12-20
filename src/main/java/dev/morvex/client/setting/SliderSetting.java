package dev.morvex.client.setting;

import java.util.Locale;
import java.util.function.Consumer;

/** Numeric slider (the "Радиус" line in the reference: label left, value right, thin track below). */
public final class SliderSetting extends Setting<Float> {
    private final float min, max, step;
    private float value;
    private Consumer<Float> onChange = v -> {};

    public SliderSetting(String name, float def, float min, float max, float step) {
        super(name);
        this.min = min; this.max = max; this.step = step;
        this.value = clamp(def);
    }

    public SliderSetting onChange(Consumer<Float> c) { this.onChange = c; return this; }

    public float min() { return min; }
    public float max() { return max; }
    public float step() { return step; }
    /** 0..1 position of the knob. */
    public float fraction() { return max == min ? 0f : (value - min) / (max - min); }

    @Override public Float get() { return value; }
    @Override public void set(Float v) {
        float nv = clamp(v);
        if (nv != value) { value = nv; onChange.accept(nv); }
    }
    public void setFraction(float f) { set(min + (max - min) * Math.max(0f, Math.min(1f, f))); }

    /** Display text: no trailing ".0" for whole steps. */
    public String display() {
        return step >= 1f ? Integer.toString(Math.round(value)) : String.format(Locale.ROOT, "%.1f", value);
    }

    private float clamp(float v) {
        if (step > 0f) v = Math.round((v - min) / step) * step + min;
        return Math.max(min, Math.min(max, v));
    }

    @Override public String serialize() { return Float.toString(value); }
    @Override public void deserialize(String s) {
        try { set(Float.parseFloat(s.trim())); } catch (NumberFormatException ignored) {}
    }
}

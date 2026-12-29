package dev.cinder.module;

/** A numeric value shown as a toggle, slider or colour picker. */
public final class Setting {
    public enum Type { TOGGLE, SLIDER, COLOR, MODE, HIDDEN }

    public final String id, name;
    public final Type type;
    public final float min, max, step;
    public float value;
    public String[] options;

    private Setting(String id, String name, Type type, float value, float min, float max, float step) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = value;
    }

    public static Setting toggle(String id, String name, boolean def) {
        return new Setting(id, name, Type.TOGGLE, def ? 1 : 0, 0, 1, 1);
    }

    public static Setting slider(String id, String name, float def, float min, float max, float step) {
        return new Setting(id, name, Type.SLIDER, def, min, max, step);
    }

    /** A free RGB colour, stored as 0xRRGGBB (exact in a float). */
    public static Setting color(String id, String name, int rgb) {
        return new Setting(id, name, Type.COLOR, rgb & 0xFFFFFF, 0, 0xFFFFFF, 1);
    }

    /** The colour as opaque ARGB. */
    public int rgb() {
        return 0xFF000000 | (int) value;
    }

    public static Setting mode(String id, String name, int def, String... options) {
        Setting s = new Setting(id, name, Type.MODE, def, 0, options.length - 1, 1);
        s.options = options;
        return s;
    }

    /** Saved with the config but never shown. */
    public static Setting hidden(String id, float min, float max, float step) {
        return new Setting(id, "", Type.HIDDEN, min, min, max, step);
    }

    public boolean on() {
        return value > 0.5f;
    }

    public void set(float v) {
        float snapped = min + Math.round((v - min) / step) * step;
        value = Math.max(min, Math.min(max, snapped));
    }
}

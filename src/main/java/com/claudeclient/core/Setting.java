package com.claudeclient.core;

public class Setting {
    public enum Type { BOOL, NUMBER, MODE }

    public final String name;
    public final Type type;
    public boolean bool;
    public double number, min, max, step;
    public String[] modes;
    public int mode;

    private Setting(String name, Type type) { this.name = name; this.type = type; }

    public static Setting bool(String name, boolean value) {
        Setting s = new Setting(name, Type.BOOL);
        s.bool = value;
        return s;
    }

    public static Setting number(String name, double value, double min, double max, double step) {
        Setting s = new Setting(name, Type.NUMBER);
        s.number = value; s.min = min; s.max = max; s.step = step;
        return s;
    }

    public static Setting mode(String name, String... modes) {
        Setting s = new Setting(name, Type.MODE);
        s.modes = modes;
        return s;
    }

    public void setNumber(double v) {
        double snapped = Math.round((v - min) / step) * step + min;
        number = Math.max(min, Math.min(max, snapped));
    }

    public void setMode(int i) { mode = i >= 0 && i < modes.length ? i : 0; }

    public String modeName() { return modes[mode]; }
}

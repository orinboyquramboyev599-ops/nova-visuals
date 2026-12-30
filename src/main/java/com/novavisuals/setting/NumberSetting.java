package com.novavisuals.setting;

import com.google.gson.JsonElement;

public class NumberSetting extends Setting<Double> {
    public final double min, max;

    public NumberSetting(String name, double value, double min, double max) {
        super(name, value);
        this.min = min;
        this.max = max;
    }

    @Override public void set(Double v) { value = Math.max(min, Math.min(max, v)); }
    @Override public void fromJson(JsonElement json) { set(json.getAsDouble()); }
}

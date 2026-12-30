package com.novavisuals.setting;

import com.google.gson.JsonElement;
import java.util.List;

public class ModeSetting extends Setting<String> {
    public final List<String> modes;

    public ModeSetting(String name, String... modes) {
        super(name, modes[0]);
        this.modes = List.of(modes);
    }

    @Override public void set(String v) { if (modes.contains(v)) value = v; }
    public void next() { value = modes.get((modes.indexOf(value) + 1) % modes.size()); }
    @Override public void fromJson(JsonElement json) { set(json.getAsString()); }
}

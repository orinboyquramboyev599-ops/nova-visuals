package com.novavisuals.setting;

import com.google.gson.JsonElement;

/** Rang ARGB ko'rinishida saqlanadi. */
public class ColorSetting extends Setting<Integer> {
    public ColorSetting(String name, int argb) { super(name, argb); }
    @Override public void fromJson(JsonElement json) { set(json.getAsInt()); }
}

package com.novavisuals.setting;

import com.google.gson.JsonElement;

public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean value) { super(name, value); }
    @Override public void fromJson(JsonElement json) { set(json.getAsBoolean()); }
}

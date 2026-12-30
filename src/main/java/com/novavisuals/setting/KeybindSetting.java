package com.novavisuals.setting;

import com.google.gson.JsonElement;

public class KeybindSetting extends Setting<Integer> {
    public KeybindSetting(String name, int key) { super(name, key); }
    @Override public void fromJson(JsonElement json) { set(json.getAsInt()); }
}

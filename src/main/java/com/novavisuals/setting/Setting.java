package com.novavisuals.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public abstract class Setting<T> {
    public final String name;
    protected T value;

    protected Setting(String name, T value) {
        this.name = name;
        this.value = value;
    }

    public T get() { return value; }
    public void set(T v) { value = v; }
    public JsonElement toJson() { return new JsonPrimitive(value.toString()); }
    public abstract void fromJson(JsonElement json);
}

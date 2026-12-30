package com.novavisuals.module;

import com.novavisuals.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class Module {
    public final String name;
    public final Category category;
    public final List<Setting<?>> settings = new ArrayList<>();
    public int key = -1;
    private boolean enabled;

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    protected <T extends Setting<?>> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }
    protected void onEnable() { }
    protected void onDisable() { }
    public void onTick(MinecraftClient mc) { }
    public void onRender(DrawContext ctx, MinecraftClient mc) { }
}

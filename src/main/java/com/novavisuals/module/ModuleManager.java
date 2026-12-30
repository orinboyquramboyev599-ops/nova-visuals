package com.novavisuals.module;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;

public class ModuleManager {
    public final List<Module> modules = new ArrayList<>();
    private final Set<Module> held = new HashSet<>();

    public void register(Module module) { modules.add(module); }

    public void tick(MinecraftClient mc) {
        for (Module m : modules) {
            boolean down = m.key >= 0 && mc.currentScreen == null && InputUtil.isKeyPressed(mc.getWindow(), m.key);
            if (down && held.add(m)) m.toggle();
            if (!down) held.remove(m);
            if (m.isEnabled() && mc.player != null) m.onTick(mc);
        }
    }

    public void render(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null || mc.options.hudHidden) return;
        for (Module m : modules) if (m.isEnabled()) m.onRender(ctx, mc);
    }
}

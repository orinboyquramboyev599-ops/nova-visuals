package com.novavisuals;

import com.novavisuals.config.ConfigManager;
import com.novavisuals.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

public class NovaVisuals implements ClientModInitializer {
    public static final String ID = "novavisuals";
    public static final ModuleManager MODULES = new ModuleManager();

    @Override
    public void onInitializeClient() {
        new nova.Nova().onInitializeClient(); // hozirgi HUD va menyu
        ConfigManager.load(MODULES);
        ClientTickEvents.END_CLIENT_TICK.register(MODULES::tick);
        HudElementRegistry.addLast(Identifier.of(ID, "modules"),
                (ctx, tick) -> MODULES.render(ctx, MinecraftClient.getInstance()));
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> ConfigManager.save(MODULES));
    }
}

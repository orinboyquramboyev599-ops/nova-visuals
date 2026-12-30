package com.novavisuals.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.novavisuals.module.Module;
import com.novavisuals.module.ModuleManager;
import com.novavisuals.setting.Setting;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("novavisuals.json");

    public static void load(ModuleManager manager) {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Module m : manager.modules) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("key")) m.key = o.get("key").getAsInt();
                for (Setting<?> s : m.settings) if (o.has(s.name)) s.fromJson(o.get(s.name));
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
            }
        } catch (Exception e) {
            System.err.println("Nova config o'qilmadi: " + e.getMessage());
        }
    }

    public static void save(ModuleManager manager) {
        JsonObject root = new JsonObject();
        for (Module m : manager.modules) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("key", m.key);
            for (Setting<?> s : m.settings) o.add(s.name, s.toJson());
            root.add(m.name, o);
        }
        try {
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(root));
        } catch (Exception e) {
            System.err.println("Nova config saqlanmadi: " + e.getMessage());
        }
    }
}

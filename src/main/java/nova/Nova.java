package nova;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Nova implements ClientModInitializer {
    public static final Map<String, Boolean> ON = new LinkedHashMap<>();
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova.properties");
    static final Deque<Long> CLICKS = new ArrayDeque<>();
    static boolean wasAttacking;
    public static final float STRETCH = 1.33f;

    @Override
    public void onInitializeClient() {
        for (String s : new String[]{"Watermark", "FPS va Ping", "Koordinata", "Soat", "Zirh HUD",
                "Effektlar", "Tugmalar", "CPS", "Target HUD", "Nishon", "Zarba effekti", "Auto Sprint",
                "Cooldown", "FullBright", "Block Overlay", "Hitbox", "Kill Effect", "Target ESP", "Aspect Ratio"})
            ON.put(s, !s.equals("Auto Sprint") && !s.equals("FullBright") && !s.equals("Aspect Ratio"));
        load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Nova menyu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new Menu());
            if (mc.player == null) return;
            Extras.tick(mc);
            if (ON.get("Auto Sprint") && mc.options.forwardKey.isPressed()) mc.player.setSprinting(!mc.player.isSneaking() && mc.player.getHungerManager().getFoodLevel() > 6 && !mc.player.horizontalCollision && !mc.player.isUsingItem());
        });
        HudElementRegistry.addLast(Identifier.of("nova", "hud"), (ctx, tick) -> Hud.draw(ctx, MinecraftClient.getInstance()));
        AttackEntityCallback.EVENT.register((player, world, hand, e, hit) -> {
            if (world.isClient() && e instanceof net.minecraft.entity.LivingEntity living) {
                Extras.hit = living;
                Extras.hitTime = System.currentTimeMillis();
            }
            if (world.isClient() && ON.get("Zarba effekti")) {
                for (int i = 0; i < 24; i++) {
                    double a = i * Math.PI / 12;
                    MinecraftClient.getInstance().particleManager.addParticle(ParticleTypes.END_ROD,
                            e.getX(), e.getY() + e.getHeight() / 2, e.getZ(),
                            Math.cos(a) * 0.2, 0.02, Math.sin(a) * 0.2);
                }
            }
            return ActionResult.PASS;
        });
    }

    static int cps(MinecraftClient mc) {
        boolean down = mc.options.attackKey.isPressed();
        long now = System.currentTimeMillis();
        if (down && !wasAttacking) CLICKS.add(now);
        wasAttacking = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();
        return CLICKS.size();
    }

    static void load() {
        try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            ON.replaceAll((k, v) -> Boolean.parseBoolean(p.getProperty(k, v.toString())));
        } catch (IOException ignored) { }
    }

    static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            Properties p = new Properties();
            ON.forEach((k, v) -> p.setProperty(k, v.toString()));
            p.store(w, "Nova");
        } catch (IOException e) { e.printStackTrace(); }
    }

    static int accent(int offset) {
        float t = ((System.currentTimeMillis() + offset) % 4000) / 4000f;
        float k = (float) (Math.sin(t * Math.PI * 2) + 1) / 2;
        return 0xFF000000 | ((int) (130 - 100 * k) << 16) | ((int) (80 + 140 * k) << 8) | 255;
    }
}

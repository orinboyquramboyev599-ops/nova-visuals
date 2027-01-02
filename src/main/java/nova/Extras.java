package nova;

import com.novavisuals.render.Render2DUtil;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class Extras {
    static LivingEntity hit;
    static long hitTime;
    private static boolean brightAdded;

    static boolean on(String s) { return Nova.ON.get(s); }

    static void tick(MinecraftClient mc) {
        Waypoint.checkDeath(mc);
        if (on("Trap Zona") && mc.player.age % 5 == 0) trapZone(mc);
        if (on("FullBright")) {
            var cur = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || brightAdded) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                brightAdded = true;
            }
        } else if (brightAdded) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            brightAdded = false;
        }
        if (hit == null) return;
        if (System.currentTimeMillis() - hitTime > 4000) { hit = null; return; }
        if (hit.isDead()) {
            if (on("Kill Effect")) {
                for (int i = 0; i < 60; i++) {
                    double a = i * 0.4;
                    mc.particleManager.addParticle(ParticleTypes.END_ROD, hit.getX(), hit.getY() + i * 0.05, hit.getZ(),
                            Math.cos(a) * 0.15, 0.08, Math.sin(a) * 0.15);
                }
                mc.player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.6f, 1.4f);
            }
            hit = null;
        } else if (on("Target ESP") && mc.player.canSee(hit)) {
            double t = System.currentTimeMillis() / 200.0;
            double h = hit.getHeight() * (Math.sin(t / 2) + 1) / 2;
            for (int i = 0; i < 3; i++) {
                double a = t + i * Math.PI * 2 / 3;
                mc.particleManager.addParticle(ParticleTypes.END_ROD, hit.getX() + Math.cos(a) * 0.7,
                        hit.getY() + h, hit.getZ() + Math.sin(a) * 0.7, 0, 0, 0);
            }
        }
    }

    /** O'yinchi turgan blok markazda: 3x3x3 hudud qirralari. */
    private static void trapZone(MinecraftClient mc) {
        int x = mc.player.getBlockX() - 1, y = mc.player.getBlockY(), z = mc.player.getBlockZ() - 1;
        var dust = new net.minecraft.particle.DustParticleEffect(0x32C8FF, 0.8f);
        for (double t = 0; t <= 3; t += 0.25) {
            for (int a = 0; a <= 3; a += 3) {
                for (int b = 0; b <= 3; b += 3) {
                    mc.particleManager.addParticle(dust, x + t, y + a, z + b, 0, 0, 0);
                    mc.particleManager.addParticle(dust, x + a, y + t, z + b, 0, 0, 0);
                    mc.particleManager.addParticle(dust, x + a, y + b, z + t, 0, 0, 0);
                }
            }
        }
    }

    static void draw(DrawContext c, MinecraftClient mc) {
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        if (on("Cooldown")) cooldowns(c, mc);
        if (on("Block Overlay") && mc.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) {
            var shape = mc.world.getBlockState(b.getBlockPos()).getOutlineShape(mc.world, b.getBlockPos());
            if (!shape.isEmpty()) box(c, mc, shape.getBoundingBox().offset(b.getBlockPos()));
        }
    }

    /** Har bir buyum uchun birinchi ko'rilgan vaqt va qiymat: qolgan soniyani taxmin qilish uchun. */
    private static final Map<Item, double[]> START = new HashMap<>();

    private static void cooldowns(DrawContext c, MinecraftClient mc) {
        Map<Item, ItemStack> found = new LinkedHashMap<>();
        var inv = mc.player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (!s.isEmpty() && mc.player.getItemCooldownManager().getCooldownProgress(s, 0f) > 0f)
                found.putIfAbsent(s.getItem(), s);
        }
        START.keySet().retainAll(found.keySet());
        boolean preview = found.isEmpty() && mc.currentScreen instanceof Editor;
        if (found.isEmpty() && !preview) return;
        int h = 22 + Math.max(1, found.size()) * 20;
        int[] p = Pos.get("cooldown", c.getScaledWindowWidth() - 135, c.getScaledWindowHeight() / 2 + 50, 130, h,
                c.getScaledWindowWidth(), c.getScaledWindowHeight());
        Render2DUtil.roundedRect(c, p[0], p[1], 130, h, 6, 0xD8101018);
        c.drawTextWithShadow(mc.textRenderer, "Cooldown", p[0] + 8, p[1] + 7, Nova.accent(0));
        int y = p[1] + 20;
        long now = System.currentTimeMillis();
        for (ItemStack s : found.values()) {
            float left = mc.player.getItemCooldownManager().getCooldownProgress(s, 0f);
            double[] first = START.computeIfAbsent(s.getItem(), k -> new double[]{now, left});
            if (left > first[1]) { first[0] = now; first[1] = left; }
            String time = "...";
            double passed = first[1] - left;
            if (passed > 0.005) time = String.format("%.1fs", left * (now - first[0]) / passed / 1000);
            c.drawItem(s, p[0] + 6, y);
            c.drawTextWithShadow(mc.textRenderer, time, p[0] + 124 - mc.textRenderer.getWidth(time), y + 4, 0xFFFFFFFF);
            Render2DUtil.roundedRect(c, p[0] + 26, y + 6, 60, 4, 2, 0xFF2A2A3A);
            if (left > 0.03f) Render2DUtil.roundedRect(c, p[0] + 26, y + 6, (int) (60 * left), 4, 2, Nova.accent(0));
            y += 20;
        }
    }

    private static void box(DrawContext c, MinecraftClient mc, Box b) {
        double[][] p = new double[8][];
        for (int i = 0; i < 8; i++)
            p[i] = Waypoint.project(c, mc, new Vec3d((i & 1) == 0 ? b.minX : b.maxX,
                    (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ));
        for (int i = 0; i < 8; i++)
            for (int bit = 1; bit <= 4; bit <<= 1)
                if ((i & bit) == 0 && p[i] != null && p[i | bit] != null) line(c, p[i], p[i | bit]);
    }

    private static void line(DrawContext c, double[] a, double[] b) {
        int n = (int) Math.min(600, Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1])) + 1);
        for (int i = 0; i <= n; i++) {
            int x = (int) (a[0] + (b[0] - a[0]) * i / n), y = (int) (a[1] + (b[1] - a[1]) * i / n);
            c.fill(x, y, x + 1, y + 1, Nova.accent(0));
        }
    }
}

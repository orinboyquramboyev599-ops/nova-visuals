package nova;

import net.minecraft.client.MinecraftClient;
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

    static void draw(DrawContext c, MinecraftClient mc) {
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        if (on("Cooldown")) {
            float a = mc.player.getAttackCooldownProgress(0f);
            if (a < 1f) bar(c, w / 2 - 15, h / 2 + 14, a);
            float item = mc.player.getItemCooldownManager().getCooldownProgress(mc.player.getMainHandStack(), 0f);
            if (item > 0f) bar(c, w / 2 - 15, h / 2 + 19, 1f - item);
        }
        if (on("Block Overlay") && mc.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) {
            var shape = mc.world.getBlockState(b.getBlockPos()).getOutlineShape(mc.world, b.getBlockPos());
            if (!shape.isEmpty()) box(c, mc, shape.getBoundingBox().offset(b.getBlockPos()));
        }
        if (on("Hitbox") && mc.targetedEntity instanceof LivingEntity t) box(c, mc, t.getBoundingBox());
    }

    private static void bar(DrawContext c, int x, int y, float p) {
        c.fill(x, y, x + 30, y + 3, 0x90000000);
        c.fill(x, y, x + (int) (30 * p), y + 3, Nova.accent(0));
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

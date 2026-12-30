package nova;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import com.novavisuals.render.Render2DUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

public class Hud {
    static boolean on(String s) { return Nova.ON.get(s); }

    static LivingEntity target;
    static long seen;
    static float trail = 1f;

    static void panel(DrawContext c, MinecraftClient mc, String id, String text, int dy) {
        int w = mc.textRenderer.getWidth(text) + 12;
        int[] p = Pos.get(id, 5, dy, w, 15, c.getScaledWindowWidth(), c.getScaledWindowHeight());
        Render2DUtil.roundedRect(c, p[0], p[1], w, 15, 4, 0xC0101018);
        c.fill(p[0] + 2, p[1] + 3, p[0] + 4, p[1] + 12, Nova.accent(dy * 20));
        c.drawTextWithShadow(mc.textRenderer, text, p[0] + 7, p[1] + 4, 0xFFFFFFFF);
    }

    static void targetHud(DrawContext c, MinecraftClient mc, int sw, int sh) {
        long now = System.currentTimeMillis();
        if (mc.targetedEntity instanceof LivingEntity t) {
            if (t != target) trail = 1f;
            target = t;
            seen = now;
        }
        LivingEntity t = target;
        if (t == null || now - seen > 2000 || t.isRemoved()) t = mc.currentScreen instanceof Editor ? mc.player : null;
        if (t == null) return;
        int[] p = Pos.get("target", sw / 2 + 20, sh / 2 + 15, 150, 46, sw, sh);
        int x = p[0], y = p[1];
        float hp = t.getHealth(), max = t.getMaxHealth(), abs = t.getAbsorptionAmount();
        float ratio = Math.max(0f, Math.min(1f, hp / max));
        trail = ratio > trail ? ratio : trail + (ratio - trail) * 0.05f;
        int bar = ratio > 0.5f ? 0xFF3CDC78 : ratio > 0.25f ? 0xFFF0B43C : 0xFFF04650;
        Render2DUtil.roundedRect(c, x, y, 150, 46, 6, 0xD8101018);
        c.drawTextWithShadow(mc.textRenderer, t.getName().getString(), x + 8, y + 7, 0xFFFFFFFF);
        String info = String.format("HP %.1f / %.0f", hp, max) + (abs > 0 ? String.format(" +%.1f", abs) : "");
        c.drawTextWithShadow(mc.textRenderer, info, x + 8, y + 20, bar);
        String dist = String.format("%.1f m", mc.player.distanceTo(t));
        c.drawTextWithShadow(mc.textRenderer, dist, x + 142 - mc.textRenderer.getWidth(dist), y + 20, 0xFFAAAABB);
        Render2DUtil.roundedRect(c, x + 8, y + 34, 134, 6, 3, 0xFF2A2A3A);
        if (trail > 0.02f) Render2DUtil.roundedRect(c, x + 8, y + 34, (int) (134 * trail), 6, 3, 0xFFFFFFFF);
        if (ratio > 0.02f) Render2DUtil.roundedRect(c, x + 8, y + 34, (int) (134 * ratio), 6, 3, bar);
    }

    static void key(DrawContext c, MinecraftClient mc, KeyBinding k, String s, int x, int y, int w) {
        c.fill(x, y, x + w, y + 18, k.isPressed() ? Nova.accent(0) : 0xB0101018);
        c.drawCenteredTextWithShadow(mc.textRenderer, s, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    static void draw(DrawContext c, MinecraftClient mc) {
        if (mc.player == null || mc.options.hudHidden) return;
        Pos.BOUNDS.clear();
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight(), y = 5;
        int cps = Nova.cps(mc);
        Waypoint.draw(c, mc);
        Extras.draw(c, mc);
        if (on("Watermark")) { panel(c, mc, "watermark", "NOVA VISUALS", y); y += 18; }
        if (on("FPS va Ping")) {
            var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            panel(c, mc, "fps", mc.getCurrentFps() + " FPS | " + (entry == null ? 0 : entry.getLatency()) + " ms", y); y += 18;
        }
        if (on("Koordinata")) {
            panel(c, mc, "coords", String.format("XYZ %d %d %d  %s", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(),
                    mc.player.getHorizontalFacing().asString()), y); y += 18;
        }
        if (on("Soat")) { panel(c, mc, "clock", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), y); y += 18; }
        if (on("CPS")) { panel(c, mc, "cps", cps + " CPS", y); y += 18; }
        if (on("Effektlar")) {
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                panel(c, mc, "effect" + y, e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time, y);
                y += 18;
            }
        }
        if (on("Zirh HUD")) {
            int[] p = Pos.get("armor", sw - 52, sh / 2 - 40, 48, 82, sw, sh);
            Render2DUtil.roundedRect(c, p[0], p[1], 48, 82, 5, 0xA0101018);
            int ay = p[1] + 2;
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var item = mc.player.getEquippedStack(s);
                if (!item.isEmpty()) {
                    c.drawItem(item, p[0] + 3, ay);
                    if (item.isDamageable()) {
                        int left = item.getMaxDamage() - item.getDamage();
                        c.drawTextWithShadow(mc.textRenderer, String.valueOf(left), p[0] + 22, ay + 5, 0xFFFFFFFF);
                    }
                }
                ay += 20;
            }
        }
        if (on("Tugmalar")) {
            int[] p = Pos.get("keys", 5, sh - 70, 58, 58, sw, sh);
            int x = p[0], ky = p[1];
            key(c, mc, mc.options.forwardKey, "W", x + 20, ky, 18);
            key(c, mc, mc.options.leftKey, "A", x, ky + 20, 18);
            key(c, mc, mc.options.backKey, "S", x + 20, ky + 20, 18);
            key(c, mc, mc.options.rightKey, "D", x + 40, ky + 20, 18);
            key(c, mc, mc.options.jumpKey, "___", x, ky + 40, 58);
        }
        if (on("Target HUD")) targetHud(c, mc, sw, sh);
        if (on("Nishon")) {
            int x = (sw - 15) / 2 + 7, cy = (sh - 15) / 2 + 7, col = Nova.accent(0);
            c.fill(x - 9, cy, x - 5, cy + 1, col); c.fill(x + 6, cy, x + 10, cy + 1, col);
            c.fill(x, cy - 9, x + 1, cy - 5, col); c.fill(x, cy + 6, x + 1, cy + 10, col);
        }
    }
}

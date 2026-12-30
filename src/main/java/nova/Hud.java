package nova;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

public class Hud {
    static boolean on(String s) { return Nova.ON.get(s); }

    static void panel(DrawContext c, MinecraftClient mc, String text, int x, int y) {
        int w = mc.textRenderer.getWidth(text) + 10;
        c.fill(x, y, x + w, y + 15, 0xB0101018);
        c.fill(x, y, x + 2, y + 15, Nova.accent(y * 20));
        c.drawTextWithShadow(mc.textRenderer, text, x + 6, y + 4, 0xFFFFFFFF);
    }

    static void key(DrawContext c, MinecraftClient mc, KeyBinding k, String s, int x, int y, int w) {
        c.fill(x, y, x + w, y + 18, k.isPressed() ? Nova.accent(0) : 0xB0101018);
        c.drawCenteredTextWithShadow(mc.textRenderer, s, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    static void draw(DrawContext c, MinecraftClient mc) {
        if (mc.player == null || mc.options.hudHidden) return;
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight(), y = 5;
        int cps = Nova.cps(mc);
        if (on("Watermark")) { panel(c, mc, "NOVA VISUALS", 5, y); y += 18; }
        if (on("FPS va Ping")) {
            var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            panel(c, mc, mc.getCurrentFps() + " FPS | " + (entry == null ? 0 : entry.getLatency()) + " ms", 5, y); y += 18;
        }
        if (on("Koordinata")) {
            panel(c, mc, String.format("XYZ %d %d %d  %s", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(),
                    mc.player.getHorizontalFacing().asString()), 5, y); y += 18;
        }
        if (on("Soat")) { panel(c, mc, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), 5, y); y += 18; }
        if (on("CPS")) { panel(c, mc, cps + " CPS", 5, y); y += 18; }
        if (on("Effektlar")) {
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                panel(c, mc, e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time, 5, y);
                y += 18;
            }
        }
        if (on("Zirh HUD")) {
            int ay = sh / 2 - 40;
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var item = mc.player.getEquippedStack(s);
                if (!item.isEmpty()) { c.drawItem(item, sw - 22, ay); c.drawStackOverlay(mc.textRenderer, item, sw - 22, ay); }
                ay += 20;
            }
        }
        if (on("Tugmalar")) {
            int x = 5, ky = sh - 70;
            key(c, mc, mc.options.forwardKey, "W", x + 20, ky, 18);
            key(c, mc, mc.options.leftKey, "A", x, ky + 20, 18);
            key(c, mc, mc.options.backKey, "S", x + 20, ky + 20, 18);
            key(c, mc, mc.options.rightKey, "D", x + 40, ky + 20, 18);
            key(c, mc, mc.options.jumpKey, "___", x, ky + 40, 58);
        }
        if (on("Target HUD") && mc.targetedEntity instanceof LivingEntity t) {
            int x = sw / 2 + 20, ty = sh / 2 + 15;
            float hp = Math.min(1f, t.getHealth() / t.getMaxHealth());
            c.fill(x, ty, x + 120, ty + 30, 0xC0101018);
            c.drawTextWithShadow(mc.textRenderer, t.getName().getString(), x + 6, ty + 5, 0xFFFFFFFF);
            c.fill(x + 6, ty + 19, x + 114, ty + 24, 0xFF303040);
            c.fill(x + 6, ty + 19, x + 6 + (int) (108 * hp), ty + 24, Nova.accent(0));
        }
        if (on("Nishon")) {
            int x = (sw - 15) / 2 + 7, cy = (sh - 15) / 2 + 7, col = Nova.accent(0);
            c.fill(x - 9, cy, x - 5, cy + 1, col); c.fill(x + 6, cy, x + 10, cy + 1, col);
            c.fill(x, cy - 9, x + 1, cy - 5, col); c.fill(x, cy + 6, x + 1, cy + 10, col);
        }
    }
}

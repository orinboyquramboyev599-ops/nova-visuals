package nova;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

public final class Waypoint {
    static Vec3d target;

    /** "X Y Z" yoki "X Z" ko'rinishidagi matndan sonlarni oladi. */
    static boolean set(String text, double playerY) {
        List<Integer> n = new ArrayList<>();
        Matcher m = Pattern.compile("-?\\d{1,8}").matcher(text);
        while (m.find()) n.add(Integer.parseInt(m.group()));
        if (n.size() == 2) target = new Vec3d(n.get(0) + 0.5, playerY, n.get(1) + 0.5);
        else if (n.size() == 3) target = new Vec3d(n.get(0) + 0.5, n.get(1) + 0.5, n.get(2) + 0.5);
        else return false;
        return true;
    }

    static void draw(DrawContext c, MinecraftClient mc) {
        if (target == null) return;
        Vec3d eye = mc.player.getCameraPosVec(1f);
        double dx = target.x - eye.x, dy = target.y - eye.y, dz = target.z - eye.z;
        double yaw = Math.toRadians(mc.player.getYaw()), pitch = Math.toRadians(mc.player.getPitch());
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        double front = -dx * sy * cp - dy * sp + dz * cy * cp;
        double right = -dx * cy - dz * sy;
        double up = -dx * sy * sp + dy * cp + dz * cy * sp;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        double scale = h / 2.0 / Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2);
        double px = w / 2.0, py = h / 2.0;
        String arrow = "◆";
        if (front > 0.1) {
            px += right / front * scale;
            py -= up / front * scale;
        }
        if (front <= 0.1 || px < 30 || px > w - 30) {
            boolean toRight = right >= 0;
            px = toRight ? w - 40 : 40;
            py = h / 2.0;
            arrow = toRight ? "▶" : "◀";
        }
        int x = (int) px, y = (int) Math.max(30, Math.min(h - 70, py));
        String dist = (int) Math.sqrt(dx * dx + dz * dz) + " m";
        c.drawCenteredTextWithShadow(mc.textRenderer, arrow, x, y - 4, Nova.accent(0));
        c.drawCenteredTextWithShadow(mc.textRenderer, dist, x, y + 8, 0xFFFFFFFF);
    }
}

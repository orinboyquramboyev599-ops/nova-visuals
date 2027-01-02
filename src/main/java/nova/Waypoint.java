package nova;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

public final class Waypoint {
    record Mark(Vec3d pos, int color, int shape, String name) { }

    static final int[] COLORS = {0xFFF04650, 0xFFF0B43C, 0xFFF5E642, 0xFF3CDC78, 0xFF32C8FF, 0xFF8250FF, 0xFFFF64C8, 0xFFFFFFFF};
    static final String[] COLOR_NAMES = {"Qizil", "To'q sariq", "Sariq", "Yashil", "Ko'k", "Binafsha", "Pushti", "Oq"};
    static final String[] SHAPES = {"Kompas", "Olmos", "Oltin olma", "Sandiq", "Qilich", "Totem", "Pearl", "Zumrad"};
    private static final Item[] ICONS = {Items.COMPASS, Items.DIAMOND, Items.GOLDEN_APPLE, Items.CHEST,
            Items.DIAMOND_SWORD, Items.TOTEM_OF_UNDYING, Items.ENDER_PEARL, Items.EMERALD};
    private static boolean wasDead;

    /** shape -1 bo'lsa: o'lim joyi (bosh suyagi). */
    static ItemStack icon(int shape) {
        return new ItemStack(shape == -2 ? Items.NETHER_STAR : shape < 0 ? Items.SKELETON_SKULL : ICONS[shape % ICONS.length]);
    }

    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    private static final Pattern WORDS = Pattern.compile("event|airdrop|ивент|ивэнт|аирдроп", FLAGS);
    private static final Pattern SKIP = Pattern.compile("rtp|teleport|телепорт|tasodif|random|ko.?chirildi", FLAGS);
    private static final Pattern XYZ = Pattern.compile(
            "(?:x\\s*[:=]?\\s*)?(-?\\d{1,8})[\\s,;/|]+(?:y\\s*[:=]?\\s*)?(-?\\d{1,4})[\\s,;/|]+(?:z\\s*[:=]?\\s*)?(-?\\d{1,8})", FLAGS);
    private static final Pattern XZ = Pattern.compile("x\\s*[:=]?\\s*(-?\\d{1,8})[\\s,;/|]+z\\s*[:=]?\\s*(-?\\d{1,8})", FLAGS);
    private static long wordTime;

    /** Event so'zi va koordinata bitta xabarda yoki 5 soniya ichida ketma-ket kelsa, metka qo'yadi. */
    static void fromChat(String message) {
        if (!Nova.ON.get("Auto Event") || SKIP.matcher(message).find()) return;
        String text = message.replaceAll("§.", "");
        long now = System.currentTimeMillis();
        if (WORDS.matcher(text).find()) wordTime = now;
        if (now - wordTime > 5000) return;
        Vec3d pos;
        Matcher m = XYZ.matcher(text);
        if (m.find()) {
            pos = new Vec3d(Integer.parseInt(m.group(1)) + 0.5, Integer.parseInt(m.group(2)) + 0.5,
                    Integer.parseInt(m.group(3)) + 0.5);
        } else {
            m = XZ.matcher(text);
            if (!m.find()) return;
            pos = new Vec3d(Integer.parseInt(m.group(1)) + 0.5, 70, Integer.parseInt(m.group(2)) + 0.5);
        }
        wordTime = 0;
        MARKS.removeIf(k -> k.shape == -2);
        MARKS.add(0, new Mark(pos, 2, -2, "Event"));
        save();
    }

    static void checkDeath(MinecraftClient mc) {
        boolean dead = mc.player.isDead();
        if (dead && !wasDead) {
            MARKS.removeIf(m -> m.shape == -1);
            MARKS.add(0, new Mark(new Vec3d(mc.player.getX(), mc.player.getY() + 1, mc.player.getZ()), 0, -1, "O'lgan joyim"));
            save();
        }
        wasDead = dead;
    }
    static final int MAX = 8;
    static final List<Mark> MARKS = new ArrayList<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova-marks.txt");

    static {
        try {
            for (String line : Files.readAllLines(FILE)) {
                String[] a = line.split(",", 6);
                try {
                    MARKS.add(new Mark(new Vec3d(Double.parseDouble(a[0]), Double.parseDouble(a[1]), Double.parseDouble(a[2])),
                            Integer.parseInt(a[3]), Integer.parseInt(a[4]), a[5]));
                } catch (RuntimeException ignored) { }
            }
        } catch (IOException ignored) { }
    }

    static void save() {
        List<String> lines = new ArrayList<>();
        for (Mark m : MARKS)
            lines.add(m.pos.x + "," + m.pos.y + "," + m.pos.z + "," + m.color + "," + m.shape + "," + m.name);
        try { Files.write(FILE, lines); } catch (IOException e) { e.printStackTrace(); }
    }

    /** "X Y Z" yoki "X Z" ko'rinishidagi matndan metka qo'shadi. */
    static boolean add(String text, double playerY, String name, int color, int shape) {
        List<Integer> n = new ArrayList<>();
        Matcher m = Pattern.compile("-?\\d{1,8}").matcher(text);
        while (m.find()) n.add(Integer.parseInt(m.group()));
        if (MARKS.size() >= MAX || n.size() < 2 || n.size() > 3) return false;
        Vec3d pos = n.size() == 2 ? new Vec3d(n.get(0) + 0.5, playerY, n.get(1) + 0.5)
                : new Vec3d(n.get(0) + 0.5, n.get(1) + 0.5, n.get(2) + 0.5);
        MARKS.add(new Mark(pos, color, shape, name.isBlank() ? "Metka " + (MARKS.size() + 1) : name.trim()));
        save();
        return true;
    }

    /** Dunyodagi nuqtaning ekrandagi o'rni, orqada bo'lsa null. */
    static double[] project(DrawContext c, MinecraftClient mc, Vec3d v) {
        Vec3d d = v.subtract(mc.player.getCameraPosVec(mc.getRenderTickCounter().getTickProgress(false)));
        double yaw = Math.toRadians(mc.player.getYaw()), pitch = Math.toRadians(mc.player.getPitch());
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        double front = -d.x * sy * cp - d.y * sp + d.z * cy * cp;
        if (front <= 0.05 || !mc.options.getPerspective().isFirstPerson()) return null;
        double right = -d.x * cy - d.z * sy;
        double up = -d.x * sy * sp + d.y * cp + d.z * cy * sp;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();
        double scale = h / 2.0 / Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2);
        double stretch = Nova.ON.get("Aspect Ratio") ? Nova.STRETCH : 1;
        return new double[]{w / 2.0 + right / front * scale * stretch, h / 2.0 - up / front * scale};
    }

    static void draw(DrawContext c, MinecraftClient mc) {
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight(), left = 0, right = 0;
        for (Mark m : MARKS) {
            Vec3d d = m.pos.subtract(mc.player.getCameraPosVec(1f));
            double[] p = project(c, mc, m.pos);
            String arrow = "";
            int color = COLORS[Math.floorMod(m.color, COLORS.length)];
            int x, y;
            if (p != null && p[0] >= 30 && p[0] <= w - 30) {
                x = (int) p[0];
                y = (int) Math.max(30, Math.min(h - 70, p[1]));
            } else {
                double yaw = Math.toRadians(mc.player.getYaw());
                boolean toRight = -d.x * Math.cos(yaw) - d.z * Math.sin(yaw) >= 0;
                x = toRight ? w - 45 : 45;
                y = h / 2 - 40 + 24 * (toRight ? right++ : left++);
                arrow = toRight ? "▶" : "◀";
            }
            c.drawItem(icon(m.shape), x - 8, y - 12);
            if (!arrow.isEmpty()) c.drawTextWithShadow(mc.textRenderer, arrow, arrow.equals("▶") ? x + 11 : x - 17, y - 8, color);
            String label = m.name + " " + (int) Math.sqrt(d.x * d.x + d.z * d.z) + " m";
            c.drawCenteredTextWithShadow(mc.textRenderer, label, x, y + 7, color);
        }
    }
}

package nova;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;

public final class Pos {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova-hud.properties");
    private static final Properties SAVED = new Properties();
    /** Oxirgi kadrda chizilgan elementlar: x, y, eni, bo'yi. */
    static final Map<String, int[]> BOUNDS = new LinkedHashMap<>();

    static {
        try (Reader r = Files.newBufferedReader(FILE)) { SAVED.load(r); } catch (IOException ignored) { }
    }

    static int[] get(String id, int dx, int dy, int w, int h, int sw, int sh) {
        int x = dx, y = dy;
        String v = SAVED.getProperty(id);
        if (v != null) {
            try {
                String[] p = v.split(",");
                x = Integer.parseInt(p[0]);
                y = Integer.parseInt(p[1]);
            } catch (RuntimeException ignored) { }
        }
        x = Math.max(0, Math.min(x, sw - w));
        y = Math.max(0, Math.min(y, sh - h));
        int[] b = {x, y, w, h};
        BOUNDS.put(id, b);
        return b;
    }

    static void set(String id, int x, int y) { SAVED.setProperty(id, x + "," + y); }
    static void reset() { SAVED.clear(); save(); }

    static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { SAVED.store(w, "Nova HUD"); }
        catch (IOException e) { e.printStackTrace(); }
    }
}

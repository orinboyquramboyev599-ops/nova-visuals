package nova;

import com.novavisuals.render.Render2DUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class Menu extends Screen {
    private final long opened = System.currentTimeMillis();

    public Menu() { super(Text.literal("Nova")); }

    private int left() { return width / 2 - 160; }
    private int top() { return height / 2 - 110; }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void button(DrawContext c, String text, int x, int y, int mx, int my) {
        Render2DUtil.roundedRect(c, x, y, 147, 20, 6, in(mx, my, x, y, 147, 20) ? 0xFF3A3A58 : 0xFF26263A);
        c.drawCenteredTextWithShadow(textRenderer, text, x + 73, y + 6, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        float p = Math.min(1f, (System.currentTimeMillis() - opened) / 250f);
        int x = left(), y = top() + (int) ((1 - p) * (1 - p) * 40);
        Render2DUtil.roundedRect(c, x - 1, y - 1, 322, 222, 11, Nova.accent(0));
        Render2DUtil.roundedRect(c, x, y, 320, 220, 10, 0xF2121216);
        c.drawTextWithShadow(textRenderer, "NOVA VISUALS", x + 14, y + 13, Nova.accent(500));
        long active = Nova.ON.values().stream().filter(v -> v).count();
        String count = active + "/" + Nova.ON.size() + " yoqilgan";
        c.drawTextWithShadow(textRenderer, count, x + 306 - textRenderer.getWidth(count), y + 13, 0xFF8A8AA0);
        c.fill(x + 10, y + 28, x + 310, y + 29, 0xFF2A2A3A);
        int i = 0;
        for (var e : Nova.ON.entrySet()) {
            int bx = x + 10 + (i % 2) * 153, by = y + 35 + (i / 2) * 25;
            boolean on = e.getValue();
            Render2DUtil.roundedRect(c, bx, by, 147, 22, 6, in(mx, my, bx, by, 147, 22) ? 0xFF2C2C44 : 0xFF1C1C28);
            c.drawTextWithShadow(textRenderer, e.getKey(), bx + 9, by + 7, on ? 0xFFFFFFFF : 0xFF8A8AA0);
            Render2DUtil.roundedRect(c, bx + 118, by + 5, 22, 12, 6, on ? Nova.accent(i * 200) : 0xFF44445A);
            Render2DUtil.roundedRect(c, on ? bx + 129 : bx + 119, by + 6, 10, 10, 5, 0xFFFFFFFF);
            i++;
        }
        button(c, "HUD joylashuvi", x + 10, y + 191, mx, my);
        button(c, "Metka qo'yish", x + 163, y + 191, mx, my);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int x = left(), y = top();
            if (in(click.x(), click.y(), x + 10, y + 191, 147, 20)) { client.setScreen(new Editor()); return true; }
            if (in(click.x(), click.y(), x + 163, y + 191, 147, 20)) { client.setScreen(new WaypointScreen()); return true; }
            List<String> names = new ArrayList<>(Nova.ON.keySet());
            for (int i = 0; i < names.size(); i++) {
                if (in(click.x(), click.y(), x + 10 + (i % 2) * 153, y + 35 + (i / 2) * 25, 147, 22)) {
                    Nova.ON.put(names.get(i), !Nova.ON.get(names.get(i)));
                    Nova.save();
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() { return false; }
}

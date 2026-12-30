package nova;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class Menu extends Screen {
    private final long opened = System.currentTimeMillis();

    public Menu() { super(Text.literal("Nova")); }

    private int left() { return width / 2 - 155; }
    private int top() { return height / 2 - 95; }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        float p = Math.min(1f, (System.currentTimeMillis() - opened) / 250f);
        int slide = (int) ((1 - p) * (1 - p) * 60), x = left(), y = top() + slide;
        c.fill(0, 0, width, height, (int) (p * 150) << 24);
        c.fill(x - 2, y - 2, x + 312, y + 192, Nova.accent(0));
        c.fillGradient(x, y, x + 310, y + 190, 0xF5181826, 0xF50A0A12);
        c.drawCenteredTextWithShadow(textRenderer, "✦ NOVA VISUALS ✦", width / 2, y + 12, Nova.accent(500));
        int i = 0;
        for (var e : Nova.ON.entrySet()) {
            int bx = x + 10 + (i % 2) * 150, by = y + 32 + (i / 2) * 25;
            boolean hover = mx >= bx && mx < bx + 140 && my >= by && my < by + 21;
            c.fill(bx, by, bx + 140, by + 21, hover ? 0xFF2C2C44 : 0xFF1E1E2E);
            c.drawTextWithShadow(textRenderer, e.getKey(), bx + 7, by + 7, 0xFFFFFFFF);
            c.fill(bx + 112, by + 6, bx + 134, by + 15, e.getValue() ? Nova.accent(i * 200) : 0xFF55556A);
            int knob = e.getValue() ? bx + 125 : bx + 113;
            c.fill(knob, by + 7, knob + 8, by + 14, 0xFFFFFFFF);
            i++;
        }
        c.fill(width / 2 - 70, y + 196, width / 2 + 70, y + 214, Nova.accent(0));
        c.drawCenteredTextWithShadow(textRenderer, "HUD joylashuvi", width / 2, y + 201, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            if (Math.abs(click.x() - width / 2) <= 70 && click.y() >= top() + 196 && click.y() < top() + 214) {
                client.setScreen(new Editor());
                return true;
            }
            List<String> names = new ArrayList<>(Nova.ON.keySet());
            for (int i = 0; i < names.size(); i++) {
                int bx = left() + 10 + (i % 2) * 150, by = top() + 32 + (i / 2) * 25;
                if (click.x() >= bx && click.x() < bx + 140 && click.y() >= by && click.y() < by + 21) {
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

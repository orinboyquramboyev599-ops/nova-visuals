package nova;

import java.util.Map;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class Editor extends Screen {
    private String dragging;
    private int offX, offY;

    public Editor() { super(Text.literal("HUD Editor")); }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) { }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        for (int[] b : Pos.BOUNDS.values()) {
            int col = Nova.accent(0);
            c.fill(b[0] - 1, b[1] - 1, b[0] + b[2] + 1, b[1], col);
            c.fill(b[0] - 1, b[1] + b[3], b[0] + b[2] + 1, b[1] + b[3] + 1, col);
            c.fill(b[0] - 1, b[1], b[0], b[1] + b[3], col);
            c.fill(b[0] + b[2], b[1], b[0] + b[2] + 1, b[1] + b[3], col);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Sichqoncha bilan suring | O'ng tugma: asliga qaytarish | ESC: chiqish",
                width / 2, 8, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 1) { Pos.reset(); return true; }
        for (Map.Entry<String, int[]> e : Pos.BOUNDS.entrySet()) {
            int[] b = e.getValue();
            if (click.x() >= b[0] && click.x() < b[0] + b[2] && click.y() >= b[1] && click.y() < b[1] + b[3]) {
                dragging = e.getKey();
                offX = (int) click.x() - b[0];
                offY = (int) click.y() - b[1];
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging == null) return false;
        Pos.set(dragging, (int) click.x() - offX, (int) click.y() - offY);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        Pos.save();
        return true;
    }

    @Override
    public void removed() { Pos.save(); }

    @Override
    public boolean shouldPause() { return false; }
}

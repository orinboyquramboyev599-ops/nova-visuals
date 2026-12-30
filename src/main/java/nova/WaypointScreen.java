package nova;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class WaypointScreen extends Screen {
    private TextFieldWidget field;

    public WaypointScreen() { super(Text.literal("Metka")); }

    @Override
    protected void init() {
        field = new TextFieldWidget(textRenderer, width / 2 - 100, height / 2 - 20, 200, 20, Text.literal("Koordinata"));
        field.setMaxLength(64);
        addDrawableChild(field);
        addDrawableChild(ButtonWidget.builder(Text.literal("Qo'yish"), b -> {
            if (client.player != null && Waypoint.set(field.getText(), client.player.getY())) close();
        }).dimensions(width / 2 - 100, height / 2 + 6, 97, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("O'chirish"), b -> {
            Waypoint.target = null;
            close();
        }).dimensions(width / 2 + 3, height / 2 + 6, 97, 20).build());
        setInitialFocus(field);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Koordinata: X Y Z yoki X Z", width / 2, height / 2 - 36, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}

package nova;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class WaypointScreen extends Screen {
    private TextFieldWidget nameField, posField;
    private String name = "", pos = "";
    private int color, shape;

    public WaypointScreen() { super(Text.literal("Metkalar")); }

    private int top() { return height / 2 - 110; }

    private TextFieldWidget field(int y, String value) {
        TextFieldWidget f = new TextFieldWidget(textRenderer, width / 2 - 60, y, 170, 18, Text.empty());
        f.setMaxLength(40);
        f.setText(value);
        return addDrawableChild(f);
    }

    private void button(String text, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(text), b -> action.run()).dimensions(x, y, w, 18).build());
    }

    private void refresh() {
        name = nameField.getText();
        pos = posField.getText();
        clearAndInit();
    }

    @Override
    protected void init() {
        int x = width / 2 - 110, y = top();
        nameField = field(y, name);
        posField = field(y + 22, pos);
        button("Rang: " + Waypoint.COLOR_NAMES[color], x, y + 44, 108, () -> {
            color = (color + 1) % Waypoint.COLORS.length;
            refresh();
        });
        button("Belgi: " + Waypoint.SHAPES[shape], x + 112, y + 44, 108, () -> {
            shape = (shape + 1) % Waypoint.SHAPES.length;
            refresh();
        });
        button("Metka qo'shish", x, y + 66, 220, () -> {
            if (client.player != null && Waypoint.add(posField.getText(), client.player.getY(), nameField.getText(), color, shape)) {
                nameField.setText("");
                posField.setText("");
                refresh();
            }
        });
        for (int i = 0; i < Waypoint.MARKS.size(); i++) {
            int index = i;
            button("✖", x + 202, y + 92 + i * 18, 18, () -> {
                Waypoint.MARKS.remove(index);
                Waypoint.save();
                refresh();
            });
        }
        setInitialFocus(nameField);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        int x = width / 2 - 110, y = top();
        c.drawTextWithShadow(textRenderer, "Nomi", x, y + 5, 0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer, "X Y Z", x, y + 27, 0xFFFFFFFF);
        for (int i = 0; i < Waypoint.MARKS.size(); i++) {
            var m = Waypoint.MARKS.get(i);
            c.drawItem(Waypoint.icon(m.shape()), x, y + 93 + i * 18);
            String text = m.name() + "  "
                    + (int) Math.floor(m.pos().x) + " " + (int) Math.floor(m.pos().y) + " " + (int) Math.floor(m.pos().z);
            c.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(text, 178), x + 20, y + 97 + i * 18,
                    Waypoint.COLORS[Math.floorMod(m.color(), Waypoint.COLORS.length)]);
        }
    }

    @Override
    public boolean shouldPause() { return false; }
}

package pl.requard.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Przeciąganie, skala, kolor i tło elementów HUD. */
public class EditorScreen extends Screen {
    private Modules.Module selected;
    private double grabX, grabY;

    public EditorScreen() { super(Text.literal("Edytor HUD")); }

    private Modules.Module at(double x, double y) {
        for (var m : Modules.ALL)
            if (m.on && m.category.equals("HUD") && x >= m.x && y >= m.y
                    && x <= m.x + m.width * m.scale && y <= m.y + m.height * m.scale) return m;
        return null;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x55000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        Modules.render(context, true);
        context.drawCenteredTextWithShadow(textRenderer, "Przeciągnij. Kółko: skala. Prawy: kolor. Środkowy: tło. Esc: zapisz.",
                width / 2, height - 24, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        selected = at(x, y);
        if (selected == null) return super.mouseClicked(x, y, button);
        if (button == 1) selected.color = (selected.color + 1) % Modules.COLORS.length;
        if (button == 2) selected.background = !selected.background;
        grabX = x - selected.x;
        grabY = y - selected.y;
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (selected == null || button != 0) return false;
        selected.x = snap((int) (x - grabX), width - (int) (selected.width * selected.scale));
        selected.y = snap((int) (y - grabY), height - (int) (selected.height * selected.scale));
        return true;
    }

    private static int snap(int value, int max) {
        if (value < 6) return 0;
        return value > max - 6 ? max : value;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        var m = at(x, y);
        if (m == null) return false;
        m.scale = Math.max(0.5f, Math.min(3f, m.scale + (float) vertical * 0.1f));
        return true;
    }

    @Override
    public void close() {
        Requard.save();
        client.setScreen(new MenuScreen());
    }

    @Override
    public boolean shouldPause() { return false; }
}

package pl.requard.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static String category = "HUD";
    private final List<ButtonWidget> tiles = new ArrayList<>();
    private final List<Integer> rows = new ArrayList<>();
    private TextFieldWidget search;
    private long opened;

    public MenuScreen() { super(Text.literal("Requard Menu")); }

    @Override
    protected void init() {
        String query = search == null ? "" : search.getText();
        search = new TextFieldWidget(textRenderer, width / 2 - 154, 34, 308, 18, Text.literal("Szukaj"));
        search.setPlaceholder(Text.literal("Szukaj modułu"));
        search.setText(query);
        search.setChangedListener(text -> layout());
        addDrawableChild(search);
        String[] categories = {"HUD", "Wygląd", "Ustawienia"};
        for (int i = 0; i < categories.length; i++) {
            String c = categories[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(c), b -> {
                category = c;
                search.setText("");
                clearAndInit();
            }).dimensions(width / 2 - 154 + i * 104, 56, 100, 18).build());
        }
        if (category.equals("Ustawienia")) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Edytor HUD"), b -> client.setScreen(new EditorScreen()))
                    .dimensions(width / 2 - 154, height - 30, 150, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Reset HUD"), b -> {
                for (int i = 0; i < Modules.ALL.size(); i++) Modules.ALL.get(i).reset(i);
                Requard.save();
                clearAndInit();
            }).dimensions(width / 2 + 4, height - 30, 150, 20).build());
        }
        tiles.clear();
        layout();
        opened = System.currentTimeMillis();
    }

    private void layout() {
        tiles.forEach(this::remove);
        tiles.clear();
        rows.clear();
        String query = search.getText().toLowerCase();
        for (var m : Modules.ALL) {
            if (query.isEmpty() ? !m.category.equals(category) : !m.name.toLowerCase().contains(query)) continue;
            int i = tiles.size();
            int y = 80 + (i / 2) * 22;
            tiles.add(addDrawableChild(ButtonWidget.builder(label(m), b -> {
                m.on = !m.on;
                Requard.save();
                b.setMessage(label(m));
            }).dimensions(width / 2 - 154 + (i % 2) * 158, y, 150, 20).build()));
            rows.add(y);
        }
    }

    private static Text label(Modules.Module m) {
        return Text.literal((m.on ? "● " : "○ ") + m.name);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        for (int i = 0; i < tiles.size(); i++) {
            float t = Math.max(0, Math.min(1, (System.currentTimeMillis() - opened - i * 30) / 200f));
            tiles.get(i).setY(rows.get(i) + Math.round((1 - t) * (1 - t) * 16));
        }
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFFFF);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (Requard.menuKey.matchesKey(key, scan)) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}

package pl.requard.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.util.*;

/** Moduły i ich ustawienia. Tylko wyświetlanie i wygoda, bez cheatów. */
final class Modules {
    static final int[] COLORS = {0xFFFFFFFF, 0xFF1FC96B, 0xFF22A7D8, 0xFFFFD34E, 0xFFFF6B6B, 0xFFC084FC};

    static final class Module {
        final String name, category;
        boolean on, background = true;
        int x, y, color, width, height;
        float scale = 1;
        Module(String name, String category, int index) {
            this.name = name;
            this.category = category;
            reset(index);
        }
        void reset(int index) {
            on = category.equals("HUD");
            x = 4 + (index / 9) * 110;
            y = 4 + (index % 9) * 18;
            scale = 1;
            color = 0;
            background = true;
        }
    }

    static final List<Module> ALL = new ArrayList<>();
    static {
        for (String n : new String[]{"FPS", "Ping", "Współrzędne", "Kierunek", "Biom", "Godzina", "Czas sesji",
                "Keystrokes", "CPS", "Zbroja", "Przedmiot", "Mikstury"}) ALL.add(new Module(n, "HUD", ALL.size()));
        ALL.add(new Module("Zoom (klawisz C)", "Wygląd", ALL.size()));
        ALL.add(new Module("Toggle sprint", "Ustawienia", ALL.size()));
    }
    private static final long START = System.currentTimeMillis();
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasDown;

    static boolean on(String name) {
        return ALL.stream().anyMatch(m -> m.name.startsWith(name) && m.on);
    }

    static void render(DrawContext context, boolean editing) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || (client.options.hudHidden && !editing)) return;
        long now = System.currentTimeMillis();
        boolean down = client.currentScreen == null
                && GLFW.glfwGetMouseButton(client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !wasDown) CLICKS.add(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.remove();

        for (Module m : ALL) {
            if (!m.on || !m.category.equals("HUD")) continue;
            context.getMatrices().push();
            context.getMatrices().translate(m.x, m.y, 0);
            context.getMatrices().scale(m.scale, m.scale, 1);
            draw(context, m, now, editing);
            context.getMatrices().pop();
        }
    }

    private static void draw(DrawContext context, Module m, long now, boolean editing) {
        MinecraftClient client = MinecraftClient.getInstance();
        var player = client.player;
        List<ItemStack> items = new ArrayList<>();
        List<String> lines = new ArrayList<>();
        switch (m.name) {
            case "FPS" -> lines.add(client.getCurrentFps() + " FPS");
            case "Ping" -> {
                var network = client.getNetworkHandler();
                var entry = network == null ? null : network.getPlayerListEntry(player.getUuid());
                if (entry != null) lines.add(entry.getLatency() + " ms");
            }
            case "Współrzędne" -> lines.add("XYZ " + player.getBlockX() + " " + player.getBlockY() + " " + player.getBlockZ());
            case "Kierunek" -> lines.add("Kierunek: " + player.getHorizontalFacing().asString());
            case "Biom" -> lines.add("Biom: " + client.world.getBiome(player.getBlockPos()).getKey()
                    .map(key -> key.getValue().getPath()).orElse("?"));
            case "Godzina" -> lines.add(LocalTime.now().withNano(0).toString());
            case "Czas sesji" -> {
                long s = (now - START) / 1000;
                lines.add(String.format("Sesja %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
            }
            case "CPS" -> lines.add(CLICKS.size() + " CPS");
            case "Keystrokes" -> {
                var o = client.options;
                lines.add("    " + key(o.forwardKey.isPressed(), "W"));
                lines.add(key(o.leftKey.isPressed(), "A") + key(o.backKey.isPressed(), "S") + key(o.rightKey.isPressed(), "D"));
                lines.add(key(o.jumpKey.isPressed(), "SPACJA"));
            }
            case "Mikstury" -> {
                for (var effect : player.getStatusEffects())
                    lines.add(effect.getEffectType().value().getName().getString() + " " + effect.getDuration() / 20 + " s");
            }
            case "Zbroja" -> player.getInventory().armor.forEach(items::add);
            case "Przedmiot" -> items.add(player.getMainHandStack());
            default -> { }
        }
        items.removeIf(ItemStack::isEmpty);
        if (editing && lines.isEmpty() && items.isEmpty()) lines.add(m.name);

        var font = client.textRenderer;
        int width = items.isEmpty() ? 0 : 20;
        for (String line : lines) width = Math.max(width, font.getWidth(line) + 8);
        int height = lines.size() * 12 + items.size() * 18;
        m.width = width;
        m.height = height;
        if (m.background && height > 0) context.fill(0, 0, width, height, 0xAA0B0D12);
        int y = 0;
        for (String line : lines) {
            context.drawTextWithShadow(font, line, 4, y + 2, COLORS[m.color]);
            y += 12;
        }
        for (ItemStack stack : items) {
            context.drawItem(stack, 2, y + 1);
            context.drawItemInSlot(font, stack, 2, y + 1);
            y += 18;
        }
    }

    private static String key(boolean pressed, String label) {
        return pressed ? "[" + label + "]" : " " + label + " ";
    }
}

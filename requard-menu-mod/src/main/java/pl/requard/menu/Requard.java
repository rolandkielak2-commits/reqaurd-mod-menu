package pl.requard.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Requard implements ClientModInitializer {
    static KeyBinding menuKey;
    public static KeyBinding zoomKey;
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("requard-hud.txt");

    /** Używane przez mixin. */
    public static boolean zooming() {
        return zoomKey != null && zoomKey.isPressed() && Modules.on("Zoom");
    }

    @Override
    public void onInitializeClient() {
        load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.requard.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_INSERT, "category.requard"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.requard.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.requard"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new MenuScreen());
            if (Modules.on("Toggle sprint") && client.player != null && client.currentScreen == null
                    && client.options.forwardKey.isPressed()) client.player.setSprinting(true);
        });
        HudRenderCallback.EVENT.register((context, tick) -> {
            if (!(net.minecraft.client.MinecraftClient.getInstance().currentScreen instanceof EditorScreen))
                Modules.render(context, false);
        });
    }

    private static void load() {
        try {
            if (!Files.exists(CONFIG)) return;
            for (String line : Files.readAllLines(CONFIG)) {
                String[] p = line.split(";");
                for (var m : Modules.ALL) {
                    if (p.length != 7 || !m.name.equals(p[0])) continue;
                    m.on = Boolean.parseBoolean(p[1]);
                    m.x = Integer.parseInt(p[2]);
                    m.y = Integer.parseInt(p[3]);
                    m.scale = Float.parseFloat(p[4]);
                    m.color = Math.floorMod(Integer.parseInt(p[5]), Modules.COLORS.length);
                    m.background = Boolean.parseBoolean(p[6]);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Requard: nie można wczytać ustawień: " + e);
        }
    }

    static void save() {
        List<String> lines = new ArrayList<>();
        for (var m : Modules.ALL)
            lines.add(String.join(";", m.name, "" + m.on, "" + m.x, "" + m.y, "" + m.scale, "" + m.color, "" + m.background));
        try {
            Files.write(CONFIG, lines);
        } catch (IOException e) {
            System.err.println("Requard: nie można zapisać ustawień: " + e);
        }
    }
}

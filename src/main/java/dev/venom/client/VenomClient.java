package dev.venom.client;

import dev.venom.client.gui.VenomScreen;
import dev.venom.client.module.Feature;
import dev.venom.client.module.FeatureRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class VenomClient implements ClientModInitializer {
    private static KeyBinding openMenu;
    private static final int ACID = 0xFFB7F36B;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("venomdlc", "main"));
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.venom.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new VenomScreen());
            }
        });
        HudElementRegistry.addLast(Identifier.of("venomdlc", "overlay"), (context, tickCounter) -> renderHud(MinecraftClient.getInstance(), context));
    }

    private static void renderHud(MinecraftClient client, net.minecraft.client.gui.DrawContext context) {
        if (client.player == null || client.world == null) return;
        int x = 8;
        int y = 8;
        if (enabled("watermark")) {
            context.fill(x - 4, y - 3, x + 91, y + 13, 0x990D100D);
            context.fill(x - 4, y - 3, x - 2, y + 13, ACID);
            context.drawText(client.textRenderer, Text.literal("VENOM DLC"), x + 2, y, ACID, true);
            y += 20;
        }
        if (enabled("coordinates")) {
            String coords = String.format("XYZ  %.1f  %.1f  %.1f", client.player.getX(), client.player.getY(), client.player.getZ());
            context.drawText(client.textRenderer, Text.literal(coords), x, y, 0xFFE5E9E1, true);
            y += 11;
        }
        if (enabled("fps")) {
            context.drawText(client.textRenderer, Text.literal("FPS  " + client.getCurrentFps()), x, y, 0xFFE5E9E1, true);
            y += 11;
        }
        if (enabled("clock")) {
            context.drawText(client.textRenderer, Text.literal("TIME  " + LocalTime.now().format(CLOCK)), x, y, 0xFFE5E9E1, true);
        }
        if (enabled("crosshair")) {
            int cx = context.getScaledWindowWidth() / 2;
            int cy = context.getScaledWindowHeight() / 2;
            context.fill(cx - 5, cy, cx + 6, cy + 1, 0xCC0A0C0A);
            context.fill(cx, cy - 5, cx + 1, cy + 6, 0xCC0A0C0A);
            context.fill(cx - 4, cy, cx + 5, cy + 1, ACID);
            context.fill(cx, cy - 4, cx + 1, cy + 5, ACID);
        }
    }

    private static boolean enabled(String id) {
        Feature feature = FeatureRegistry.get(id);
        return feature != null && feature.enabled();
    }
}

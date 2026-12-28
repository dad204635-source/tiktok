package dev.shortsframe;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ShortsFrameClient implements ClientModInitializer {
    private boolean enabled = false;
    private int style = 0; // 0 черные, 1 полупрозрачные, 2 только линии

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category =
                KeyBinding.Category.create(Identifier.of("shortsframe", "main"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.shortsframe.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F8, category));
        KeyBinding switchStyle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.shortsframe.style", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F9, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) enabled = !enabled;
            while (switchStyle.wasPressed()) style = (style + 1) % 3;
        });

        HudElementRegistry.addLast(Identifier.of("shortsframe", "bars"),
                (context, tickCounter) -> render(context));
    }

    private void render(DrawContext context) {
        if (!enabled) return;

        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        int frame = Math.round(height * 9f / 16f);
        if (frame >= width) return;

        int left = (width - frame) / 2;
        int right = left + frame;

        if (style == 2) {
            context.fill(left - 1, 0, left, height, 0xFFFFFFFF);
            context.fill(right, 0, right + 1, height, 0xFFFFFFFF);
        } else {
            int color = style == 0 ? 0xFF000000 : 0x99000000;
            context.fill(0, 0, left, height, color);
            context.fill(right, 0, width, height, color);
        }
    }
}

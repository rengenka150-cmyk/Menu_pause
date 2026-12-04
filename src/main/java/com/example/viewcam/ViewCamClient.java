package com.example.viewcam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class ViewCamClient implements ClientModInitializer {

    private static KeyBinding setCamKey;
    private static KeyBinding toggleCamKey;

    public static boolean camActive = false;
    public static Vec3d camPos = null;
    public static float camYaw = 0f;
    public static float camPitch = 0f;

    @Override
    public void onInitializeClient() {
        setCamKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.viewcam.set",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "category.viewcam"
        ));

        toggleCamKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.viewcam.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.viewcam"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (setCamKey.wasPressed()) {
                camPos = client.player.getEyePos();
                camYaw = client.player.getYaw();
                camPitch = client.player.getPitch();
                camActive = true;
                client.player.sendMessage(Text.literal("§a[ViewCam] Камера поставлена"), true);
            }

            while (toggleCamKey.wasPressed()) {
                if (camPos != null) {
                    camActive = !camActive;
                    client.player.sendMessage(Text.literal(
                            camActive ? "§a[ViewCam] Окно включено" : "§7[ViewCam] Окно выключено"
                    ), true);
                } else {
                    client.player.sendMessage(Text.literal("§e[ViewCam] Сначала нажми V для постановки камеры"), true);
                }
            }
        });

        HudRenderCallback.EVENT.register(this::renderCamWindow);
    }

    private void renderCamWindow(DrawContext context, RenderTickCounter tickCounter) {
        if (!camActive || camPos == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth = client.getWindow().getScaledWidth();

        int boxWidth = 160;
        int boxHeight = 90;
        int x = screenWidth - boxWidth - 10;
        int y = 10;

        context.fill(x - 2, y - 2, x + boxWidth + 2, y + boxHeight + 2, 0xAA000000);
        context.drawBorder(x - 2, y - 2, boxWidth + 4, boxHeight + 4, 0xFF55FF55);

        String coords = String.format("CAM: %.0f, %.0f, %.0f", camPos.x, camPos.y, camPos.z);
        context.drawText(client.textRenderer, coords, x + 4, y + boxHeight - 10, 0xFFFFFFFF, true);
    }
}

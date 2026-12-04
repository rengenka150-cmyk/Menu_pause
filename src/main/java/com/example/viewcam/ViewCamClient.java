package com.example.viewcam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class ViewCamClient implements ClientModInitializer {

    public static boolean camActive = false;
    public static double camX;
    public static double camY;
    public static double camZ;
    public static float camYaw;
    public static float camPitch;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register((Minecraft client) -> {
            if (client.player == null) {
                return;
            }
            camX = client.player.getX();
            camY = client.player.getEyeY();
            camZ = client.player.getZ();
            camYaw = client.player.getYRot();
            camPitch = client.player.getXRot();
        });
    }
}

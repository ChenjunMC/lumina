package dev.lumina.client;

import dev.lumina.config.LuminaConfig;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;

/**
 * Hold-to-zoom. The FOV modifier is interpolated every frame so that zooming
 * in and out feels smooth instead of snapping.
 */
public final class Zoom {

    private static float current = 1.0F;

    private Zoom() {
    }

    public static void onComputeFov(ComputeFovModifierEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        LuminaConfig.Data config = LuminaConfig.get();

        boolean active = Keys.zoom != null
                && Keys.zoom.isDown()
                && minecraft.player != null
                && minecraft.screen == null;

        float target = active ? (float) (1.0D / Math.max(1.0D, config.zoomFactor)) : 1.0F;

        if (config.smoothZoom) {
            current += (target - current) * 0.35F;
        } else {
            current = target;
        }

        if (Math.abs(current - 1.0F) > 1.0E-4F) {
            event.setNewFovModifier(event.getNewFovModifier() * current);
        }
    }

    public static void reset() {
        current = 1.0F;
    }
}

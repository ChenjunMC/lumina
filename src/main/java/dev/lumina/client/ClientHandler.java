package dev.lumina.client;

import dev.lumina.client.gui.LuminaConfigScreen;
import dev.lumina.client.hud.HudRenderer;
import dev.lumina.client.shulker.ClientShulkerPreviewTooltip;
import dev.lumina.client.shulker.ShulkerPreviewTooltip;
import dev.lumina.config.LuminaConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.Locale;

/**
 * Glue code between the NeoForge events and the individual features.
 */
public final class ClientHandler {

    private ClientHandler() {
    }

    /* ------------------------------------------------------------------ */
    /* Event handlers                                                      */
    /* ------------------------------------------------------------------ */

    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        Keys.register(event);
    }

    public static void onRegisterTooltipComponentFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ShulkerPreviewTooltip.class, ClientShulkerPreviewTooltip::new);
    }

    public static void onItemTooltip(ItemTooltipEvent event) {
        if (ShulkerPreviewTooltip.isShulkerBox(event.getItemStack())) {
            ShulkerPreviewTooltip.stripVanillaLines(event.getToolTip());
        }
    }

    public static void onComputeFovModifier(ComputeFovModifierEvent event) {
        Zoom.onComputeFov(event);
    }

    public static void onRenderGuiPost(RenderGuiEvent.Post event) {
        HudRenderer.render(event.getGuiGraphics());
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        LuminaConfig.Data config = LuminaConfig.get();

        if (Keys.hud != null) {
            while (Keys.hud.consumeClick()) {
                config.hudEnabled = !config.hudEnabled;
                LuminaConfig.save();
                actionBar(minecraft, "lumina.msg.hud", config.hudEnabled);
            }
        }

        if (Keys.fullbright != null) {
            while (Keys.fullbright.consumeClick()) {
                Fullbright.toggle();
                actionBar(minecraft, "lumina.msg.fullbright", Fullbright.isEnabled());
            }
        }

        if (Keys.copyCoords != null) {
            while (Keys.copyCoords.consumeClick()) {
                copyCoordinates(minecraft, player, config);
            }
        }

        if (Keys.config != null) {
            while (Keys.config.consumeClick()) {
                if (minecraft.screen == null) {
                    minecraft.setScreen(new LuminaConfigScreen(null));
                }
            }
        }

        if (config.autoSprint && minecraft.screen == null && !player.isShiftKeyDown()
                && minecraft.options.keyUp.isDown()
                && player.getFoodData().getFoodLevel() > 6) {
            player.setSprinting(true);
        }
    }

    /* ------------------------------------------------------------------ */
    /* Helpers                                                             */
    /* ------------------------------------------------------------------ */

    private static void copyCoordinates(Minecraft minecraft, LocalPlayer player, LuminaConfig.Data config) {
        String coords = String.format(Locale.ROOT, "%.2f %.2f %.2f", player.getX(), player.getY(), player.getZ());

        String text = coords;
        if (config.copyAsTpCommand) {
            text = "/tp @s " + coords;
        }
        if (config.copyWithDimension && minecraft.level != null) {
            text = minecraft.level.dimension().identifier() + " " + text;
        }

        minecraft.keyboardHandler.setClipboard(text);

        if (player != null) {
            player.displayClientMessage(
                    Component.translatable("lumina.msg.copied", Component.literal(text)), false);
        }
    }

    private static void actionBar(Minecraft minecraft, String key, boolean on) {
        if (minecraft.player == null) {
            return;
        }
        minecraft.player.displayClientMessage(
                Component.translatable(key, Component.translatable(on ? "lumina.state.on" : "lumina.state.off")),
                true);
    }

    /** Utility used by the config screen. */
    public static Component toggleLabel(String key, boolean value) {
        return Component.translatable("lumina.config.entry",
                Component.translatable(key),
                Component.translatable(value ? "lumina.state.on" : "lumina.state.off"));
    }

    /** Convenience for key rebinding screens. */
    public static KeyMapping[] mappings() {
        return new KeyMapping[]{Keys.hud, Keys.fullbright, Keys.zoom, Keys.copyCoords, Keys.config};
    }
}

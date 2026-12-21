package dev.lumina;

import dev.lumina.client.ClientHandler;
import dev.lumina.config.LuminaConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Lumina - a lightweight client side utility mod.
 *
 * <p>Everything the mod does happens on the client, the mod is therefore declared
 * as {@link Dist#CLIENT} only and will not be loaded on a dedicated server.</p>
 */
@Mod(value = Lumina.MOD_ID, dist = Dist.CLIENT)
public final class Lumina {

    public static final String MOD_ID = "lumina";

    public Lumina(IEventBus modBus) {
        LuminaConfig.load();

        // Mod bus: key bindings and tooltip component factories
        modBus.addListener(ClientHandler::onRegisterKeyMappings);
        modBus.addListener(ClientHandler::onRegisterTooltipComponentFactories);

        // Game bus: per tick logic, FOV (zoom) and HUD rendering
        NeoForge.EVENT_BUS.addListener(ClientHandler::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientHandler::onComputeFovModifier);
        NeoForge.EVENT_BUS.addListener(ClientHandler::onRenderGuiPost);
        NeoForge.EVENT_BUS.addListener(ClientHandler::onItemTooltip);
    }
}

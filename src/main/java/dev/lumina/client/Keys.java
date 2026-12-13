package dev.lumina.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lumina.Lumina;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * All key bindings of the mod. They are created inside
 * {@link RegisterKeyMappingsEvent} so that the game is fully initialised.
 */
public final class Keys {

    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(Lumina.MOD_ID, "main"));

    public static KeyMapping hud;
    public static KeyMapping fullbright;
    public static KeyMapping zoom;
    public static KeyMapping copyCoords;
    public static KeyMapping config;

    private Keys() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);

        hud = add(event, "hud", GLFW.GLFW_KEY_H);
        fullbright = add(event, "fullbright", GLFW.GLFW_KEY_G);
        zoom = add(event, "zoom", GLFW.GLFW_KEY_C);
        copyCoords = add(event, "copy_coords", GLFW.GLFW_KEY_J);
        config = add(event, "config", GLFW.GLFW_KEY_K);
    }

    private static KeyMapping add(RegisterKeyMappingsEvent event, String name, int keyCode) {
        KeyMapping mapping = new KeyMapping(
                "key.lumina." + name,
                KeyConflictContext.UNIVERSAL,
                InputConstants.Type.KEYSYM,
                keyCode,
                CATEGORY);
        event.register(mapping);
        return mapping;
    }
}

package dev.lumina.mixin;

import dev.lumina.client.Fullbright;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Replaces the brightness option used by the light map with a fake one that
 * always reports maximum brightness. The vanilla option itself is clamped to
 * {@code [0, 1]} and can therefore not be abused for a fullbright effect.
 */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {

    @Redirect(
            method = "updateLightTexture",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Options;gamma()Lnet/minecraft/client/OptionInstance;"))
    private OptionInstance<Double> lumina$overrideGamma(Options options) {
        return Fullbright.isEnabled() ? Fullbright.BRIGHT : options.gamma();
    }
}

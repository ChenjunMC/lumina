package dev.lumina.client;

import com.mojang.serialization.Codec;
import dev.lumina.config.LuminaConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.network.chat.Component;

import java.util.Optional;

/**
 * Fullbright.
 *
 * <p>The vanilla brightness option is clamped to {@code [0, 1]}, so instead of
 * writing the option the light map is fed a custom {@link OptionInstance} that
 * always reports a high gamma value. See {@code LightTextureMixin}.</p>
 */
public final class Fullbright {

    /** Fake option whose value is always "maximum brightness". */
    public static final OptionInstance<Double> BRIGHT = new OptionInstance<>(
            "lumina.option.fullbright",
            OptionInstance.noTooltip(),
            (caption, value) -> caption,
            new OptionInstance.ValueSet<Double>() {
                @Override
                public Optional<Double> validateValue(Double value) {
                    return Optional.of(value);
                }

                @Override
                public Codec<Double> codec() {
                    return Codec.DOUBLE;
                }
            },
            15.0D,
            value -> {
            });

    private Fullbright() {
    }

    public static boolean isEnabled() {
        return LuminaConfig.get().fullbright;
    }

    public static void toggle() {
        LuminaConfig.Data config = LuminaConfig.get();
        config.fullbright = !config.fullbright;
        LuminaConfig.save();
    }

    public static Component status() {
        return Component.translatable(isEnabled() ? "lumina.state.on" : "lumina.state.off");
    }
}

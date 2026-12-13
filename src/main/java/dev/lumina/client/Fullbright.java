package dev.lumina.client;

import com.mojang.serialization.Codec;
import dev.lumina.config.LuminaConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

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
            new BrightnessValues(),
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

    /** Value set that accepts any double, used to smuggle gamma &gt; 1 into the light map. */
    private static final class BrightnessValues implements OptionInstance.ValueSet<Double> {

        @Override
        public Function<OptionInstance<Double>, AbstractWidget> createButton(OptionInstance.TooltipSupplier<Double> tooltip,
                                                                             Options options,
                                                                             int x,
                                                                             int y,
                                                                             int width,
                                                                             Consumer<Double> onValueUpdate) {
            // Never shown in a screen, the vanilla brightness slider stays untouched.
            return instance -> null;
        }

        @Override
        public Optional<Double> validateValue(Double value) {
            return Optional.of(value);
        }

        @Override
        public Codec<Double> codec() {
            return Codec.DOUBLE;
        }
    }
}

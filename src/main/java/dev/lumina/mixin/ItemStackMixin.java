package dev.lumina.mixin;

import dev.lumina.client.shulker.ShulkerPreviewTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Attaches the shulker preview grid to shulker box item stacks so vanilla's
 * tooltip renderer lays it out together with the normal item tooltip.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void lumina$shulkerPreview(CallbackInfoReturnable<Optional<TooltipComponent>> callback) {
        ItemStack stack = (ItemStack) (Object) this;
        ShulkerPreviewTooltip.of(stack).ifPresent(preview -> callback.setReturnValue(Optional.of(preview)));
    }
}

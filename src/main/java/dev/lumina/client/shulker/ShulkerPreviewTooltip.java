package dev.lumina.client.shulker;

import dev.lumina.config.LuminaConfig;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data attached to a shulker box item stack while its tooltip is built.
 * Rendering is handled by {@link ClientShulkerPreviewTooltip}.
 */
public record ShulkerPreviewTooltip(List<ItemStack> items, boolean empty) implements TooltipComponent {

    public static final int COLUMNS = 9;
    public static final int ROWS = 3;
    public static final int SLOT_COUNT = COLUMNS * ROWS;

    public static Optional<TooltipComponent> of(ItemStack stack) {
        if (!LuminaConfig.get().shulkerPreview || !isShulkerBox(stack)) {
            return Optional.empty();
        }

        List<ItemStack> items = new ArrayList<>(SLOT_COUNT);
        boolean hasItems = false;
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null) {
            NonNullList<ItemStack> slots = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
            contents.copyInto(slots);
            for (ItemStack slot : slots) {
                if (!slot.isEmpty()) {
                    hasItems = true;
                }
                items.add(slot.copy());
            }
        } else {
            for (int i = 0; i < SLOT_COUNT; i++) {
                items.add(ItemStack.EMPTY);
            }
        }

        return Optional.of(new ShulkerPreviewTooltip(List.copyOf(items), !hasItems));
    }

    public static boolean isShulkerBox(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(ItemTags.SHULKER_BOXES);
    }

    /**
     * Replaces vanilla's "contains: item x count" text lines with the visual grid.
     */
    public static void stripVanillaLines(List<Component> lines) {
        if (!LuminaConfig.get().shulkerPreview) {
            return;
        }
        lines.removeIf(component -> {
            if (component.getContents() instanceof TranslatableContents contents) {
                String key = contents.getKey();
                return "item.container.item_count".equals(key) || "item.container.more_items".equals(key);
            }
            return false;
        });
    }
}

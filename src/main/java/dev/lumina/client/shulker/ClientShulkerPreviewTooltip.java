package dev.lumina.client.shulker;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Draws the 3x9 shulker box preview grid inside the vanilla item tooltip.
 */
public final class ClientShulkerPreviewTooltip implements ClientTooltipComponent {

    private static final int SLOT_SIZE = 18;
    private static final int PADDING = 3;
    private static final int GRID_WIDTH = ShulkerPreviewTooltip.COLUMNS * SLOT_SIZE;
    private static final int GRID_HEIGHT = ShulkerPreviewTooltip.ROWS * SLOT_SIZE;
    private static final int EMPTY_HEIGHT = 18;

    private static final int PANEL_COLOR = 0xFF0E1626;
    private static final int SLOT_BORDER_COLOR = 0xFF2F405C;
    private static final int SLOT_COLOR = 0xFF080D17;
    private static final int EMPTY_TEXT_COLOR = 0xFF94A3B8;

    private final ShulkerPreviewTooltip preview;

    public ClientShulkerPreviewTooltip(ShulkerPreviewTooltip preview) {
        this.preview = preview;
    }

    @Override
    public int getWidth(Font font) {
        return GRID_WIDTH + PADDING * 2;
    }

    @Override
    public int getHeight(Font font) {
        return (this.preview.empty() ? EMPTY_HEIGHT : GRID_HEIGHT) + PADDING * 2;
    }

    @Override
    public void renderImage(Font font, int x, int y, int width, int height, GuiGraphics graphics) {
        int panelWidth = getWidth(font);
        int panelHeight = getHeight(font);
        int left = x + Math.max(0, (width - panelWidth) / 2);
        int top = y;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, PANEL_COLOR);

        if (this.preview.empty()) {
            graphics.drawCenteredString(font, Component.translatable("lumina.shulker.empty"),
                    left + panelWidth / 2, top + (panelHeight - font.lineHeight) / 2, EMPTY_TEXT_COLOR);
            return;
        }

        for (int index = 0; index < ShulkerPreviewTooltip.SLOT_COUNT; index++) {
            int column = index % ShulkerPreviewTooltip.COLUMNS;
            int row = index / ShulkerPreviewTooltip.COLUMNS;
            int slotX = left + PADDING + column * SLOT_SIZE;
            int slotY = top + PADDING + row * SLOT_SIZE;

            graphics.fill(slotX, slotY, slotX + SLOT_SIZE, slotY + SLOT_SIZE, SLOT_BORDER_COLOR);
            graphics.fill(slotX + 1, slotY + 1, slotX + SLOT_SIZE - 1, slotY + SLOT_SIZE - 1, SLOT_COLOR);

            ItemStack stack = this.preview.items().get(index);
            if (!stack.isEmpty()) {
                int itemX = slotX + 1;
                int itemY = slotY + 1;
                graphics.renderItem(stack, itemX, itemY);
                graphics.renderItemDecorations(font, stack, itemX, itemY);
            }
        }
    }
}

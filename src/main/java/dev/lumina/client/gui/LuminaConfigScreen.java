package dev.lumina.client.gui;

import dev.lumina.client.ClientHandler;
import dev.lumina.config.LuminaConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Small hand written settings screen. Everything is a button, no custom widgets,
 * which keeps the screen usable at any GUI scale.
 */
public class LuminaConfigScreen extends Screen {

    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 252;
    private static final int MARGIN = 4;
    private static final int GAP = 4;
    private static final int ROW = 22;
    private static final int BUTTON_HEIGHT = 20;

    private static final double[] ZOOM_STEPS = {2.0D, 3.0D, 4.0D, 5.0D, 6.0D, 8.0D, 10.0D};

    private final Screen parent;
    private int panelX;
    private int panelY;
    private int columnWidth;

    public LuminaConfigScreen(@Nullable Screen parent) {
        super(Component.translatable("lumina.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        LuminaConfig.Data config = LuminaConfig.get();

        this.panelX = (this.width - PANEL_WIDTH) / 2;
        this.panelY = (this.height - PANEL_HEIGHT) / 2;
        this.columnWidth = (PANEL_WIDTH - MARGIN * 2 - GAP) / 2;

        int left = this.panelX + MARGIN;
        int right = left + this.columnWidth + GAP;
        int top = this.panelY + 24;

        // Column 1
        addToggle(left, top, "lumina.config.hud", () -> config.hudEnabled, value -> config.hudEnabled = value);
        addToggle(left, top + ROW, "lumina.config.background", () -> config.hudBackground, value -> config.hudBackground = value);
        addToggle(left, top + ROW * 2, "lumina.config.coords", () -> config.showCoords, value -> config.showCoords = value);
        addToggle(left, top + ROW * 3, "lumina.config.facing", () -> config.showDirection, value -> config.showDirection = value);
        addToggle(left, top + ROW * 4, "lumina.config.biome", () -> config.showBiome, value -> config.showBiome = value);
        addToggle(left, top + ROW * 5, "lumina.config.dimension", () -> config.showDimension, value -> config.showDimension = value);
        addToggle(left, top + ROW * 6, "lumina.config.shulker_preview", () -> config.shulkerPreview, value -> config.shulkerPreview = value);

        // Column 2
        addToggle(right, top, "lumina.config.fps", () -> config.showFps, value -> config.showFps = value);
        addToggle(right, top + ROW, "lumina.config.ping", () -> config.showPing, value -> config.showPing = value);
        addToggle(right, top + ROW * 2, "lumina.config.light", () -> config.showLight, value -> config.showLight = value);
        addToggle(right, top + ROW * 3, "lumina.config.fullbright", () -> config.fullbright, value -> config.fullbright = value);
        addToggle(right, top + ROW * 4, "lumina.config.smooth_zoom", () -> config.smoothZoom, value -> config.smoothZoom = value);
        addToggle(right, top + ROW * 5, "lumina.config.auto_sprint", () -> config.autoSprint, value -> config.autoSprint = value);

        int footerY = top + ROW * 7 + GAP;
        int footerWidth = PANEL_WIDTH - MARGIN * 2;

        this.addRenderableWidget(Button.builder(zoomLabel(config), button -> {
            config.zoomFactor = nextZoom(config.zoomFactor);
            LuminaConfig.save();
            button.setMessage(zoomLabel(config));
        }).bounds(left, footerY, footerWidth, BUTTON_HEIGHT).build());

        this.addRenderableWidget(Button.builder(cornerLabel(config), button -> {
            config.hudCorner = config.hudCorner.next();
            LuminaConfig.save();
            button.setMessage(cornerLabel(config));
        }).bounds(left, footerY + ROW, footerWidth, BUTTON_HEIGHT).build());

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(left, footerY + ROW * 2, footerWidth, BUTTON_HEIGHT).build());
    }

    private void addToggle(int x, int y, String key, BooleanSupplier getter, Consumer<Boolean> setter) {
        this.addRenderableWidget(Button.builder(ClientHandler.toggleLabel(key, getter.getAsBoolean()), button -> {
            boolean value = !getter.getAsBoolean();
            setter.accept(value);
            LuminaConfig.save();
            button.setMessage(ClientHandler.toggleLabel(key, value));
        }).bounds(x, y, this.columnWidth, BUTTON_HEIGHT).build());
    }

    private static Component zoomLabel(LuminaConfig.Data config) {
        return Component.translatable("lumina.config.zoom", String.format(Locale.ROOT, "%.1fx", config.zoomFactor));
    }

    private static Component cornerLabel(LuminaConfig.Data config) {
        return Component.translatable("lumina.config.corner",
                Component.translatable("lumina.corner." + config.hudCorner.name().toLowerCase(Locale.ROOT)));
    }

    private static double nextZoom(double current) {
        for (double step : ZOOM_STEPS) {
            if (step > current + 1.0E-3D) {
                return step;
            }
        }
        return ZOOM_STEPS[0];
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.panelX;
        int y = this.panelY;
        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, 0xD8101522);
        graphics.fill(x, y, x + 2, y + PANEL_HEIGHT, 0xFF6FB7FF);
        graphics.fill(x + 2, y, x + PANEL_WIDTH, y + 1, 0x33FFFFFF);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.panelX + PANEL_WIDTH / 2, this.panelY + 7, 0xFFFFFFFF);
        graphics.drawString(this.font, "v1.1.0", this.panelX + PANEL_WIDTH - 26, this.panelY + 7, 0xFF64748B, false);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}

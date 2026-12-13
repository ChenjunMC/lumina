package dev.lumina.client.hud;

import dev.lumina.config.LuminaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The info panel drawn in the corner of the screen.
 */
public final class HudRenderer {

    private static final int LABEL_COLOR = 0xFF94A3B8;
    private static final int VALUE_COLOR = 0xFFF1F5F9;
    private static final int ACCENT_COLOR = 0xFF6FB7FF;
    private static final int BACKGROUND_COLOR = 0xB4101522;

    private static final int PADDING = 5;
    private static final int ACCENT_WIDTH = 2;
    private static final int LINE_HEIGHT = 10;
    private static final int LABEL_GAP = 6;
    private static final int MARGIN = 4;

    private HudRenderer() {
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LuminaConfig.Data config = LuminaConfig.get();
        LocalPlayer player = minecraft.player;

        if (!config.hudEnabled || player == null || minecraft.level == null || minecraft.options.hideGui) {
            return;
        }

        List<Line> lines = buildLines(minecraft, player, config);
        if (lines.isEmpty()) {
            return;
        }

        var font = minecraft.font;
        int labelWidth = 0;
        int valueWidth = 0;
        for (Line line : lines) {
            labelWidth = Math.max(labelWidth, font.width(line.label()));
            valueWidth = Math.max(valueWidth, font.width(line.value()));
        }

        int width = PADDING * 2 + ACCENT_WIDTH + labelWidth + LABEL_GAP + valueWidth;
        int height = PADDING * 2 + lines.size() * LINE_HEIGHT;

        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();

        int x;
        int y;
        switch (config.hudCorner) {
            case TOP_RIGHT -> {
                x = screenWidth - MARGIN - width;
                y = MARGIN;
            }
            case BOTTOM_LEFT -> {
                x = MARGIN;
                y = screenHeight - MARGIN - height;
            }
            case BOTTOM_RIGHT -> {
                x = screenWidth - MARGIN - width;
                y = screenHeight - MARGIN - height;
            }
            default -> {
                x = MARGIN;
                y = MARGIN;
            }
        }

        if (config.hudBackground) {
            graphics.fill(x, y, x + width, y + height, BACKGROUND_COLOR);
        }
        graphics.fill(x, y, x + ACCENT_WIDTH, y + height, ACCENT_COLOR);

        int textX = x + PADDING + ACCENT_WIDTH;
        int textY = y + PADDING;
        for (Line line : lines) {
            graphics.drawString(font, line.label(), textX, textY, LABEL_COLOR, true);
            graphics.drawString(font, line.value(), textX + labelWidth + LABEL_GAP, textY, VALUE_COLOR, true);
            textY += LINE_HEIGHT;
        }
    }

    private static List<Line> buildLines(Minecraft minecraft, LocalPlayer player, LuminaConfig.Data config) {
        List<Line> lines = new ArrayList<>(8);

        if (config.showCoords) {
            lines.add(new Line(label("xyz"), String.format(Locale.ROOT, "%.1f / %.1f / %.1f",
                    player.getX(), player.getY(), player.getZ())));
        }

        if (config.showDirection) {
            Direction direction = Direction.fromYRot(player.getYRot());
            lines.add(new Line(label("facing"), String.format(Locale.ROOT, "%s %d\u00B0",
                    capitalize(direction.getSerializedName()), Math.round(Mth.wrapDegrees(player.getYRot())))));
        }

        if (config.showBiome) {
            String biome = minecraft.level.getBiome(player.blockPosition()).unwrapKey()
                    .map(key -> prettify(key.identifier().getPath()))
                    .orElse("?");
            lines.add(new Line(label("biome"), biome));
        }

        if (config.showDimension && minecraft.level != null) {
            lines.add(new Line(label("dimension"), prettify(minecraft.level.dimension().identifier().getPath())));
        }

        if (config.showFps) {
            lines.add(new Line(label("fps"), Integer.toString(minecraft.getFps())));
        }

        if (config.showPing) {
            int ping = 0;
            if (minecraft.getConnection() != null) {
                PlayerInfo info = minecraft.getConnection().getPlayerInfo(player.getUUID());
                if (info != null) {
                    ping = info.getLatency();
                }
            }
            lines.add(new Line(label("ping"), ping + " ms"));
        }

        if (config.showDayCount && minecraft.level != null) {
            long dayTime = minecraft.level.getDayTime();
            long day = dayTime / 24000L + 1L;
            int timeOfDay = (int) (dayTime % 24000L);
            int hours = (timeOfDay / 1000 + 6) % 24;
            int minutes = (int) ((timeOfDay % 1000) * 60.0D / 1000.0D);
            lines.add(new Line(label("day"), String.format(Locale.ROOT, "%d  %02d:%02d", day, hours, minutes)));
        }

        if (config.showLight && minecraft.level != null) {
            lines.add(new Line(label("light"),
                    Integer.toString(minecraft.level.getMaxLocalRawBrightness(player.blockPosition()))));
        }

        if (config.showSpeed) {
            double speed = player.getDeltaMovement().horizontalDistance() * 20.0D;
            lines.add(new Line(label("speed"), String.format(Locale.ROOT, "%.2f b/s", speed)));
        }

        return lines;
    }

    private static Component label(String key) {
        return Component.translatable("lumina.hud." + key);
    }

    private static String capitalize(String value) {
        if (value.isEmpty()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private static String prettify(String path) {
        String[] parts = path.split("_");
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                builder.append(' ');
            }
            builder.append(capitalize(parts[i]));
        }
        return builder.toString();
    }

    private record Line(Component label, String value) {
    }
}

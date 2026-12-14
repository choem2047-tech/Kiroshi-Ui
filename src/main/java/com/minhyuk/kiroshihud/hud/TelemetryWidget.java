package com.minhyuk.kiroshihud.hud;

import com.minhyuk.kiroshihud.config.KiroshiConfig;
import com.minhyuk.kiroshihud.render.KiroshiPalette;
import com.minhyuk.kiroshihud.render.KiroshiRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Top-Right Cyberpunk 2077 Night City Telemetry & Clock Module:
 * - 24h In-game clock via Minecraft 26.4 OverworldClockTime
 * - Dimension & Threat Level indicator
 * - Kiroshi GPS XYZ Coordinates
 */
public class TelemetryWidget {
    public void render(GuiGraphicsExtractor g, Minecraft mc, LocalPlayer player, int screenWidth) {
        Font font = mc.font;
        Level level = player.level();

        int boxW = 142;
        int boxH = 38;
        int x = screenWidth - boxW - 12;
        int y = 10;

        KiroshiRenderer.fillChamfered(g, x, y, boxW, boxH, 0, 7, 7, 0, KiroshiPalette.PANEL_BG);
        KiroshiRenderer.drawChamferedOutline(g, x, y, boxW, boxH, 0, 7, 7, 0, KiroshiPalette.BORDER_SUBTLE);
        if (KiroshiConfig.get().enableScanlines) {
            KiroshiRenderer.drawScanlines(g, x + 2, y + 2, boxW - 4, boxH - 4);
        }

        g.fill(x + boxW - 2, y + 7, x + boxW, y + boxH, KiroshiPalette.CORAL_RED);

        long dayTime = (level.getOverworldClockTime() + 6000L) % 24000L;
        if (dayTime < 0L) dayTime += 24000L;
        int hours = (int) (dayTime / 1000L);
        int minutes = (int) ((dayTime % 1000L) * 60L / 1000L);
        String clockStr = String.format("%02d:%02d", hours, minutes);

        ResourceKey<Level> dim = level.dimension();
        String threatTag;
        int threatColor;
        if (dim == Level.NETHER) {
            threatTag = "NETHER // HIGH";
            threatColor = KiroshiPalette.CORAL_RED;
        } else if (dim == Level.END) {
            threatTag = "END // CRITICAL";
            threatColor = KiroshiPalette.ACID_YELLOW;
        } else {
            boolean night = hours >= 19 || hours < 5;
            threatTag = night ? "CITY // HOSTILE" : "CITY // SAFE";
            threatColor = night ? KiroshiPalette.CORAL_RED : KiroshiPalette.KIROSHI_CYAN;
        }

        g.text(font, threatTag, x + 7, y + 5, threatColor, false);
        int cw = font.width(clockStr);
        g.text(font, clockStr, x + boxW - cw - 7, y + 5, KiroshiPalette.TEXT_WHITE, true);

        g.fill(x + 6, y + 16, x + boxW - 6, y + 17, KiroshiPalette.BORDER_RED);

        String coords = String.format("X:%d  Y:%d  Z:%d",
                (int) Math.floor(player.getX()),
                (int) Math.floor(player.getY()),
                (int) Math.floor(player.getZ()));
        g.text(font, "// GPS.LOC", x + 7, y + 19, KiroshiPalette.TEXT_MUTED, false);
        g.text(font, coords, x + 7, y + 28, KiroshiPalette.KIROSHI_CYAN, false);
    }
}

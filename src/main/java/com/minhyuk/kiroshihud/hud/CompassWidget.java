package com.minhyuk.kiroshihud.hud;

import com.minhyuk.kiroshihud.render.KiroshiMotionController;
import com.minhyuk.kiroshihud.render.KiroshiPalette;
import com.minhyuk.kiroshihud.render.KiroshiRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

/**
 * Top-Center Cyberpunk 2077 Kiroshi Directional Compass Ribbon.
 */
public class CompassWidget {
    private static final String[] CARDINALS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    public void render(GuiGraphicsExtractor g, Minecraft mc, LocalPlayer player, int screenWidth) {
        Font font = mc.font;
        int centerX = screenWidth / 2;
        int topY = 8;
        int ribbonW = 196;
        int ribbonH = 16;
        int leftX = centerX - ribbonW / 2;

        KiroshiRenderer.fillChamfered(g, leftX, topY, ribbonW, ribbonH, 4, 4, 4, 4, 0x880E090C);
        KiroshiRenderer.drawCornerBrackets(g, leftX, topY, ribbonW, ribbonH, 5, KiroshiPalette.CORAL_RED_DIM);

        float yaw = KiroshiMotionController.wrapDegrees(player.getYRot());
        if (yaw < 0) yaw += 360.0f;

        float pixelsPerDegree = 1.65f;
        float visibleHalfDeg = (ribbonW / 2.0f - 8.0f) / pixelsPerDegree;

        int startDeg = (int) Math.floor((yaw - visibleHalfDeg) / 15.0f) * 15;
        int endDeg = (int) Math.ceil((yaw + visibleHalfDeg) / 15.0f) * 15;

        for (int deg = startDeg; deg <= endDeg; deg += 15) {
            float diff = deg - yaw;
            int tickX = centerX + Math.round(diff * pixelsPerDegree);
            if (tickX < leftX + 6 || tickX > leftX + ribbonW - 6) continue;

            int normDeg = ((deg % 360) + 360) % 360;
            if (normDeg % 45 == 0) {
                int idx = (normDeg / 45) % 8;
                String label = CARDINALS[idx];
                boolean isNorth = "N".equals(label);
                int color = isNorth ? KiroshiPalette.CORAL_RED : KiroshiPalette.KIROSHI_CYAN;
                int lw = font.width(label);
                g.text(font, label, tickX - lw / 2, topY + 4, color, false);
            } else {
                g.fill(tickX, topY + 6, tickX + 1, topY + 11, KiroshiPalette.TEXT_MUTED);
            }
        }

        g.fill(centerX, topY, centerX + 1, topY + 3, KiroshiPalette.ACID_YELLOW);
        int displayDeg = Math.round(yaw) % 360;
        String degText = String.format("%03d°", displayDeg);
        int dw = font.width(degText);
        g.text(font, degText, centerX - dw / 2, topY + ribbonH + 2, KiroshiPalette.KIROSHI_CYAN_DIM, false);
    }
}

package com.minhyuk.kiroshihud.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Pixel-crisp geometric primitive drawer for Minecraft 26.4 GuiGraphicsExtractor.
 * Renders 45-degree chamfered panels, diagonal-slanted bars, corner L-brackets,
 * segmented gauges, and subtle Kiroshi scanlines.
 */
public final class KiroshiRenderer {
    private KiroshiRenderer() {}

    public static void fillChamfered(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                     int cutTL, int cutTR, int cutBL, int cutBR, int color) {
        if (w <= 0 || h <= 0) return;
        for (int dy = 0; dy < h; dy++) {
            int leftInset = 0;
            int rightInset = 0;

            if (dy < cutTL) {
                leftInset = Math.max(leftInset, cutTL - dy);
            }
            if (dy >= h - cutBL) {
                leftInset = Math.max(leftInset, dy - (h - cutBL) + 1);
            }
            if (dy < cutTR) {
                rightInset = Math.max(rightInset, cutTR - dy);
            }
            if (dy >= h - cutBR) {
                rightInset = Math.max(rightInset, dy - (h - cutBR) + 1);
            }

            int x1 = x + leftInset;
            int x2 = x + w - rightInset;
            if (x2 > x1) {
                g.fill(x1, y + dy, x2, y + dy + 1, color);
            }
        }
    }

    public static void drawChamferedOutline(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                            int cutTL, int cutTR, int cutBL, int cutBR, int color) {
        if (w <= 1 || h <= 1) return;
        g.fill(x + cutTL, y, x + w - cutTR, y + 1, color);
        g.fill(x + cutBL, y + h - 1, x + w - cutBR, y + h, color);

        g.fill(x, y + cutTL, x + 1, y + h - cutBL, color);
        g.fill(x + w - 1, y + cutTR, x + w, y + h - cutBR, color);

        for (int i = 0; i < cutTL; i++) {
            g.fill(x + cutTL - i, y + i, x + cutTL - i + 1, y + i + 1, color);
        }
        for (int i = 0; i < cutTR; i++) {
            g.fill(x + w - cutTR + i - 1, y + i, x + w - cutTR + i, y + i + 1, color);
        }
        for (int i = 0; i < cutBL; i++) {
            g.fill(x + i, y + h - cutBL + i, x + i + 1, y + h - cutBL + i + 1, color);
        }
        for (int i = 0; i < cutBR; i++) {
            g.fill(x + w - i - 1, y + h - cutBR + i, x + w - i, y + h - cutBR + i + 1, color);
        }
    }

    public static void fillSlantedBar(GuiGraphicsExtractor g, int x, int y, int w, int h, int slant, int color) {
        if (w <= 0 || h <= 0) return;
        for (int dy = 0; dy < h; dy++) {
            float t = (h <= 1) ? 0f : (float) dy / (float) (h - 1);
            int offset = Math.round(slant * (1.0f - t));
            g.fill(x + offset, y + dy, x + offset + w, y + dy + 1, color);
        }
    }

    public static void drawSlantedGauge(GuiGraphicsExtractor g, int x, int y, int w, int h, int slant,
                                        float fillRatio, int segments,
                                        int bgColor, int trailColor, float trailRatio,
                                        int fillColor, int borderColor, boolean scanlines) {
        fillRatio = Math.clamp(fillRatio, 0f, 1f);
        trailRatio = Math.clamp(trailRatio, fillRatio, 1f);

        fillSlantedBar(g, x, y, w, h, slant, bgColor);

        int trailW = Math.round(w * trailRatio);
        if (trailW > 0) {
            fillSlantedBar(g, x, y, trailW, h, slant, trailColor);
        }

        int fillW = Math.round(w * fillRatio);
        if (fillW > 0) {
            fillSlantedBar(g, x, y, fillW, h, slant, fillColor);
        }

        if (segments > 1) {
            for (int s = 1; s < segments; s++) {
                int segX = x + (w * s) / segments;
                for (int dy = 0; dy < h; dy++) {
                    float t = (h <= 1) ? 0f : (float) dy / (float) (h - 1);
                    int offset = Math.round(slant * (1.0f - t));
                    g.fill(segX + offset, y + dy, segX + offset + 1, y + dy + 1, KiroshiPalette.PANEL_BG_DARK);
                }
            }
        }

        if (scanlines && h >= 4) {
            for (int dy = 1; dy < h; dy += 2) {
                float t = (float) dy / (float) (h - 1);
                int offset = Math.round(slant * (1.0f - t));
                g.fill(x + offset, y + dy, x + offset + w, y + dy + 1, KiroshiPalette.SCANLINE_DARK);
            }
        }

        g.fill(x + slant, y, x + slant + w, y + 1, borderColor);
        g.fill(x, y + h - 1, x + w, y + h, KiroshiPalette.withAlpha(borderColor, 0.55f));
    }

    public static void drawCornerBrackets(GuiGraphicsExtractor g, int x, int y, int w, int h, int len, int color) {
        g.fill(x, y, x + len, y + 1, color);
        g.fill(x, y, x + 1, y + len, color);

        g.fill(x + w - len, y, x + w, y + 1, color);
        g.fill(x + w - 1, y, x + w, y + len, color);

        g.fill(x, y + h - 1, x + len, y + h, color);
        g.fill(x, y + h - len, x + 1, y + h, color);

        g.fill(x + w - len, y + h - 1, x + w, y + h, color);
        g.fill(x + w - 1, y + h - len, x + w, y + h, color);
    }

    public static void drawScanlines(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        for (int dy = 0; dy < h; dy += 2) {
            g.fill(x, y + dy, x + w, y + dy + 1, KiroshiPalette.SCANLINE_DARK);
        }
    }
}

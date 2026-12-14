package com.minhyuk.kiroshihud.hud;

import com.minhyuk.kiroshihud.render.KiroshiPalette;
import com.minhyuk.kiroshihud.render.KiroshiRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Bottom-Center Cyberpunk 2077 Kiroshi Quickslot Hotbar:
 * - 9 chamfered dark crimson-slate cells with slot index tags (1..9)
 * - Selected slot elevates slightly with Acid-Yellow brackets & Coral-Red underline
 * - Crisp durability bars & stack counts
 */
public class CyberdeckHotbarWidget {
    public void render(GuiGraphicsExtractor g, Minecraft mc, LocalPlayer player, int screenWidth, int screenHeight) {
        Font font = mc.font;
        int slotSize = 22;
        int gap = 3;
        int totalW = slotSize * 9 + gap * 8;
        int startX = (screenWidth - totalW) / 2;
        int baseY = screenHeight - slotSize - 10;

        int selected = player.getInventory().getSelectedSlot();

        for (int i = 0; i < 9; i++) {
            boolean isSelected = (i == selected);
            int sx = startX + i * (slotSize + gap);
            int sy = isSelected ? baseY - 3 : baseY;

            int bg = isSelected ? KiroshiPalette.PANEL_BG_RED_TINT : KiroshiPalette.PANEL_BG;
            int border = isSelected ? KiroshiPalette.ACID_YELLOW : KiroshiPalette.BORDER_SUBTLE;

            KiroshiRenderer.fillChamfered(g, sx, sy, slotSize, slotSize, 4, 0, 0, 4, bg);
            KiroshiRenderer.drawChamferedOutline(g, sx, sy, slotSize, slotSize, 4, 0, 0, 4, border);

            if (isSelected) {
                g.fill(sx + 4, sy - 2, sx + slotSize - 2, sy - 1, KiroshiPalette.ACID_YELLOW);
                g.fill(sx + 1, sy + slotSize - 2, sx + slotSize - 4, sy + slotSize, KiroshiPalette.CORAL_RED);
            }

            g.pose().pushMatrix();
            g.pose().translate(sx + 2, sy + 2);
            g.pose().scale(0.65f, 0.65f);
            g.text(font, String.valueOf(i + 1), 0, 0,
                    isSelected ? KiroshiPalette.ACID_YELLOW : KiroshiPalette.TEXT_MUTED, false);
            g.pose().popMatrix();

            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty()) {
                g.item(stack, sx + 3, sy + 3);

                if (stack.getCount() > 1) {
                    String cnt = String.valueOf(stack.getCount());
                    int cw = font.width(cnt);
                    g.text(font, cnt, sx + slotSize - cw - 2, sy + slotSize - 9, KiroshiPalette.TEXT_WHITE, true);
                }

                if (stack.isDamageableItem() && stack.isDamaged()) {
                    float ratio = Math.clamp(1.0f - (float) stack.getDamageValue() / Math.max(1f, stack.getMaxDamage()), 0f, 1f);
                    int barMaxW = slotSize - 6;
                    int barFillW = Math.max(1, Math.round(barMaxW * ratio));
                    int barColor = ratio <= 0.20f ? KiroshiPalette.CORAL_RED
                            : (ratio <= 0.45f ? KiroshiPalette.ACID_YELLOW : KiroshiPalette.KIROSHI_CYAN);
                    g.fill(sx + 3, sy + slotSize - 3, sx + 3 + barMaxW, sy + slotSize - 2, KiroshiPalette.PANEL_BG_DARK);
                    g.fill(sx + 3, sy + slotSize - 3, sx + 3 + barFillW, sy + slotSize - 2, barColor);
                }
            }
        }
    }
}

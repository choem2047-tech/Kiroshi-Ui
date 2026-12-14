package com.minhyuk.kiroshihud.hud;

import com.minhyuk.kiroshihud.config.KiroshiConfig;
import com.minhyuk.kiroshihud.render.KiroshiPalette;
import com.minhyuk.kiroshihud.render.KiroshiRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;

/**
 * Bottom-Right Cyberpunk 2077 Weapon & Ammo/Durability Telemetry Block:
 * - Large Kiroshi Cyan primary count (Durability remaining, Ammo count, or Stack size)
 * - Secondary slash readout (/ Max Durability or Total Inventory Count)
 * - Weapon/Tool uppercase designation + system tag
 * - Offhand cyberware/shield module
 */
public class WeaponTelemetryWidget {
    public void render(GuiGraphicsExtractor g, Minecraft mc, LocalPlayer player, int screenWidth, int screenHeight, int glitchX) {
        Font font = mc.font;
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        int boxW = 164;
        int boxH = 44;
        int x = screenWidth - boxW - 12;
        int y = screenHeight - boxH - 12;

        KiroshiRenderer.fillChamfered(g, x, y, boxW, boxH, 8, 0, 0, 6, KiroshiPalette.PANEL_BG);
        KiroshiRenderer.drawChamferedOutline(g, x, y, boxW, boxH, 8, 0, 0, 6, KiroshiPalette.BORDER_SUBTLE);
        if (KiroshiConfig.get().enableScanlines) {
            KiroshiRenderer.drawScanlines(g, x + 2, y + 2, boxW - 4, boxH - 4);
        }

        g.fill(x + 4, y + boxH - 2, x + boxW - 6, y + boxH, KiroshiPalette.CORAL_RED);

        if (mainHand.isEmpty()) {
            g.text(font, "// UNARMED_SYS", x + 10, y + 6, KiroshiPalette.TEXT_MUTED, false);
            g.pose().pushMatrix();
            g.pose().translate(x + 10, y + 19);
            g.pose().scale(1.35f, 1.35f);
            g.text(font, "FISTS // READY", 0, 0, KiroshiPalette.KIROSHI_CYAN, false);
            g.pose().popMatrix();
        } else {
            String primaryDigits;
            String secondaryDigits;
            int digitColor = KiroshiPalette.KIROSHI_CYAN;
            String sysType;

            if (mainHand.getItem() instanceof ProjectileWeaponItem) {
                int arrows = countItem(player, Items.ARROW)
                        + countItem(player, Items.SPECTRAL_ARROW)
                        + countItem(player, Items.TIPPED_ARROW);
                primaryDigits = String.format("%03d", arrows);
                secondaryDigits = mainHand.isDamageableItem()
                        ? "/ " + (mainHand.getMaxDamage() - mainHand.getDamageValue())
                        : "/ AMMO";
                if (arrows == 0) digitColor = KiroshiPalette.CORAL_RED;
                else if (arrows <= 12) digitColor = KiroshiPalette.ACID_YELLOW;
                sysType = mainHand.is(Items.CROSSBOW) ? "// TECH_CROSSBOW" : "// SMART_BOW";
            } else if (mainHand.isDamageableItem()) {
                int max = mainHand.getMaxDamage();
                int rem = Math.max(0, max - mainHand.getDamageValue());
                float ratio = (float) rem / Math.max(1f, max);
                primaryDigits = String.format("%03d", rem);
                secondaryDigits = "/ " + max;
                if (ratio <= 0.15f) digitColor = KiroshiPalette.CORAL_RED;
                else if (ratio <= 0.30f) digitColor = KiroshiPalette.ACID_YELLOW;

                boolean isCombatWeapon = mainHand.is(ItemTags.SWORDS)
                        || mainHand.is(ItemTags.AXES)
                        || mainHand.has(DataComponents.WEAPON);
                sysType = isCombatWeapon ? "// MELEE_HARDWARE" : "// GEAR_UNIT";
            } else {
                int count = mainHand.getCount();
                int totalInv = countSameItem(player, mainHand);
                primaryDigits = String.format("%02d", count);
                secondaryDigits = "/ " + totalInv;
                sysType = "// INVENTORY_MAT";
            }

            g.text(font, sysType, x + 10, y + 5, KiroshiPalette.CORAL_RED_BRIGHT, false);

            g.pose().pushMatrix();
            g.pose().translate(x + 10 + glitchX, y + 15);
            g.pose().scale(1.45f, 1.45f);
            g.text(font, primaryDigits, 0, 0, digitColor, true);
            g.pose().popMatrix();

            int pWidth = Math.round(font.width(primaryDigits) * 1.45f);
            g.text(font, secondaryDigits, x + 14 + pWidth, y + 19, KiroshiPalette.TEXT_MUTED, false);

            String itemName = mainHand.getHoverName().getString().toUpperCase();
            if (font.width(itemName) > boxW - 38) {
                itemName = font.plainSubstrByWidth(itemName, boxW - 44) + "..";
            }
            g.text(font, itemName, x + 10, y + 32, KiroshiPalette.TEXT_WHITE, false);

            int iconX = x + boxW - 24;
            int iconY = y + 13;
            KiroshiRenderer.fillChamfered(g, iconX - 3, iconY - 3, 22, 22, 3, 0, 0, 3, KiroshiPalette.PANEL_BG_DARK);
            g.item(mainHand, iconX, iconY);
        }

        if (!offHand.isEmpty()) {
            int offW = 92;
            int offH = 22;
            int offX = screenWidth - offW - 12;
            int offY = y - offH - 4;

            KiroshiRenderer.fillChamfered(g, offX, offY, offW, offH, 4, 0, 0, 4, KiroshiPalette.PANEL_BG_DARK);
            KiroshiRenderer.drawChamferedOutline(g, offX, offY, offW, offH, 4, 0, 0, 4, KiroshiPalette.CORAL_RED_DIM);
            g.item(offHand, offX + 4, offY + 3);

            String offInfo;
            if (offHand.isDamageableItem()) {
                int rem = Math.max(0, offHand.getMaxDamage() - offHand.getDamageValue());
                offInfo = (offHand.is(Items.SHIELD) ? "SHD " : "") + rem;
            } else {
                offInfo = "x" + offHand.getCount();
            }
            g.text(font, "OFF", offX + 24, offY + 3, KiroshiPalette.TEXT_MUTED, false);
            g.text(font, offInfo, offX + 24, offY + 11, KiroshiPalette.ACID_YELLOW, false);
        }
    }

    private int countItem(LocalPlayer player, Item item) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(item)) total += s.getCount();
        }
        return total;
    }

    private int countSameItem(LocalPlayer player, ItemStack target) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, target)) {
                total += s.getCount();
            }
        }
        return total;
    }
}

package com.minhyuk.kiroshihud.hud;

import com.minhyuk.kiroshihud.config.KiroshiConfig;
import com.minhyuk.kiroshihud.render.KiroshiPalette;
import com.minhyuk.kiroshihud.render.KiroshiRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Collection;

/**
 * Top-Left Cyberpunk 2077 Kiroshi Vitals & Stamina Cluster:
 * - Large Coral-Red numerical HP readout
 * - Slanted segmented HP bar with smooth damage trail
 * - Cyan Stamina/Hunger bar, Acid-Yellow Armor bar, Oxygen bar
 * - LVL / Street Cred XP strip
 * - Active Potion Effects styled as Quickhack / Cyberware Status Chips
 */
public class VitalsWidget {
    private float ghostHealthRatio = 1.0f;
    private long lastUpdateNano = System.nanoTime();

    public void render(GuiGraphicsExtractor g, Minecraft mc, LocalPlayer player, int glitchX) {
        Font font = mc.font;
        boolean scanlines = KiroshiConfig.get().enableScanlines;

        long now = System.nanoTime();
        float dt = Math.clamp((now - lastUpdateNano) / 1_000_000_000.0f, 0.001f, 0.05f);
        lastUpdateNano = now;

        float health = Math.max(0f, player.getHealth());
        float maxHealth = Math.max(1f, player.getMaxHealth());
        float absorption = Math.max(0f, player.getAbsorptionAmount());
        float hpRatio = Math.clamp(health / maxHealth, 0f, 1f);
        boolean criticalHp = !player.isCreative() && hpRatio <= 0.30f;

        if (ghostHealthRatio < hpRatio) {
            ghostHealthRatio = hpRatio;
        } else if (ghostHealthRatio > hpRatio) {
            ghostHealthRatio = Math.max(hpRatio, ghostHealthRatio - dt * 0.45f);
        }

        int baseX = 12;
        int baseY = 10;

        int panelW = 192;
        int panelH = 44;
        KiroshiRenderer.fillChamfered(g, baseX - 4, baseY - 3, panelW, panelH, 6, 0, 0, 8, KiroshiPalette.PANEL_BG);
        KiroshiRenderer.drawChamferedOutline(g, baseX - 4, baseY - 3, panelW, panelH, 6, 0, 0, 8,
                criticalHp ? KiroshiPalette.CORAL_RED : KiroshiPalette.BORDER_RED);

        String sysLabel;
        int labelColor;
        if (player.isCreative()) {
            sysLabel = "// KIROSHI.OPTICS // CREATIVE";
            labelColor = KiroshiPalette.ACID_YELLOW;
        } else if (criticalHp) {
            sysLabel = "// BIO_MON :: CRITICAL_DMG";
            labelColor = KiroshiPalette.ACID_YELLOW;
        } else {
            sysLabel = "// KIROSHI.OPTICS // BIO_MON";
            labelColor = KiroshiPalette.KIROSHI_CYAN_DIM;
        }
        g.text(font, sysLabel, baseX + 4, baseY, labelColor, false);

        int displayHp = (int) Math.ceil(health + absorption);
        String hpText = String.format("%02d", displayHp);
        int hpColor = absorption > 0 ? KiroshiPalette.ACID_YELLOW : KiroshiPalette.CORAL_RED;

        g.pose().pushMatrix();
        g.pose().translate(baseX + 3 + glitchX, baseY + 11);
        g.pose().scale(1.55f, 1.55f);
        if (glitchX != 0) {
            g.text(font, hpText, 1, 0, KiroshiPalette.KIROSHI_CYAN, false);
        }
        g.text(font, hpText, 0, 0, hpColor, true);
        g.pose().popMatrix();

        int barX = baseX + 34;
        int barY = baseY + 11;
        int barW = 144;
        int barH = 10;
        int slant = 6;

        KiroshiRenderer.drawSlantedGauge(
                g, barX + glitchX, barY, barW, barH, slant,
                hpRatio, 10,
                KiroshiPalette.CRIMSON_DARK,
                KiroshiPalette.TEXT_WHITE, ghostHealthRatio,
                KiroshiPalette.CORAL_RED,
                KiroshiPalette.CORAL_RED_BRIGHT,
                scanlines
        );

        if (absorption > 0f) {
            float absRatio = Math.clamp(absorption / maxHealth, 0f, 1f);
            int absW = Math.round(barW * absRatio);
            KiroshiRenderer.fillSlantedBar(g, barX, barY, absW, 3, 2, KiroshiPalette.ACID_YELLOW);
        }

        int food = player.getFoodData().getFoodLevel();
        float foodRatio = Math.clamp(food / 20.0f, 0f, 1f);
        int subY = barY + 13;
        KiroshiRenderer.drawSlantedGauge(
                g, barX - 3, subY, 96, 5, 3,
                foodRatio, 10,
                KiroshiPalette.PANEL_BG_DARK,
                KiroshiPalette.KIROSHI_CYAN, foodRatio,
                food <= 6 ? KiroshiPalette.ACID_YELLOW : KiroshiPalette.KIROSHI_CYAN,
                KiroshiPalette.KIROSHI_CYAN_DIM,
                false
        );

        int armor = player.getArmorValue();
        float armorRatio = Math.clamp(armor / 20.0f, 0f, 1f);
        KiroshiRenderer.drawSlantedGauge(
                g, barX + 96, subY, 45, 5, 3,
                armorRatio, 5,
                KiroshiPalette.PANEL_BG_DARK,
                KiroshiPalette.ACID_YELLOW, armorRatio,
                KiroshiPalette.ACID_YELLOW,
                KiroshiPalette.ACID_YELLOW_DIM,
                false
        );

        int expY = subY + 8;
        String lvlTag = "LVL " + player.experienceLevel;
        g.text(font, lvlTag, baseX + 3, expY, KiroshiPalette.ACID_YELLOW, false);

        int xpBarX = barX - 6;
        int xpBarW = 147;
        g.fill(xpBarX, expY + 3, xpBarX + xpBarW, expY + 5, KiroshiPalette.PANEL_BG_DARK);
        int xpFill = Math.round(xpBarW * Math.clamp(player.experienceProgress, 0f, 1f));
        if (xpFill > 0) {
            g.fill(xpBarX, expY + 3, xpBarX + xpFill, expY + 5, KiroshiPalette.KIROSHI_CYAN);
        }

        int nextY = baseY + panelH + 2;
        if (player.isUnderWater() || player.getAirSupply() < player.getMaxAirSupply()) {
            float airRatio = Math.clamp((float) player.getAirSupply() / Math.max(1f, player.getMaxAirSupply()), 0f, 1f);
            KiroshiRenderer.fillChamfered(g, baseX - 4, nextY, 150, 12, 0, 4, 4, 0, KiroshiPalette.PANEL_BG_DARK);
            g.text(font, "O2", baseX + 1, nextY + 2, KiroshiPalette.KIROSHI_CYAN, false);
            KiroshiRenderer.drawSlantedGauge(
                    g, baseX + 18, nextY + 3, 120, 6, 3,
                    airRatio, 10,
                    KiroshiPalette.CRIMSON_DARK,
                    KiroshiPalette.KIROSHI_CYAN, airRatio,
                    airRatio < 0.25f ? KiroshiPalette.CORAL_RED : KiroshiPalette.KIROSHI_CYAN,
                    KiroshiPalette.BORDER_SUBTLE,
                    false
            );
            nextY += 15;
        }

        renderQuickhackChips(g, mc, player, baseX - 4, nextY);
    }

    private void renderQuickhackChips(GuiGraphicsExtractor g, Minecraft mc, LocalPlayer player, int x, int y) {
        Collection<MobEffectInstance> effects = player.getActiveEffects();
        if (effects.isEmpty()) return;

        Font font = mc.font;
        int chipX = x;
        int chipY = y;
        int maxPerRow = 4;
        int idx = 0;

        for (MobEffectInstance inst : effects) {
            if (!inst.showIcon()) continue;

            Holder<MobEffect> holder = inst.getEffect();
            MobEffect effect = holder.value();
            boolean harmful = effect.getCategory() == MobEffectCategory.HARMFUL;
            int accent = harmful ? KiroshiPalette.CORAL_RED : KiroshiPalette.KIROSHI_CYAN;

            int chipW = 44;
            int chipH = 16;

            KiroshiRenderer.fillChamfered(g, chipX, chipY, chipW, chipH, 3, 0, 0, 3, KiroshiPalette.PANEL_BG_DARK);
            g.fill(chipX, chipY + 3, chipX + 2, chipY + chipH, accent);

            int seconds = inst.getDuration() / 20;
            String durText = inst.isInfiniteDuration() ? "INF" : (seconds >= 60 ? (seconds / 60) + "m" : seconds + "s");
            int amp = inst.getAmplifier();
            String label = (amp > 0 ? "I" + (amp + 1) + " " : "") + durText;

            g.text(font, label, chipX + 5, chipY + 4, KiroshiPalette.TEXT_WHITE, false);

            float ratio = inst.isInfiniteDuration() ? 1.0f : Math.clamp(inst.getDuration() / 600.0f, 0.08f, 1.0f);
            g.fill(chipX + 2, chipY + chipH - 1, chipX + 2 + Math.round((chipW - 5) * ratio), chipY + chipH, accent);

            idx++;
            if (idx % maxPerRow == 0) {
                chipX = x;
                chipY += chipH + 3;
            } else {
                chipX += chipW + 3;
            }
        }
    }
}

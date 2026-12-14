package com.minhyuk.kiroshihud.hud;

import com.minhyuk.kiroshihud.render.KiroshiPalette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Center Kiroshi Smart-Link Dynamic Reticle:
 * - Corner tactical brackets that expand with sprint/movement and tighten on target lock
 * - Snaps to Coral-Red when aiming at a living target
 * - Sleek attack cooldown progress bar underneath
 */
public class KiroshiReticleWidget {
    public void render(GuiGraphicsExtractor g, Minecraft mc, LocalPlayer player, int screenWidth, int screenHeight) {
        if (!mc.options.getCameraType().isFirstPerson()) return;

        int cx = screenWidth / 2;
        int cy = screenHeight / 2;

        Entity target = mc.crosshairPickEntity;
        boolean hasLivingTarget = target instanceof LivingEntity living && living.isAlive();

        double horizSpeed = player.getDeltaMovement().horizontalDistance();
        int dynamicSpread = Math.clamp((int) Math.round(horizSpeed * 18.0), 0, 5);
        int radius = hasLivingTarget ? 6 : (8 + dynamicSpread);
        int arm = 4;

        int bracketColor = hasLivingTarget ? KiroshiPalette.CORAL_RED : KiroshiPalette.KIROSHI_CYAN;
        int dotColor = hasLivingTarget ? KiroshiPalette.ACID_YELLOW : KiroshiPalette.TEXT_WHITE;

        g.fill(cx, cy, cx + 1, cy + 1, dotColor);

        g.fill(cx - radius, cy - radius, cx - radius + arm, cy - radius + 1, bracketColor);
        g.fill(cx - radius, cy - radius, cx - radius + 1, cy - radius + arm, bracketColor);

        g.fill(cx + radius - arm + 1, cy - radius, cx + radius + 1, cy - radius + 1, bracketColor);
        g.fill(cx + radius, cy - radius, cx + radius + 1, cy - radius + arm, bracketColor);

        g.fill(cx - radius, cy + radius, cx - radius + arm, cy + radius + 1, bracketColor);
        g.fill(cx - radius, cy + radius - arm + 1, cx - radius + 1, cy + radius + 1, bracketColor);

        g.fill(cx + radius - arm + 1, cy + radius, cx + radius + 1, cy + radius + 1, bracketColor);
        g.fill(cx + radius, cy + radius - arm + 1, cx + radius + 1, cy + radius + 1, bracketColor);

        float attackStrength = player.getAttackStrengthScale(0.0f);
        if (attackStrength < 1.0f) {
            int barW = 18;
            int barX = cx - barW / 2;
            int barY = cy + radius + 4;
            g.fill(barX, barY, barX + barW, barY + 2, KiroshiPalette.PANEL_BG_DARK);
            int fillW = Math.round(barW * attackStrength);
            if (fillW > 0) {
                g.fill(barX, barY, barX + fillW, barY + 2, KiroshiPalette.CORAL_RED);
            }
        } else if (hasLivingTarget) {
            g.fill(cx - radius - 4, cy, cx - radius - 1, cy + 1, KiroshiPalette.CORAL_RED);
            g.fill(cx + radius + 2, cy, cx + radius + 5, cy + 1, KiroshiPalette.CORAL_RED);
        }
    }
}

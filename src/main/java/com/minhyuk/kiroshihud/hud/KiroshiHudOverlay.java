package com.minhyuk.kiroshihud.hud;

import com.minhyuk.kiroshihud.config.KiroshiConfig;
import com.minhyuk.kiroshihud.render.KiroshiMotionController;
import com.minhyuk.kiroshihud.render.KiroshiPalette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;

/**
 * Master orchestrator for the Kiroshi Optics HUD (Minecraft 26.4).
 * Applies ocular inertia transforms, low-HP crimson edge vignette, and coordinates all widgets.
 */
public class KiroshiHudOverlay {
    private static final KiroshiHudOverlay INSTANCE = new KiroshiHudOverlay();

    private final KiroshiMotionController motion = new KiroshiMotionController();
    private final VitalsWidget vitals = new VitalsWidget();
    private final CompassWidget compass = new CompassWidget();
    private final TelemetryWidget telemetry = new TelemetryWidget();
    private final WeaponTelemetryWidget weaponTelemetry = new WeaponTelemetryWidget();
    private final CyberdeckHotbarWidget hotbar = new CyberdeckHotbarWidget();
    private final KiroshiReticleWidget reticle = new KiroshiReticleWidget();

    public static KiroshiHudOverlay getInstance() {
        return INSTANCE;
    }

    public void render(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        KiroshiConfig cfg = KiroshiConfig.get();

        if (player == null || mc.gui.hud.isHidden() || !cfg.enabled) {
            return;
        }

        motion.update(mc);

        int screenW = g.guiWidth();
        int screenH = g.guiHeight();

        // Low-HP Kiroshi Crimson Vignette
        float hpRatio = player.getHealth() / Math.max(1f, player.getMaxHealth());
        if (!player.isCreative() && hpRatio <= 0.30f) {
            double phase = (System.currentTimeMillis() % 1000L) / 1000.0 * Math.PI * 2.0;
            float pulse = (float) (0.55 + 0.45 * Math.sin(phase));
            int edgeAlpha = Math.round(55 * pulse);
            int edgeColor = (edgeAlpha << 24) | (KiroshiPalette.CORAL_RED & 0x00FFFFFF);
            g.fill(0, 0, screenW, 3, edgeColor);
            g.fill(0, screenH - 3, screenW, screenH, edgeColor);
            g.fill(0, 0, 3, screenH, edgeColor);
            g.fill(screenW - 3, 0, screenW, screenH, edgeColor);
        }

        // Reticle stays pinned to true screen center for aiming accuracy
        if (cfg.showReticle) {
            reticle.render(g, mc, player, screenW, screenH);
        }

        // Apply Kiroshi Ocular Sway & HUD Scale to peripheral HUD clusters
        float scale = Math.clamp(cfg.hudScale, 0.7f, 1.4f);
        int effW = Math.round(screenW / scale);
        int effH = Math.round(screenH / scale);
        int glitchX = motion.getGlitchOffsetX();

        g.pose().pushMatrix();
        g.pose().translate(screenW / 2.0f + motion.getSwayX(), screenH / 2.0f + motion.getSwayY());
        g.pose().rotate(motion.getRollAngle());
        g.pose().scale(scale, scale);
        g.pose().translate(-effW / 2.0f, -effH / 2.0f);

        if (cfg.showVitals && !player.isSpectator()) {
            vitals.render(g, mc, player, glitchX);
        }

        if (cfg.showCompass) {
            compass.render(g, mc, player, effW);
        }

        if (cfg.showTelemetry) {
            telemetry.render(g, mc, player, effW);
        }

        if (cfg.showWeaponHud && !player.isSpectator()) {
            weaponTelemetry.render(g, mc, player, effW, effH, glitchX);
        }

        if (cfg.showHotbar && !player.isSpectator()) {
            hotbar.render(g, mc, player, effW, effH);
        }

        g.pose().popMatrix();
    }
}

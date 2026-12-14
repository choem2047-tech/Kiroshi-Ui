package com.minhyuk.kiroshihud.gui;

import com.minhyuk.kiroshihud.config.KiroshiConfig;
import com.minhyuk.kiroshihud.render.KiroshiPalette;
import com.minhyuk.kiroshihud.render.KiroshiRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * In-game Kiroshi Optics Calibration Screen (Opened with 'O' key, remappable in Controls).
 */
public class KiroshiConfigScreen extends Screen {
    private final Screen parent;

    public KiroshiConfigScreen(Screen parent) {
        super(Component.literal("KIROSHI OPTICS // CALIBRATION"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        KiroshiConfig cfg = KiroshiConfig.get();
        int centerX = this.width / 2;
        int startY = this.height / 2 - 78;
        int colW = 148;
        int rowH = 22;

        addToggle(centerX - colW - 6, startY, colW, "KIROSHI HUD", cfg.enabled, v -> cfg.enabled = v);
        addToggle(centerX + 6, startY, colW, "VITALS & BIO-MON", cfg.showVitals, v -> cfg.showVitals = v);

        addToggle(centerX - colW - 6, startY + 26, colW, "COMPASS RIBBON", cfg.showCompass, v -> cfg.showCompass = v);
        addToggle(centerX + 6, startY + 26, colW, "ZONE TELEMETRY", cfg.showTelemetry, v -> cfg.showTelemetry = v);

        addToggle(centerX - colW - 6, startY + 52, colW, "WEAPON / AMMO HUD", cfg.showWeaponHud, v -> cfg.showWeaponHud = v);
        addToggle(centerX + 6, startY + 52, colW, "CYBERDECK HOTBAR", cfg.showHotbar, v -> cfg.showHotbar = v);

        addToggle(centerX - colW - 6, startY + 78, colW, "SMART RETICLE", cfg.showReticle, v -> cfg.showReticle = v);
        addToggle(centerX + 6, startY + 78, colW, "OCULAR INERTIA", cfg.enableHudSway, v -> cfg.enableHudSway = v);

        addToggle(centerX - colW - 6, startY + 104, colW, "LOW-HP GLITCH", cfg.enableLowHpGlitch, v -> cfg.enableLowHpGlitch = v);
        addToggle(centerX + 6, startY + 104, colW, "SCANLINE OVERLAY", cfg.enableScanlines, v -> cfg.enableScanlines = v);

        addRenderableWidget(Button.builder(
                Component.literal("HUD SCALE: " + Math.round(cfg.hudScale * 100) + "%"),
                btn -> {
                    cfg.hudScale += 0.1f;
                    if (cfg.hudScale > 1.35f) cfg.hudScale = 0.8f;
                    cfg.hudScale = Math.round(cfg.hudScale * 10f) / 10f;
                    btn.setMessage(Component.literal("HUD SCALE: " + Math.round(cfg.hudScale * 100) + "%"));
                }
        ).bounds(centerX - colW - 6, startY + 132, colW, rowH).build());

        addRenderableWidget(Button.builder(
                Component.literal("[ APPLY & EXIT ]"),
                btn -> onClose()
        ).bounds(centerX + 6, startY + 132, colW, rowH).build());
    }

    private interface BoolConsumer {
        void accept(boolean value);
    }

    private void addToggle(int x, int y, int w, String label, boolean initial, BoolConsumer setter) {
        final boolean[] state = {initial};
        addRenderableWidget(Button.builder(
                Component.literal(label + ": " + (state[0] ? "ON" : "OFF")),
                btn -> {
                    state[0] = !state[0];
                    setter.accept(state[0]);
                    btn.setMessage(Component.literal(label + ": " + (state[0] ? "ON" : "OFF")));
                }
        ).bounds(x, y, w, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int panelW = 336;
        int panelH = 205;
        int px = (this.width - panelW) / 2;
        int py = (this.height - panelH) / 2;

        KiroshiRenderer.fillChamfered(g, px, py, panelW, panelH, 10, 0, 0, 10, KiroshiPalette.PANEL_BG_DARK);
        KiroshiRenderer.drawChamferedOutline(g, px, py, panelW, panelH, 10, 0, 0, 10, KiroshiPalette.CORAL_RED);
        KiroshiRenderer.drawScanlines(g, px + 2, py + 2, panelW - 4, panelH - 4);

        g.text(this.font, "// KIROSHI_OPTICS v2.13 // CALIBRATION_TERMINAL", px + 14, py + 10, KiroshiPalette.KIROSHI_CYAN, true);
        g.fill(px + 14, py + 21, px + panelW - 14, py + 22, KiroshiPalette.BORDER_RED);

        super.extractRenderState(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        KiroshiConfig.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }
}

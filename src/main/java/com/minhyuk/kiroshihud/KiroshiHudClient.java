package com.minhyuk.kiroshihud;

import com.minhyuk.kiroshihud.config.KiroshiConfig;
import com.minhyuk.kiroshihud.gui.KiroshiConfigScreen;
import com.minhyuk.kiroshihud.hud.KiroshiHudOverlay;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KiroshiHudClient implements ClientModInitializer {
    public static final String MOD_ID = "kiroshihud";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyMapping configKey;

    @Override
    public void onInitializeClient() {
        KiroshiConfig.load();
        LOGGER.info("[KIROSHI_OPTICS] Kiroshi HUD v2.13 initialized for Minecraft 26.4");

        configKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.kiroshihud.config", InputConstants.O, KeyMapping.Category.MISC),
                KeyMappingContext.IN_GAME
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (configKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    client.gui.setScreen(new KiroshiConfigScreen(null));
                }
            }
        });

        // Remove overlapping vanilla HUD elements via Fabric 26.4 HudElementRegistry (no Mixin needed)
        HudElementRegistry.removeElement(VanillaHudElements.CROSSHAIR);
        HudElementRegistry.removeElement(VanillaHudElements.HOTBAR);
        HudElementRegistry.removeElement(VanillaHudElements.HEALTH_BAR);
        HudElementRegistry.removeElement(VanillaHudElements.ARMOR_BAR);
        HudElementRegistry.removeElement(VanillaHudElements.FOOD_BAR);
        HudElementRegistry.removeElement(VanillaHudElements.AIR_BAR);
        HudElementRegistry.removeElement(VanillaHudElements.INFO_BAR);
        HudElementRegistry.removeElement(VanillaHudElements.EXPERIENCE_LEVEL);
        HudElementRegistry.removeElement(VanillaHudElements.MOB_EFFECTS);

        // Attach Kiroshi Optics master overlay
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.fromNamespaceAndPath(MOD_ID, "kiroshi_overlay"),
                (graphics, deltaTracker) -> KiroshiHudOverlay.getInstance().render(graphics)
        );
    }
}

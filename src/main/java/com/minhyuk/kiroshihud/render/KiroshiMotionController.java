package com.minhyuk.kiroshihud.render;

import com.minhyuk.kiroshihud.config.KiroshiConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.Random;

/**
 * Simulates Kiroshi ocular implant inertia (camera turn lag & jump sway)
 * and low-health chromatic glitch pulses.
 */
public class KiroshiMotionController {
    private float prevYaw = 0f;
    private float prevPitch = 0f;
    private boolean initialized = false;

    private float swayX = 0f;
    private float swayY = 0f;
    private float rollAngle = 0f;

    private long lastFrameNano = System.nanoTime();
    private int glitchOffsetX = 0;
    private int glitchTimer = 0;
    private final Random random = new Random();

    public void update(Minecraft mc) {
        long now = System.nanoTime();
        float dt = Math.clamp((now - lastFrameNano) / 1_000_000_000.0f, 0.001f, 0.05f);
        lastFrameNano = now;

        LocalPlayer player = mc.player;
        if (player == null) {
            initialized = false;
            return;
        }

        KiroshiConfig cfg = KiroshiConfig.get();
        if (!cfg.enableHudSway) {
            swayX = 0f;
            swayY = 0f;
            rollAngle = 0f;
        } else {
            float yaw = player.getYRot();
            float pitch = player.getXRot();

            if (!initialized) {
                prevYaw = yaw;
                prevPitch = pitch;
                initialized = true;
            }

            float dYaw = wrapDegrees(yaw - prevYaw);
            float dPitch = pitch - prevPitch;
            prevYaw = yaw;
            prevPitch = pitch;

            float verticalVel = (float) player.getDeltaMovement().y;
            float intensity = cfg.swayIntensity;

            float targetX = Math.clamp(-dYaw * 0.42f * intensity, -14f, 14f);
            float targetY = Math.clamp((-dPitch * 0.35f - verticalVel * 8.0f) * intensity, -10f, 10f);
            float targetRoll = Math.clamp(-dYaw * 0.0014f * intensity, -0.025f, 0.025f);

            float lerpFactor = 1.0f - (float) Math.exp(-14.0f * dt);
            swayX = lerp(lerpFactor, swayX, targetX);
            swayY = lerp(lerpFactor, swayY, targetY);
            rollAngle = lerp(lerpFactor, rollAngle, targetRoll);
        }

        if (cfg.enableLowHpGlitch && player.getHealth() / Math.max(1f, player.getMaxHealth()) <= 0.30f) {
            if (glitchTimer > 0) {
                glitchTimer--;
                glitchOffsetX = (random.nextBoolean() ? 1 : -1) * (1 + random.nextInt(3));
            } else {
                glitchOffsetX = 0;
                if (random.nextInt(45) == 0) {
                    glitchTimer = 2 + random.nextInt(3);
                }
            }
        } else {
            glitchTimer = 0;
            glitchOffsetX = 0;
        }
    }

    public static float wrapDegrees(float value) {
        float wrapped = value % 360.0f;
        if (wrapped >= 180.0f) wrapped -= 360.0f;
        if (wrapped < -180.0f) wrapped += 360.0f;
        return wrapped;
    }

    private static float lerp(float t, float start, float end) {
        return start + t * (end - start);
    }

    public float getSwayX() {
        return swayX;
    }

    public float getSwayY() {
        return swayY;
    }

    public float getRollAngle() {
        return rollAngle;
    }

    public int getGlitchOffsetX() {
        return glitchOffsetX;
    }
}

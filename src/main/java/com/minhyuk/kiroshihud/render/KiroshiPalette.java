package com.minhyuk.kiroshihud.render;

/**
 * Authentic Cyberpunk 2077 Kiroshi Optics Color System.
 * Coral-red primary indicators, ice-cyan telemetry, acid-yellow tactical highlights,
 * and translucent dark crimson-slate panels.
 */
public final class KiroshiPalette {
    private KiroshiPalette() {}

    // Primary Cyberpunk 2077 Coral / Salmon Red
    public static final int CORAL_RED = 0xFFFF5652;
    public static final int CORAL_RED_BRIGHT = 0xFFFF726E;
    public static final int CORAL_RED_DIM = 0xAA8F2928;
    public static final int CRIMSON_DARK = 0xFF361013;

    // Kiroshi Ice-Cyan Telemetry
    public static final int KIROSHI_CYAN = 0xFF5CE6E6;
    public static final int KIROSHI_CYAN_DIM = 0x99329C9C;
    public static final int KIROSHI_CYAN_GLOW = 0x445CE6E6;

    // Acid Yellow (Active Slot, Armor/Absorption, Warning)
    public static final int ACID_YELLOW = 0xFFFCEE0A;
    public static final int ACID_YELLOW_DIM = 0xAA9E9406;

    // Panel Backings (Translucent Dark Crimson-Slate)
    public static final int PANEL_BG = 0xC4130C10;
    public static final int PANEL_BG_DARK = 0xDE0C080B;
    public static final int PANEL_BG_RED_TINT = 0x99240D11;

    // Neutral / Text
    public static final int TEXT_WHITE = 0xFFF2F6FA;
    public static final int TEXT_MUTED = 0xFF8A99A8;
    public static final int BORDER_SUBTLE = 0x665CE6E6;
    public static final int BORDER_RED = 0xAAFF5652;
    public static final int SCANLINE_DARK = 0x24000000;

    public static int withAlpha(int argb, float alphaFactor) {
        int a = (argb >>> 24) & 0xFF;
        int newA = Math.clamp(Math.round(a * alphaFactor), 0, 255);
        return (newA << 24) | (argb & 0x00FFFFFF);
    }
}

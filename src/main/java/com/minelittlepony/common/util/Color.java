package com.minelittlepony.common.util;

/**
 * Colouration Utilities
 */
public interface Color {
    private static int channel(int hex, int shift) {
        return hex >> shift & 0xFF;
    }

    private static int clampChannel(float value) {
        return Math.max(0, Math.min(255, (int)(value * 255F)));
    }

    private static int packArgb(int a, int r, int g, int b) {
        return (a & 0xFF) << 24
                | (r & 0xFF) << 16
                | (g & 0xFF) << 8
                | b & 0xFF;
    }

    private static float lerp(float delta, float from, float to) {
        return from + delta * (to - from);
    }

    /**
     * Returns the ALPHA channel for the given colour hex code.
     */
    static float a(int hex) {
        return channel(hex, 24) / 255F;
    }

    /**
     * Returns the RED channel for the given colour hex code.
     */
    static float r(int hex) {
        return channel(hex, 16) / 255F;
    }

    /**
     * Returns the GREEN channel for the given colour hex code.
     */
    static float g(int hex) {
        return channel(hex, 8) / 255F;
    }

    /**
     * Returns the BLUE channel for the given colour hex code.
     */
    static float b(int hex) {
        return channel(hex, 0) / 255F;
    }

    /**
     * Converts the given rgb floats on a range of 0-1 into a colour hex code.
     */
    static int argbToHex(float a, float r, float g, float b) {
        return packArgb(clampChannel(a), clampChannel(r), clampChannel(g), clampChannel(b));
    }

    /**
     * Converts the given rbg int on a range of 0-255 into a colour hex code.
     */
    static int argbToHex(int a, int r, int g, int b) {
        return packArgb(a, r, g, b);
    }

    /**
     * Converts a colour hex code from BGR to RGB (and back).
     */
    static int abgrToArgb(int color) {
        return packArgb(
                channel(color, 24),
                channel(color, 0),
                channel(color, 8),
                channel(color, 16)
        );
    }

    /**
     * Interpolates between two colours
     */
    static int lerp(float delta, int from, int to) {
        return argbToHex(
                lerp(delta, a(from), a(to)),
                lerp(delta, r(from), r(to)),
                lerp(delta, g(from), g(to)),
                lerp(delta, b(from), b(to))
        );
    }
}

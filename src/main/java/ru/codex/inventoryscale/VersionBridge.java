package ru.codex.inventoryscale;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/**
 * 1.21.1: {@code Screen.render} already draws the backdrop, so nothing extra is
 * needed here.
 */
final class VersionBridge {
    private VersionBridge() {
    }

    static void renderScreenBackground(Screen screen, DrawContext context, int mouseX, int mouseY, float delta) {
        // Screen.render(...) calls renderBackground itself on this version.
    }
}

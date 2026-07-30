package ru.codex.inventoryscale;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/**
 * 1.21.11: {@code Screen.renderWithTooltip} draws the backdrop before calling
 * {@code render}, so a custom screen must not draw it a second time.
 */
final class VersionBridge {
    private VersionBridge() {
    }

    static void renderScreenBackground(Screen screen, DrawContext context, int mouseX, int mouseY, float delta) {
        // renderWithTooltip(...) already called renderBackground on this version.
    }
}

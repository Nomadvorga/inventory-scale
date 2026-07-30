package ru.codex.inventoryscale;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

/**
 * 1.20.1: screens draw their own dimmed backdrop through the single argument
 * {@code renderBackground(DrawContext)} overload.
 */
final class VersionBridge {
    private VersionBridge() {
    }

    static void renderScreenBackground(Screen screen, DrawContext context, int mouseX, int mouseY, float delta) {
        screen.renderBackground(context);
    }
}

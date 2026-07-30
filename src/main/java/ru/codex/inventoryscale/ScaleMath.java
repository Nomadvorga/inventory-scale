package ru.codex.inventoryscale;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public final class ScaleMath {
    private ScaleMath() {
    }

    public static boolean isTarget(Screen screen) {
        return screen instanceof InventoryScreen || screen instanceof CreativeInventoryScreen;
    }

    /** True while a screen that this mod scales is the active screen. */
    public static boolean isActive() {
        return isTarget(MinecraftClient.getInstance().currentScreen);
    }

    public static double logicalX(MinecraftClient client, double x) {
        double center = client.getWindow().getScaledWidth() / 2.0;
        return center + (x - center) / InventoryScaleClient.getRenderScale(client);
    }

    public static double logicalY(MinecraftClient client, double y) {
        double center = client.getWindow().getScaledHeight() / 2.0;
        return center + (y - center) / InventoryScaleClient.getRenderScale(client);
    }

    public static double logicalX(double x) {
        return logicalX(MinecraftClient.getInstance(), x);
    }

    public static double logicalY(double y) {
        return logicalY(MinecraftClient.getInstance(), y);
    }

    /** Scales a mouse delta from window space into the scaled screen space. */
    public static double logicalDelta(double delta) {
        return delta / renderScale();
    }

    public static float renderScale() {
        return InventoryScaleClient.getRenderScale(MinecraftClient.getInstance());
    }

    /** Inverse of {@link #logicalX(double)}: screen space back into window space. */
    public static double deviceX(double x) {
        double center = MinecraftClient.getInstance().getWindow().getScaledWidth() / 2.0;
        return center + (x - center) * renderScale();
    }

    /** Inverse of {@link #logicalY(double)}: screen space back into window space. */
    public static double deviceY(double y) {
        double center = MinecraftClient.getInstance().getWindow().getScaledHeight() / 2.0;
        return center + (y - center) * renderScale();
    }

    /**
     * True between pushing and popping the scale matrix. A few vanilla helpers
     * bypass the matrix stack entirely and have to be corrected by hand while
     * this is set.
     */
    public static boolean isScaledPass() {
        return scaledPass;
    }

    public static void setScaledPass(boolean value) {
        scaledPass = value;
    }

    private static boolean scaledPass;
}

package ru.codex.inventoryscale;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;

public final class InventoryScaleClient implements ClientModInitializer {
    public static final float MIN = 0.5f;
    public static final float MAX = 5.0f;
    public static final float DEFAULT = 2.0f;
    public static final float STEP = 0.5f;

    private static float scale = DEFAULT;

    @Override
    public void onInitializeClient() {
        Config.load();
    }

    public static float getScale() {
        return scale;
    }

    public static void setScale(float value) {
        setScaleWithoutSaving(value);
        Config.save();
    }

    static void setScaleWithoutSaving(float value) {
        scale = Math.max(MIN, Math.min(MAX, Math.round(value * 2.0f) / 2.0f));
    }

    /**
     * Factor the inventory screen has to be multiplied with so that it ends up
     * being drawn at {@link #getTargetGuiScale()} while the rest of the GUI
     * keeps using the vanilla GUI scale.
     */
    public static float getRenderScale(MinecraftClient client) {
        return (float) (getTargetGuiScale() / client.getWindow().getScaleFactor());
    }

    /**
     * Maps the configured slider value onto an effective vanilla-like GUI scale.
     * Below 1.0x the range is compressed so that 0.5x still stays readable, and
     * above 4.0x growth is dampened so the screen does not explode past the
     * window bounds.
     */
    public static double getTargetGuiScale() {
        if (scale < 1.0f) {
            return (2.0 / 3.0) + (scale - 0.5f) * (2.0 / 3.0);
        }
        if (scale <= 4.0f) {
            return scale;
        }
        return 4.0 + (scale - 4.0f) * 0.8;
    }
}

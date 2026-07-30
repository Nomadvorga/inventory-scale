package ru.codex.inventoryscale.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.codex.inventoryscale.ScaleMath;

/**
 * A scaled screen must be drawn exactly once, inside the scaled pass. Vanilla
 * only ever gets there through {@code renderWithTooltip}, so any other caller
 * would produce a second copy at the original size on top of the scaled one.
 * Those passes are dropped here.
 */
@Mixin(HandledScreen.class)
abstract class DuplicateRenderGuardMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void inventoryScale$dropUnscaledPass(DrawContext context, int mouseX, int mouseY, float delta,
                                                 CallbackInfo ci) {
        if (ScaleMath.isTarget((Screen) (Object) this) && !ScaleMath.isScaledPass()) {
            ci.cancel();
        }
    }
}

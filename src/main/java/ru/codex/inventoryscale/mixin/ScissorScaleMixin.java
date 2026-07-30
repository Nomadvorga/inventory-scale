package ru.codex.inventoryscale.mixin;

import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.codex.inventoryscale.ScaleMath;

/**
 * On this version the scissor rectangle is built straight from the arguments,
 * without the matrix stack, so a scaled screen would clip its player preview
 * against the unscaled bounds.
 */
@Mixin(DrawContext.class)
abstract class ScissorScaleMixin {

    @ModifyArgs(method = "enableScissor",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/ScreenRect;<init>(IIII)V"))
    private void inventoryScale$scaleScissor(Args args) {
        if (!ScaleMath.isScaledPass()) {
            return;
        }
        float scale = ScaleMath.renderScale();
        args.set(0, (int) Math.round(ScaleMath.deviceX((int) args.get(0))));
        args.set(1, (int) Math.round(ScaleMath.deviceY((int) args.get(1))));
        args.set(2, (int) Math.round((int) args.get(2) * scale));
        args.set(3, (int) Math.round((int) args.get(3) * scale));
    }
}

package ru.codex.inventoryscale.mixin;

import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.codex.inventoryscale.ScaleMath;

/**
 * 1.20.1 dispatches clicks and drags through synthetic lambda bodies, so the
 * injections target those methods instead of {@code onMouseButton} /
 * {@code onCursorPos}.
 */
@Mixin(Mouse.class)
abstract class MouseScaleMixin {

    @ModifyArgs(method = "method_1611",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseClicked(DDI)Z"))
    private static void inventoryScale$click(Args args) {
        inventoryScale$position(args);
    }

    @ModifyArgs(method = "method_1605",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseReleased(DDI)Z"))
    private static void inventoryScale$release(Args args) {
        inventoryScale$position(args);
    }

    @ModifyArgs(method = "onMouseScroll",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDD)Z"))
    private void inventoryScale$scroll(Args args) {
        inventoryScale$position(args);
    }

    @ModifyArgs(method = "method_1602",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseDragged(DDIDD)Z"))
    private void inventoryScale$drag(Args args) {
        if (!ScaleMath.isActive()) {
            return;
        }
        inventoryScale$position(args);
        args.set(3, ScaleMath.logicalDelta((double) args.get(3)));
        args.set(4, ScaleMath.logicalDelta((double) args.get(4)));
    }

    private static void inventoryScale$position(Args args) {
        if (!ScaleMath.isActive()) {
            return;
        }
        args.set(0, ScaleMath.logicalX((double) args.get(0)));
        args.set(1, ScaleMath.logicalY((double) args.get(1)));
    }
}

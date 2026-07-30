package ru.codex.inventoryscale.mixin;

import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.codex.inventoryscale.ScaleMath;

/**
 * 1.21.8 calls the screen handlers directly from {@code onMouseButton},
 * {@code onMouseScroll} and {@code tick}.
 */
@Mixin(Mouse.class)
abstract class MouseScaleMixin {

    @ModifyArgs(method = "onMouseButton",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseClicked(DDI)Z"))
    private void inventoryScale$click(Args args) {
        inventoryScale$position(args);
    }

    @ModifyArgs(method = "onMouseButton",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseReleased(DDI)Z"))
    private void inventoryScale$release(Args args) {
        inventoryScale$position(args);
    }

    @ModifyArgs(method = "onMouseScroll",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDDD)Z"))
    private void inventoryScale$scroll(Args args) {
        inventoryScale$position(args);
    }

    @ModifyArgs(method = "tick",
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

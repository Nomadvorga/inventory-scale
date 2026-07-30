package ru.codex.inventoryscale.mixin;

import net.minecraft.client.Mouse;
import net.minecraft.client.gui.Click;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.codex.inventoryscale.ScaleMath;

/**
 * 1.21.11 wraps the cursor position into a {@link Click} record, so the whole
 * record is rebuilt with the translated coordinates.
 */
@Mixin(Mouse.class)
abstract class MouseScaleMixin {

    @ModifyArgs(method = "onMouseButton",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z"))
    private void inventoryScale$click(Args args) {
        inventoryScale$click(args, 0);
    }

    @ModifyArgs(method = "onMouseButton",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseReleased(Lnet/minecraft/client/gui/Click;)Z"))
    private void inventoryScale$release(Args args) {
        inventoryScale$click(args, 0);
    }

    @ModifyArgs(method = "onMouseScroll",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDDD)Z"))
    private void inventoryScale$scroll(Args args) {
        if (!ScaleMath.isActive()) {
            return;
        }
        args.set(0, ScaleMath.logicalX((double) args.get(0)));
        args.set(1, ScaleMath.logicalY((double) args.get(1)));
    }

    @ModifyArgs(method = "tick",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;mouseDragged(Lnet/minecraft/client/gui/Click;DD)Z"))
    private void inventoryScale$drag(Args args) {
        if (!ScaleMath.isActive()) {
            return;
        }
        inventoryScale$click(args, 0);
        args.set(1, ScaleMath.logicalDelta((double) args.get(1)));
        args.set(2, ScaleMath.logicalDelta((double) args.get(2)));
    }

    private static void inventoryScale$click(Args args, int index) {
        if (!ScaleMath.isActive()) {
            return;
        }
        Click click = args.get(index);
        args.set(index, new Click(ScaleMath.logicalX(click.x()), ScaleMath.logicalY(click.y()), click.buttonInfo()));
    }
}

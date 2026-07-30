package ru.codex.inventoryscale.mixin;

import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.codex.inventoryscale.ScaleMath;

/**
 * The player preview is handed to the GUI render state as plain screen bounds
 * plus a size, without the current matrix, so it has to be transformed by hand.
 * Both the survival and the creative screen route through this method.
 */
@Mixin(InventoryScreen.class)
abstract class EntityPreviewScaleMixin {

    @ModifyArgs(method = "drawEntity(Lnet/minecraft/client/gui/DrawContext;IIIIFLorg/joml/Vector3f;Lorg/joml/Quaternionf;Lorg/joml/Quaternionf;Lnet/minecraft/entity/LivingEntity;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;addEntity(Lnet/minecraft/client/render/entity/state/EntityRenderState;FLorg/joml/Vector3f;Lorg/joml/Quaternionf;Lorg/joml/Quaternionf;IIII)V"))
    private static void inventoryScale$scaleEntity(Args args) {
        if (!ScaleMath.isScaledPass()) {
            return;
        }
        args.set(1, (float) args.get(1) * ScaleMath.renderScale());
        args.set(5, (int) Math.round(ScaleMath.deviceX((int) args.get(5))));
        args.set(6, (int) Math.round(ScaleMath.deviceY((int) args.get(6))));
        args.set(7, (int) Math.round(ScaleMath.deviceX((int) args.get(7))));
        args.set(8, (int) Math.round(ScaleMath.deviceY((int) args.get(8))));
    }
}

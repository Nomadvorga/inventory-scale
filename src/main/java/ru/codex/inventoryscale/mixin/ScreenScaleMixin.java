package ru.codex.inventoryscale.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ru.codex.inventoryscale.InventoryScaleClient;
import ru.codex.inventoryscale.ScaleMath;

/**
 * {@code renderWithTooltip} calls {@code renderBackground} itself, and for a
 * handled screen that call draws the GUI texture as well as the dimming. The
 * scale is therefore pushed before it, and only the dimming is pulled out: it is
 * drawn once up front and the screen's own {@code renderInGameBackground} call
 * is cancelled.
 */
@Mixin(Screen.class)
abstract class ScreenScaleMixin {
    @Unique
    private boolean inventoryScale$rendering;

    @Inject(method = "renderWithTooltip", at = @At("HEAD"))
    private void inventoryScale$begin(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen screen = (Screen) (Object) this;
        if (!ScaleMath.isTarget(screen)) {
            return;
        }

        screen.renderInGameBackground(context);

        inventoryScale$rendering = true;
        ScaleMath.setScaledPass(true);
        float scale = InventoryScaleClient.getRenderScale(MinecraftClient.getInstance());
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(screen.width / 2f, screen.height / 2f);
        context.getMatrices().scale(scale, scale);
        context.getMatrices().translate(-screen.width / 2f, -screen.height / 2f);
    }

    @Inject(method = "renderWithTooltip", at = @At("TAIL"))
    private void inventoryScale$end(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!inventoryScale$rendering) {
            return;
        }
        context.getMatrices().popMatrix();
        ScaleMath.setScaledPass(false);
        inventoryScale$rendering = false;
    }

    @Inject(method = "renderInGameBackground", at = @At("HEAD"), cancellable = true)
    private void inventoryScale$skipScaledDimming(DrawContext context, CallbackInfo ci) {
        if (inventoryScale$rendering) {
            ci.cancel();
        }
    }

    @ModifyArgs(method = "renderWithTooltip",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;render(Lnet/minecraft/client/gui/DrawContext;IIF)V"))
    private void inventoryScale$renderMouse(Args args) {
        if (!ScaleMath.isTarget((Screen) (Object) this)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        args.set(1, (int) Math.round(ScaleMath.logicalX(client, (int) args.get(1))));
        args.set(2, (int) Math.round(ScaleMath.logicalY(client, (int) args.get(2))));
    }

    @ModifyArgs(method = "renderWithTooltip",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V"))
    private void inventoryScale$backgroundMouse(Args args) {
        if (!ScaleMath.isTarget((Screen) (Object) this)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        args.set(1, (int) Math.round(ScaleMath.logicalX(client, (int) args.get(1))));
        args.set(2, (int) Math.round(ScaleMath.logicalY(client, (int) args.get(2))));
    }
}

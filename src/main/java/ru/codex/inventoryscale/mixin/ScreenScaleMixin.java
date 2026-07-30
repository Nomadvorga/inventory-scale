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
 * {@code HandledScreen.renderBackground} draws both the dimming and the GUI
 * texture, and it is reached from {@code Screen.render}. Only the dimming has to
 * stay unscaled, so it is drawn once up front and the screen's own call to
 * {@code renderInGameBackground} is cancelled; everything else, the GUI texture
 * included, runs inside the scaled matrix.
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
        context.getMatrices().push();
        context.getMatrices().translate(screen.width / 2f, screen.height / 2f, 0);
        context.getMatrices().scale(scale, scale, 1);
        context.getMatrices().translate(-screen.width / 2f, -screen.height / 2f, 0);
    }

    @Inject(method = "renderWithTooltip", at = @At("TAIL"))
    private void inventoryScale$end(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!inventoryScale$rendering) {
            return;
        }
        context.getMatrices().pop();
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
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTooltip(Lnet/minecraft/client/font/TextRenderer;Ljava/util/List;Lnet/minecraft/client/gui/tooltip/TooltipPositioner;II)V"))
    private void inventoryScale$queuedTooltipMouse(Args args) {
        if (!ScaleMath.isTarget((Screen) (Object) this)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        args.set(3, (int) Math.round(ScaleMath.logicalX(client, (int) args.get(3))));
        args.set(4, (int) Math.round(ScaleMath.logicalY(client, (int) args.get(4))));
    }
}

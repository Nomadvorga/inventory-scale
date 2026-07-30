package ru.codex.inventoryscale;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Locale;

public final class InventoryScaleConfigScreen extends Screen {
    private final Screen parent;
    private ButtonWidget valueButton;

    public InventoryScaleConfigScreen(Screen parent) {
        super(Text.translatable("screen.inventory_scale.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = width / 2;

        valueButton = addDrawableChild(ButtonWidget.builder(valueText(), button -> {
            float current = InventoryScaleClient.getScale();
            float next = current >= InventoryScaleClient.MAX
                    ? InventoryScaleClient.MIN
                    : current + InventoryScaleClient.STEP;
            InventoryScaleClient.setScale(next);
            valueButton.setMessage(valueText());
        }).dimensions(centerX - 100, height / 2 - 10, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.inventory_scale.reset"), button -> {
            InventoryScaleClient.setScale(InventoryScaleClient.DEFAULT);
            valueButton.setMessage(valueText());
        }).dimensions(centerX - 100, height / 2 + 18, 95, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.translatable("screen.inventory_scale.done"), button -> close())
                .dimensions(centerX + 5, height / 2 + 18, 95, 20).build());
    }

    private Text valueText() {
        return Text.translatable("screen.inventory_scale.value",
                String.format(Locale.ROOT, "%.1fx", InventoryScaleClient.getScale()));
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        VersionBridge.renderScreenBackground(this, context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 55, 0xFFFFFF);
    }
}

package com.example.spearswap;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SwapScreen extends Screen {
    public SwapScreen() {
        super(Component.literal("Spear Swap"));
    }

    private static Component toggleLabel() {
        return Component.literal("Свап копья: " + (SwapConfig.enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    private static Component slotLabel() {
        return Component.literal("Слот копья: " + (SwapConfig.slot == 0 ? "авто" : String.valueOf(SwapConfig.slot)));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 40;

        this.addRenderableWidget(Button.builder(toggleLabel(), b -> {
            SwapConfig.enabled = !SwapConfig.enabled;
            b.setMessage(toggleLabel());
            SwapConfig.save();
        }).bounds(x, y, 200, 20).build());

        this.addRenderableWidget(Button.builder(slotLabel(), b -> {
            SwapConfig.slot = (SwapConfig.slot + 1) % 10;
            b.setMessage(slotLabel());
            SwapConfig.save();
        }).bounds(x, y + 30, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Готово"), b -> this.onClose())
            .bounds(x, y + 70, 200, 20).build());
    }
}

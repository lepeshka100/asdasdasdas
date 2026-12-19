package com.example.spearswap;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SpearSwapMod implements ClientModInitializer {
    private static boolean openMenu = false;
    private static boolean pendingRestore = false;
    private static int previousSlot = 0;

    @Override
    public void onInitialize() {
        SwapConfig.load();

        // /spearswap -> меню, /spearswap on|off -> быстрое переключение
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("spearswap")
                .executes(ctx -> { openMenu = true; return Command.SINGLE_SUCCESS; })
                .then(ClientCommandManager.literal("on").executes(ctx -> {
                    SwapConfig.enabled = true; SwapConfig.save();
                    ctx.getSource().sendFeedback(Component.literal("Свап копья: ВКЛ"));
                    return Command.SINGLE_SUCCESS;
                }))
                .then(ClientCommandManager.literal("off").executes(ctx -> {
                    SwapConfig.enabled = false; SwapConfig.save();
                    ctx.getSource().sendFeedback(Component.literal("Свап копья: ВЫКЛ"));
                    return Command.SINGLE_SUCCESS;
                }))));

        // Удар по существу: до отправки пакета атаки переключаем слот на копьё
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (SwapConfig.enabled
                && hand == InteractionHand.MAIN_HAND
                && player == Minecraft.getInstance().player) {
                trySwap(player);
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenu) {
                openMenu = false;
                client.setScreen(new SwapScreen());
            }
            if (pendingRestore && client.player != null) {
                client.player.getInventory().setSelectedSlot(previousSlot);
                pendingRestore = false;
            }
        });
    }

    private static void trySwap(Player player) {
        Inventory inv = player.getInventory();
        int current = inv.getSelectedSlot();
        int target = findSpear(inv);
        if (target < 0 || target == current) return;
        if (!pendingRestore) previousSlot = current;
        inv.setSelectedSlot(target);
        pendingRestore = true;
    }

    private static int findSpear(Inventory inv) {
        if (SwapConfig.slot >= 1 && SwapConfig.slot <= 9) {
            int s = SwapConfig.slot - 1;
            return inv.getItem(s).isEmpty() ? -1 : s;
        }
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && BuiltInRegistries.ITEM.getKey(st.getItem()).getPath().endsWith("spear")) {
                return i;
            }
        }
        return -1;
    }
}

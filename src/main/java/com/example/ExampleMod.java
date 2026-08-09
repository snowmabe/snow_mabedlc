package com.example.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Blocks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AutoWaterClear implements ClientModInitializer {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final int RANGE = 4; // Zasięg szukania wody w kratkach

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (mc.player == null || mc.world == null) return;

            // 1. Szukanie płynącej lub stojącej wody w zasięgu
            BlockPos playerPos = mc.player.getBlockPos();
            BlockPos targetWater = null;

            for (int x = -RANGE; x <= RANGE; x++) {
                for (int y = -RANGE; y <= RANGE; y++) {
                    for (int z = -RANGE; z <= RANGE; z++) {
                        BlockPos pos = playerPos.add(x, y, z);
                        if (mc.world.getBlockState(pos).isOf(Blocks.WATER)) {
                            targetWater = pos;
                            break;
                        }
                    }
                    if (targetWater != null) break;
                }
                if (targetWater != null) break;
            }

            if (targetWater == null) return;

            // 2. Szukanie pajęczyny lub jakiegokolwiek bloku w hotbarze
            int slot = findItemInHotbar();
            if (slot == -1) return;

            // 3. Zmiana slotu i interakcja z blokiem wody
            int previousSlot = mc.player.getInventory().selectedSlot;
            mc.player.getInventory().selectedSlot = slot;

            if (mc.interactionManager != null) {
                // Stawianie bloku bezpośrednio na pozycji wody
                BlockHitResult hitResult = new BlockHitResult(
                        Vec3d.ofCenter(targetWater),
                        Direction.UP,
                        targetWater,
                        false
                );
                
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
                mc.player.swingHand(Hand.MAIN_HAND);
            }

            // Przywrócenie poprzedniego slotu
            mc.player.getInventory().selectedSlot = previousSlot;
        });
    }

    private int findItemInHotbar() {
        // Priorytet 1: Pajęczyna (Cobweb)
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.COBWEB)) {
                return i;
            }
        }
        // Priorytet 2: Jakikolwiek stawialny blok (np. dirt, stone)
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof net.minecraft.item.BlockItem) {
                return i;
            }
        }
        return -1;
    }
}

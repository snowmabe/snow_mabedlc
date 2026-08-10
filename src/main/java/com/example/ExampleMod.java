package com.example.autolever;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.text.Text;

public class AutoLeverMobile {
    public static boolean enabled = false;
    public static int delayTicks = 2; // Szybkość działania (mniej = szybciej)
    private static int tickCounter = 0;

    // Główna pętla ticków wywoływana co klatkę gry
    public static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        tickCounter++;
        if (tickCounter < delayTicks) return;
        tickCounter = 0;

        if (!enabled) return;

        BlockPos playerPos = client.player.getBlockPos();

        // Sprawdzamy bezpośrednie otoczenie gracza (1x1: lewo, prawo, przód, tył, pod spodem)
        BlockPos[] surroundingPositions = {
            playerPos.west(),  // lewo
            playerPos.east(),  // prawo
            playerPos.north(), // przód
            playerPos.south(), // tył
            playerPos.down()   // pod stopami
        };

        for (BlockPos targetPos : surroundingPositions) {
            // 1. Jeśli pole jest puste -> weź dźwignię z hotbara i postaw
            if (client.world.getBlockState(targetPos).isAir()) {
                int leverSlot = findItemInHotbar(client);
                if (leverSlot != -1) {
                    client.player.getInventory().selectedSlot = leverSlot;
                    placeBlock(client, targetPos);
                }
            } 
            // 2. Jeśli dźwignia stoi -> kliknij ją (włącz/wyłącz)
            else if (client.world.getBlockState(targetPos).isOf(Blocks.LEVER)) {
                interactBlock(client, targetPos);
            }
        }
    }

    private static void placeBlock(MinecraftClient client, BlockPos pos) {
        BlockHitResult hitResult = new BlockHitResult(
            client.player.getPos(), Direction.UP, pos, false
        );
        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hitResult);
    }

    private static void interactBlock(MinecraftClient client, BlockPos pos) {
        BlockHitResult hitResult = new BlockHitResult(
            client.player.getPos(), Direction.UP, pos, false
        );
        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hitResult);
    }

    private static int findItemInHotbar(MinecraftClient client) {
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(Items.LEVER)) {
                return i;
            }
        }
        return -1;
    }
}

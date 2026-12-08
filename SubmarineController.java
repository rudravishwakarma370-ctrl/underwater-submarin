package com.example.submarinemod;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class SubmarineController {

    public static boolean moveSubmarine(ServerWorld world, Set<BlockPos> blocks, Direction dir, PlayerEntity player) {
        Map<BlockPos, BlockState> savedStates = new HashMap<>();

        // 1. Check karein ki aage koi solid block (pahad/zameen) toh nahi hai
        for (BlockPos pos : blocks) {
            BlockPos targetPos = pos.offset(dir);
            if (!blocks.contains(targetPos)) {
                BlockState targetState = world.getBlockState(targetPos);
                if (!targetState.isAir() && targetState.getFluidState().isEmpty()) {
                    return false; // Rasta band hai
                }
            }
            savedStates.put(pos, world.getBlockState(pos));
        }

        // 2. Purani jagah ke blocks hatayein (agar underwater hai toh wapas water bhar dein)
        for (BlockPos pos : blocks) {
            boolean wasUnderwater = checkIfSurroundedByWater(world, pos, blocks);
            world.setBlockState(pos, wasUnderwater ? Blocks.WATER.getDefaultState() : Blocks.AIR.getDefaultState(), 3);
        }

        // 3. Nayi jagah par saare blocks (Glass, Helm, etc.) lagayein
        for (Map.Entry<BlockPos, BlockState> entry : savedStates.entrySet()) {
            BlockPos newPos = entry.getKey().offset(dir);
            world.setBlockState(newPos, entry.getValue(), 3);
        }

        // 4. Player ko bhi submarine ke saath aage shift karein
        player.requestTeleport(
            player.getX() + dir.getOffsetX(),
            player.getY() + dir.getOffsetY(),
            player.getZ() + dir.getOffsetZ()
        );

        return true;
    }

    private static boolean checkIfSurroundedByWater(ServerWorld world, BlockPos pos, Set<BlockPos> ignoreBlocks) {
        for (Direction d : Direction.values()) {
            BlockPos adj = pos.offset(d);
            if (!ignoreBlocks.contains(adj) && !world.getFluidState(adj).isEmpty()) {
                return true;
            }
        }
        return false;
    }
}

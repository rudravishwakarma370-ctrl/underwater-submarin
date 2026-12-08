package com.example.submarinemod;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.*;

public class SubmarineHelmBlock extends Block {

    public SubmarineHelmBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;

        ServerWorld serverWorld = (ServerWorld) world;
        Set<BlockPos> subBlocks = findConnectedBlocks(serverWorld, pos, 800);

        if (subBlocks.size() < 4) {
            player.sendMessage(Text.literal("§cKam se kam 4 blocks lagakar submarine banayein!"), true);
            return ActionResult.FAIL;
        }

        // Direction decide karna: Sneak + Click se neeche (Dive), Look up/down se upar/neeche, warna aage
        Direction moveDir;
        if (player.isSneaking()) {
            moveDir = Direction.DOWN;
        } else if (player.getPitch() < -45) {
            moveDir = Direction.UP;
        } else if (player.getPitch() > 45) {
            moveDir = Direction.DOWN;
        } else {
            moveDir = player.getHorizontalFacing();
        }

        boolean moved = SubmarineController.moveSubmarine(serverWorld, subBlocks, moveDir, player);
        if (moved) {
            player.sendMessage(Text.literal("§bSubmarine Moved: " + moveDir.getName().toUpperCase()), true);
        } else {
            player.sendMessage(Text.literal("§cRaste mein koi block (path blocked) hai!"), true);
        }

        return ActionResult.SUCCESS;
    }

    private Set<BlockPos> findConnectedBlocks(World world, BlockPos startPos, int maxBlocks) {
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new LinkedList<>();

        queue.add(startPos);
        visited.add(startPos);

        while (!queue.isEmpty() && visited.size() < maxBlocks) {
            BlockPos current = queue.poll();

            for (Direction dir : Direction.values()) {
                BlockPos neighbor = current.offset(dir);
                if (!visited.contains(neighbor)) {
                    BlockState neighborState = world.getBlockState(neighbor);
                    if (!neighborState.isAir() && neighborState.getFluidState().isEmpty()
                        && neighborState.getBlock() != Blocks.BEDROCK
                        && neighborState.getBlock() != Blocks.SAND
                        && neighborState.getBlock() != Blocks.GRAVEL
                        && neighborState.getBlock() != Blocks.DIRT
                        && neighborState.getBlock() != Blocks.STONE) {

                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }
        return visited;
    }
}

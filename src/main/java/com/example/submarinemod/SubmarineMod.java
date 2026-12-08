package com.example.submarinemod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class SubmarineMod implements ModInitializer {
    public static final String MOD_ID = "submarinemod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Block SUBMARINE_HELM = new SubmarineHelmBlock(
        FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).strength(3.0f).nonOpaque()
    );

    @Override
    public void onInitialize() {
        Registry.register(Registries.BLOCK, new Identifier(MOD_ID, "submarine_helm"), SUBMARINE_HELM);
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "submarine_helm"), 
            new BlockItem(SUBMARINE_HELM, new FabricItemSettings()));

        LOGGER.info("Custom Submarine Mod 1.20.1 Loaded!");
    }
}

class SubmarineHelmBlock extends Block {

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

class SubmarineController {

    public static boolean moveSubmarine(ServerWorld world, Set<BlockPos> blocks, Direction dir, PlayerEntity player) {
        Map<BlockPos, BlockState> savedStates = new HashMap<>();

        for (BlockPos pos : blocks) {
            BlockPos targetPos = pos.offset(dir);
            if (!blocks.contains(targetPos)) {
                BlockState targetState = world.getBlockState(targetPos);
                if (!targetState.isAir() && targetState.getFluidState().isEmpty()) {
                    return false;
                }
            }
            savedStates.put(pos, world.getBlockState(pos));
        }

        for (BlockPos pos : blocks) {
            boolean wasUnderwater = checkIfSurroundedByWater(world, pos, blocks);
            world.setBlockState(pos, wasUnderwater ? Blocks.WATER.getDefaultState() : Blocks.AIR.getDefaultState(), 3);
        }

        for (Map.Entry<BlockPos, BlockState> entry : savedStates.entrySet()) {
            BlockPos newPos = entry.getKey().offset(dir);
            world.setBlockState(newPos, entry.getValue(), 3);
        }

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

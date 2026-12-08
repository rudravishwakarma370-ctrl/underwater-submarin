package com.example.submarinemod;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.assembly.ShipAssemblyKt;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public class SubmarineHelmBlock extends Block {

    public SubmarineHelmBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;

        ServerWorld serverWorld = (ServerWorld) world;
        
        // Check karein ki kya yeh block pehle se ek assembled Ship/Submarine par hai
        ServerShip existingShip = VSGameUtilsKt.getShipObjectManagingPos(serverWorld, pos);

        if (existingShip == null) {
            // 1. ASSEMBLE SUBMARINE (Connected Blocks Dhundhna)
            Set<BlockPos> connectedBlocks = findConnectedBlocks(world, pos, 1500); // Max 1500 blocks limit

            if (connectedBlocks.size() < 5) {
                player.sendMessage(Text.literal("§cSubmarine bahut chhoti hai! Kam se kam 5 blocks lagayein."), true);
                return ActionResult.FAIL;
            }

            // Valkyrien Skies ke zariye blocks ko movable Submarine mein badalna
            ServerShip newSub = ShipAssemblyKt.createNewShipWithBlocks(pos, connectedBlocks, serverWorld);
            
            // Submarine ko underwater physics ke liye configure karna
            SubmarineController.registerSubmarine(newSub);
            player.sendMessage(Text.literal("§aSubmarine Assembled! (" + connectedBlocks.size() + " blocks)"), true);

        } else {
            // 2. SUBMARINE CONTROLS (Sneak + Click se Dive / Surface toggle)
            if (player.isSneaking()) {
                SubmarineController.toggleDiveMode(existingShip, player);
            } else {
                // Player ke dekhne ki direction mein submarine ko aage badhana (Thrust)
                Vector3d lookDir = VectorConversionsMCKt.toJOML(player.getRotationVector());
                SubmarineController.applyThrust(existingShip, lookDir);
                player.sendMessage(Text.literal("§bEngine Thrust Activated!"), true);
            }
        }

        return ActionResult.SUCCESS;
    }

    // Flood-Fill Algorithm: Helm se jude saare blocks (Glass, Iron, etc.) ko collect karna
    private Set<BlockPos> findConnectedBlocks(World world, BlockPos startPos, int maxBlocks) {
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new LinkedList<>();

        queue.add(startPos);
        visited.add(startPos);

        while (!queue.isEmpty() && visited.size() < maxBlocks) {
            BlockPos current = queue.poll();

            for (BlockPos offset : BlockPos.iterate(-1, -1, -1, 1, 1, 1)) {
                BlockPos neighbor = current.add(offset);
                if (!visited.contains(neighbor)) {
                    BlockState neighborState = world.getBlockState(neighbor);
                    // Air, Water, aur Bedrock/Sand (ocean floor) ko ignore karein
                    if (!neighborState.isAir() && neighborState.getFluidState().isEmpty() 
                        && neighborState.getBlock() != net.minecraft.block.Blocks.BEDROCK
                        && neighborState.getBlock() != net.minecraft.block.Blocks.SAND
                        && neighborState.getBlock() != net.minecraft.block.Blocks.GRAVEL) {
                        
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }
        return visited;
    }
}

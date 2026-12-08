package com.example.submarinemod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SubmarineMod implements ModInitializer {
    public static final String MOD_ID = "submarinemod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Custom Submarine Helm Block
    public static final Block SUBMARINE_HELM = new SubmarineHelmBlock(
        FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).strength(3.0f).nonOpaque()
    );

    @Override
    public void onInitialize() {
        // Block aur uska Item register karna
        Registry.register(Registries.BLOCK, new Identifier(MOD_ID, "submarine_helm"), SUBMARINE_HELM);
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "submarine_helm"), 
            new BlockItem(SUBMARINE_HELM, new FabricItemSettings()));

        LOGGER.info("Custom Submarine Mod 1.20.1 Loaded!");
    }
}

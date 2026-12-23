package com.waterstone.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;

import com.waterstone.registry.ModBlocks;

public class ModBlockLootProvider extends FabricBlockLootSubProvider {
	public ModBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		dropSelf(ModBlocks.ISLAND_STONE);
		dropSelf(ModBlocks.ISLAND_STONE_BRICKS);
		dropWhenSilkTouch(ModBlocks.SEA_GLASS);
		dropSelf(ModBlocks.QUARTZITE);
		dropSelf(ModBlocks.POLISHED_QUARTZITE);
		dropWhenSilkTouch(ModBlocks.CAVE_CRYSTAL);
	}
}

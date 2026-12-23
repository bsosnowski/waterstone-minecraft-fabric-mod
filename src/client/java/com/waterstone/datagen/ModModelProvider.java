package com.waterstone.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

import com.waterstone.registry.ModBlocks;
import com.waterstone.registry.ModItems;

public class ModModelProvider extends FabricModelProvider {
	public ModModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators generators) {
		generators.createTrivialCube(ModBlocks.ISLAND_STONE);
		generators.createTrivialCube(ModBlocks.ISLAND_STONE_BRICKS);
		generators.createTrivialCube(ModBlocks.SEA_GLASS);
		generators.createTrivialCube(ModBlocks.QUARTZITE);
		generators.createTrivialCube(ModBlocks.POLISHED_QUARTZITE);
		generators.createTrivialCube(ModBlocks.CAVE_CRYSTAL);
		portal(generators, ModBlocks.SKY_SEA_PORTAL);
		portal(generators, ModBlocks.STONE_REACH_PORTAL);
	}

	/** Same layout as the vanilla nether portal; the _ns/_ew models are hand-written in src/main/resources. */
	private static void portal(BlockModelGenerators generators, Block block) {
		generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
				PropertyDispatch.initial(BlockStateProperties.HORIZONTAL_AXIS)
						.select(Direction.Axis.X, BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(block, "_ns")))
						.select(Direction.Axis.Z, BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(block, "_ew")))));
	}

	@Override
	public void generateItemModels(ItemModelGenerators generators) {
		generators.generateFlatItem(ModItems.TIDE_KEY, ModelTemplates.FLAT_HANDHELD_ITEM);
		generators.generateFlatItem(ModItems.STONE_KEY, ModelTemplates.FLAT_HANDHELD_ITEM);
	}
}

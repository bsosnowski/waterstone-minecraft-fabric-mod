package com.waterstone.registry;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import com.waterstone.WaterStone;
import com.waterstone.portal.PortalType;
import com.waterstone.portal.WaterstonePortalBlock;

public final class ModBlocks {
	// --- Sky Sea ---
	public static final Block ISLAND_STONE = register("island_stone", Block::new, BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_LIGHT_BLUE)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(1.5F, 6.0F));
	public static final Block ISLAND_STONE_BRICKS = register("island_stone_bricks", Block::new,
			BlockBehaviour.Properties.ofFullCopy(ISLAND_STONE));
	public static final Block SEA_GLASS = register("sea_glass", TransparentBlock::new, BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_CYAN)
			.instrument(NoteBlockInstrument.HAT)
			.strength(0.3F)
			.sound(BlockSoundSets.GLASS)
			.noOcclusion()
			.isValidSpawn(Blocks::never)
			.isRedstoneConductor(Blocks::never)
			.isSuffocating(Blocks::never));

	// --- Stone Reach ---
	public static final Block QUARTZITE = register("quartzite", Block::new, BlockBehaviour.Properties.of()
			.mapColor(MapColor.QUARTZ)
			.instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops()
			.strength(1.8F, 6.0F)
			.sound(BlockSoundSets.CALCITE));
	public static final Block POLISHED_QUARTZITE = register("polished_quartzite", Block::new,
			BlockBehaviour.Properties.ofFullCopy(QUARTZITE));
	public static final Block CAVE_CRYSTAL = register("cave_crystal", Block::new, BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_LIGHT_GREEN)
			.strength(1.5F)
			.sound(BlockSoundSets.AMETHYST_BLOCK)
			.lightLevel(state -> 10)
			.requiresCorrectToolForDrops());

	// --- Portals (no block items) ---
	public static final Block SKY_SEA_PORTAL = register("sky_sea_portal",
			p -> new WaterstonePortalBlock(p, PortalType.SKY_SEA), portalProperties(MapColor.COLOR_CYAN));
	public static final Block STONE_REACH_PORTAL = register("stone_reach_portal",
			p -> new WaterstonePortalBlock(p, PortalType.STONE_REACH), portalProperties(MapColor.STONE));

	private static BlockBehaviour.Properties portalProperties(MapColor color) {
		return BlockBehaviour.Properties.of()
				.mapColor(color)
				.noCollision()
				.strength(-1.0F)
				.sound(BlockSoundSets.GLASS)
				.lightLevel(state -> 11)
				.pushReaction(PushReaction.IMMOVEABLE)
				.noLootTable();
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, WaterStone.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
		// Static initializer does the work; called from the mod entrypoint to force class loading.
	}

	private ModBlocks() {
	}
}

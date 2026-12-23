package com.waterstone.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import com.waterstone.WaterStone;

public final class ModTags {
	/** Blocks accepted as a Sky Sea portal frame (prismarine family by default). */
	public static final TagKey<Block> SKY_SEA_PORTAL_FRAME = block("sky_sea_portal_frame");
	/** Blocks accepted as a Stone Reach portal frame (chiseled stone bricks / deepslate by default). */
	public static final TagKey<Block> STONE_REACH_PORTAL_FRAME = block("stone_reach_portal_frame");

	private static TagKey<Block> block(String path) {
		return TagKey.create(Registries.BLOCK, WaterStone.id(path));
	}

	private ModTags() {
	}
}

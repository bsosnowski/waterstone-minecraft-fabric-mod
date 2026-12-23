package com.waterstone.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import com.waterstone.WaterStone;

/**
 * Keys of the data-driven dimensions defined in {@code data/waterstone/dimension/*.json}.
 */
public final class ModDimensions {
	public static final ResourceKey<Level> SKY_SEA = ResourceKey.create(Registries.DIMENSION, WaterStone.id("sky_sea"));
	public static final ResourceKey<Level> STONE_REACH = ResourceKey.create(Registries.DIMENSION, WaterStone.id("stone_reach"));

	private ModDimensions() {
	}
}

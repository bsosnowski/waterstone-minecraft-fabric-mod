package com.waterstone.portal;

import java.util.function.Supplier;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.waterstone.registry.ModBlocks;
import com.waterstone.registry.ModTags;
import com.waterstone.world.ModDimensions;

/**
 * Everything that differs between the two portals: where they lead, what their frame is made of,
 * and how they look and sound. Both portal blocks, both keys and the portal forcer are driven by this.
 */
public enum PortalType implements StringRepresentable {
	SKY_SEA("sky_sea", ModDimensions.SKY_SEA, ModTags.SKY_SEA_PORTAL_FRAME,
			() -> Blocks.PRISMARINE_BRICKS.defaultBlockState(), ParticleTypes.GLOW, SoundEvents.CONDUIT_ACTIVATE, 1.3F, 24),
	STONE_REACH("stone_reach", ModDimensions.STONE_REACH, ModTags.STONE_REACH_PORTAL_FRAME,
			() -> Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), ParticleTypes.WHITE_ASH, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.6F, 16);

	private final String name;
	private final ResourceKey<Level> dimension;
	private final TagKey<Block> frameTag;
	private final Supplier<BlockState> generatedFrame;
	private final ParticleOptions particle;
	private final SoundEvent igniteSound;
	private final float ambientPitch;
	private final int createSearchRadius;

	PortalType(String name, ResourceKey<Level> dimension, TagKey<Block> frameTag, Supplier<BlockState> generatedFrame,
			ParticleOptions particle, SoundEvent igniteSound, float ambientPitch, int createSearchRadius) {
		this.name = name;
		this.dimension = dimension;
		this.frameTag = frameTag;
		this.generatedFrame = generatedFrame;
		this.particle = particle;
		this.igniteSound = igniteSound;
		this.ambientPitch = ambientPitch;
		this.createSearchRadius = createSearchRadius;
	}

	@Override
	public String getSerializedName() {
		return this.name;
	}

	/** The dimension this portal leads to. */
	public ResourceKey<Level> dimension() {
		return this.dimension;
	}

	/** Inside the portal's own dimension it leads back to the Overworld; anywhere else it leads into the dimension. */
	public ResourceKey<Level> destinationFrom(ResourceKey<Level> current) {
		return current == this.dimension ? Level.OVERWORLD : this.dimension;
	}

	public Block portalBlock() {
		return this == SKY_SEA ? ModBlocks.SKY_SEA_PORTAL : ModBlocks.STONE_REACH_PORTAL;
	}

	public boolean isFrame(BlockState state) {
		return state.is(this.frameTag);
	}

	/** Frame block used when the game has to build an exit portal itself. */
	public BlockState generatedFrame() {
		return this.generatedFrame.get();
	}

	public ParticleOptions particle() {
		return this.particle;
	}

	public SoundEvent igniteSound() {
		return this.igniteSound;
	}

	public float ambientPitch() {
		return this.ambientPitch;
	}

	public int createSearchRadius() {
		return this.createSearchRadius;
	}

	public static PortalType byName(String name) {
		for (PortalType type : values()) {
			if (type.name.equals(name)) {
				return type;
			}
		}
		return null;
	}
}

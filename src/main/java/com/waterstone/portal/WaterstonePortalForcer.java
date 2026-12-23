package com.waterstone.portal;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.BlockUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;

import com.waterstone.world.ModDimensions;

/**
 * Finds or builds the exit portal in the destination level. Lookup uses {@link PortalLinkData} instead of
 * vanilla POI; building is adapted from vanilla {@code PortalForcer#createPortal} with our frame and portal blocks.
 */
public final class WaterstonePortalForcer {
	/** Portals within this many blocks (horizontally) of the arrival point are reused. */
	public static final int LINK_RADIUS = 64;

	private final ServerLevel level;
	private final PortalType type;

	public WaterstonePortalForcer(ServerLevel level, PortalType type) {
		this.level = level;
		this.type = type;
	}

	public Optional<BlockPos> findClosestPortalPosition(BlockPos approximateExit, WorldBorder border) {
		PortalLinkData data = PortalLinkData.get(this.level);
		List<BlockPos> positions = data.positions(this.type);
		BlockPos best = null;
		boolean changed = false;
		for (Iterator<BlockPos> it = positions.iterator(); it.hasNext(); ) {
			BlockPos pos = it.next();
			if (Math.abs(pos.getX() - approximateExit.getX()) > LINK_RADIUS || Math.abs(pos.getZ() - approximateExit.getZ()) > LINK_RADIUS
					|| !border.isWithinBounds(pos)) {
				continue;
			}
			// getBlockState loads the chunk if needed, like vanilla's PoiManager#ensureLoadedAndValid.
			if (!this.level.getBlockState(pos).is(this.type.portalBlock())) {
				it.remove();
				changed = true;
				continue;
			}
			if (best == null || COMPARATOR(approximateExit).compare(pos, best) < 0) {
				best = pos;
			}
		}
		if (changed) {
			data.setDirty();
		}
		return Optional.ofNullable(best);
	}

	private static Comparator<BlockPos> COMPARATOR(BlockPos target) {
		return Comparator.<BlockPos>comparingDouble(p -> p.distSqr(target)).thenComparingInt(Vec3i::getY);
	}

	public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos origin, Direction.Axis portalAxis) {
		Direction direction = Direction.get(Direction.AxisDirection.POSITIVE, portalAxis);
		double closestFullDistanceSqr = -1.0;
		BlockPos closestFullPosition = null;
		double closestPartialDistanceSqr = -1.0;
		BlockPos closestPartialPosition = null;
		WorldBorder worldBorder = this.level.getWorldBorder();
		int maxPlaceableY = Math.min(this.level.getMaxY(), this.level.getMinY() + this.level.getLogicalHeight() - 1);
		BlockPos.MutableBlockPos mutable = origin.mutable();

		for (BlockPos.MutableBlockPos columnPos : BlockPos.spiralAround(origin, this.type.createSearchRadius(), Direction.EAST, Direction.SOUTH)) {
			int height = Math.min(maxPlaceableY, this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, columnPos.getX(), columnPos.getZ()));
			if (worldBorder.isWithinBounds(columnPos) && worldBorder.isWithinBounds(columnPos.move(direction, 1))) {
				columnPos.move(direction.getOpposite(), 1);

				for (int y = height; y >= this.level.getMinY(); y--) {
					columnPos.setY(y);
					if (this.canPortalReplaceBlock(columnPos)) {
						int firstEmptyY = y;

						while (y > this.level.getMinY() && this.canPortalReplaceBlock(columnPos.move(Direction.DOWN))) {
							y--;
						}

						if (y + 4 <= maxPlaceableY) {
							int deltaY = firstEmptyY - y;
							if (deltaY <= 0 || deltaY >= 3) {
								columnPos.setY(y);
								if (this.canHostFrame(columnPos, mutable, direction, 0)) {
									double distance = origin.distSqr(columnPos);
									if (this.canHostFrame(columnPos, mutable, direction, -1)
											&& this.canHostFrame(columnPos, mutable, direction, 1)
											&& (closestFullDistanceSqr == -1.0 || closestFullDistanceSqr > distance)) {
										closestFullDistanceSqr = distance;
										closestFullPosition = columnPos.immutable();
									}

									if (closestFullDistanceSqr == -1.0 && (closestPartialDistanceSqr == -1.0 || closestPartialDistanceSqr > distance)) {
										closestPartialDistanceSqr = distance;
										closestPartialPosition = columnPos.immutable();
									}
								}
							}
						}
					}
				}
			}
		}

		if (closestFullDistanceSqr == -1.0 && closestPartialDistanceSqr != -1.0) {
			closestFullPosition = closestPartialPosition;
			closestFullDistanceSqr = closestPartialDistanceSqr;
		}

		BlockState frame = this.type.generatedFrame();
		if (closestFullDistanceSqr == -1.0) {
			// Nowhere to stand: build a small platform. In the Sky Sea it floats on the water surface.
			int minStartY = Math.max(this.level.getMinY() + 1, 70);
			int maxStartY = maxPlaceableY - 9;
			if (maxStartY < minStartY) {
				return Optional.empty();
			}

			int startY = this.level.dimension() == ModDimensions.SKY_SEA
					? this.level.getSeaLevel() + 1
					: Math.clamp(origin.getY(), minStartY, maxStartY);
			closestFullPosition = new BlockPos(origin.getX() - direction.getStepX(), startY, origin.getZ() - direction.getStepZ()).immutable();
			closestFullPosition = worldBorder.clampToBounds(closestFullPosition);
			Direction clockWise = direction.getClockWise();

			for (int box = -1; box < 2; box++) {
				for (int width = 0; width < 2; width++) {
					for (int height = -1; height < 3; height++) {
						BlockState blockState = height < 0 ? frame : Blocks.AIR.defaultBlockState();
						mutable.setWithOffset(closestFullPosition, width * direction.getStepX() + box * clockWise.getStepX(), height,
								width * direction.getStepZ() + box * clockWise.getStepZ());
						this.level.setBlockAndUpdate(mutable, blockState);
					}
				}
			}
		}

		for (int width = -1; width < 3; width++) {
			for (int height = -1; height < 4; height++) {
				if (width == -1 || width == 2 || height == -1 || height == 3) {
					mutable.setWithOffset(closestFullPosition, width * direction.getStepX(), height, width * direction.getStepZ());
					this.level.setBlockAndUpdate(mutable, frame);
				}
			}
		}

		BlockState portalState = this.type.portalBlock().defaultBlockState().setValue(WaterstonePortalBlock.AXIS, portalAxis);
		for (int width = 0; width < 2; width++) {
			for (int height = 0; height < 3; height++) {
				mutable.setWithOffset(closestFullPosition, width * direction.getStepX(), height, width * direction.getStepZ());
				this.level.setBlock(mutable, portalState, 18);
			}
		}

		PortalLinkData.get(this.level).add(this.type, closestFullPosition);
		return Optional.of(new BlockUtil.FoundRectangle(closestFullPosition.immutable(), 2, 3));
	}

	private boolean canPortalReplaceBlock(BlockPos.MutableBlockPos pos) {
		BlockState blockState = this.level.getBlockState(pos);
		return blockState.canBeReplaced() && blockState.getFluidState().isEmpty();
	}

	private boolean canHostFrame(BlockPos origin, BlockPos.MutableBlockPos mutable, Direction direction, int offset) {
		Direction clockWise = direction.getClockWise();

		for (int width = -1; width < 3; width++) {
			for (int height = -1; height < 4; height++) {
				mutable.setWithOffset(origin, direction.getStepX() * width + clockWise.getStepX() * offset, height,
						direction.getStepZ() * width + clockWise.getStepZ() * offset);
				if (height < 0 && !this.level.getBlockState(mutable).isSolid()) {
					return false;
				}

				if (height >= 0 && !this.canPortalReplaceBlock(mutable)) {
					return false;
				}
			}
		}

		return true;
	}
}

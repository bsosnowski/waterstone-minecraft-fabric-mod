package com.waterstone.portal;

import java.util.Optional;
import java.util.function.Predicate;

import org.apache.commons.lang3.mutable.MutableInt;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Detects a rectangular portal frame. Adapted from vanilla {@code PortalShape}, which only accepts the
 * nether portal frame tag; here the frame and the portal block come from a {@link PortalType}.
 * Interior: 2..21 wide, 3..21 tall, vertical, along the X or Z axis.
 */
public final class WaterstonePortalShape {
	public static final int MIN_WIDTH = 2;
	public static final int MAX_WIDTH = 21;
	public static final int MIN_HEIGHT = 3;
	public static final int MAX_HEIGHT = 21;

	private final PortalType type;
	private final Direction.Axis axis;
	private final Direction rightDir;
	private final int numPortalBlocks;
	private final BlockPos bottomLeft;
	private final int height;
	private final int width;

	private WaterstonePortalShape(PortalType type, Direction.Axis axis, int portalBlockCount, Direction rightDir, BlockPos bottomLeft, int width, int height) {
		this.type = type;
		this.axis = axis;
		this.numPortalBlocks = portalBlockCount;
		this.rightDir = rightDir;
		this.bottomLeft = bottomLeft;
		this.width = width;
		this.height = height;
	}

	/** A complete, still empty frame around {@code pos}, trying {@code preferredAxis} first. */
	public static Optional<WaterstonePortalShape> findEmptyPortalShape(LevelAccessor level, BlockPos pos, Direction.Axis preferredAxis, PortalType type) {
		return findPortalShape(level, pos, shape -> shape.isValid() && shape.numPortalBlocks == 0, preferredAxis, type);
	}

	public static Optional<WaterstonePortalShape> findPortalShape(LevelAccessor level, BlockPos pos, Predicate<WaterstonePortalShape> isValid,
			Direction.Axis preferredAxis, PortalType type) {
		Optional<WaterstonePortalShape> firstAxis = Optional.of(findAnyShape(level, pos, preferredAxis, type)).filter(isValid);
		if (firstAxis.isPresent()) {
			return firstAxis;
		}

		Direction.Axis otherAxis = preferredAxis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
		return Optional.of(findAnyShape(level, pos, otherAxis, type)).filter(isValid);
	}

	public static WaterstonePortalShape findAnyShape(BlockGetter level, BlockPos pos, Direction.Axis axis, PortalType type) {
		Direction rightDir = axis == Direction.Axis.X ? Direction.WEST : Direction.SOUTH;
		BlockPos bottomLeft = calculateBottomLeft(level, rightDir, pos, type);
		if (bottomLeft == null) {
			return new WaterstonePortalShape(type, axis, 0, rightDir, pos, 0, 0);
		}

		int width = calculateWidth(level, bottomLeft, rightDir, type);
		if (width == 0) {
			return new WaterstonePortalShape(type, axis, 0, rightDir, bottomLeft, 0, 0);
		}

		MutableInt portalBlockCount = new MutableInt();
		int height = calculateHeight(level, bottomLeft, rightDir, width, portalBlockCount, type);
		return new WaterstonePortalShape(type, axis, portalBlockCount.intValue(), rightDir, bottomLeft, width, height);
	}

	private static @Nullable BlockPos calculateBottomLeft(BlockGetter level, Direction rightDir, BlockPos pos, PortalType type) {
		int minY = Math.max(level.getMinY(), pos.getY() - MAX_HEIGHT);

		while (pos.getY() > minY && isEmpty(level.getBlockState(pos.below()), type)) {
			pos = pos.below();
		}

		Direction leftDir = rightDir.getOpposite();
		int edge = getDistanceUntilEdgeAboveFrame(level, pos, leftDir, type) - 1;
		return edge < 0 ? null : pos.relative(leftDir, edge);
	}

	private static int calculateWidth(BlockGetter level, BlockPos bottomLeft, Direction rightDir, PortalType type) {
		int width = getDistanceUntilEdgeAboveFrame(level, bottomLeft, rightDir, type);
		return width >= MIN_WIDTH && width <= MAX_WIDTH ? width : 0;
	}

	private static int getDistanceUntilEdgeAboveFrame(BlockGetter level, BlockPos pos, Direction direction, PortalType type) {
		BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();

		for (int width = 0; width <= MAX_WIDTH; width++) {
			blockPos.set(pos).move(direction, width);
			BlockState blockState = level.getBlockState(blockPos);
			if (!isEmpty(blockState, type)) {
				if (type.isFrame(blockState)) {
					return width;
				}
				break;
			}

			BlockState belowState = level.getBlockState(blockPos.move(Direction.DOWN));
			if (!type.isFrame(belowState)) {
				break;
			}
		}

		return 0;
	}

	private static int calculateHeight(BlockGetter level, BlockPos bottomLeft, Direction rightDir, int width, MutableInt portalBlockCount, PortalType type) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int height = getDistanceUntilTop(level, bottomLeft, rightDir, pos, width, portalBlockCount, type);
		return height >= MIN_HEIGHT && height <= MAX_HEIGHT && hasTopFrame(level, bottomLeft, rightDir, pos, width, height, type) ? height : 0;
	}

	private static boolean hasTopFrame(BlockGetter level, BlockPos bottomLeft, Direction rightDir, BlockPos.MutableBlockPos pos, int width, int height,
			PortalType type) {
		for (int i = 0; i < width; i++) {
			BlockPos.MutableBlockPos framePos = pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, i);
			if (!type.isFrame(level.getBlockState(framePos))) {
				return false;
			}
		}

		return true;
	}

	private static int getDistanceUntilTop(BlockGetter level, BlockPos bottomLeft, Direction rightDir, BlockPos.MutableBlockPos pos, int width,
			MutableInt portalBlockCount, PortalType type) {
		for (int height = 0; height < MAX_HEIGHT; height++) {
			pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, -1);
			if (!type.isFrame(level.getBlockState(pos))) {
				return height;
			}

			pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, width);
			if (!type.isFrame(level.getBlockState(pos))) {
				return height;
			}

			for (int i = 0; i < width; i++) {
				pos.set(bottomLeft).move(Direction.UP, height).move(rightDir, i);
				BlockState state = level.getBlockState(pos);
				if (!isEmpty(state, type)) {
					return height;
				}

				if (state.is(type.portalBlock())) {
					portalBlockCount.increment();
				}
			}
		}

		return MAX_HEIGHT;
	}

	private static boolean isEmpty(BlockState state, PortalType type) {
		return state.isAir() || state.is(type.portalBlock());
	}

	public boolean isValid() {
		return this.width >= MIN_WIDTH && this.width <= MAX_WIDTH && this.height >= MIN_HEIGHT && this.height <= MAX_HEIGHT;
	}

	public boolean isComplete() {
		return this.isValid() && this.numPortalBlocks == this.width * this.height;
	}

	public void createPortalBlocks(LevelAccessor level) {
		BlockState portalState = this.type.portalBlock().defaultBlockState().setValue(WaterstonePortalBlock.AXIS, this.axis);
		BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1))
				.forEach(pos -> level.setBlock(pos, portalState, 18));
	}

	public BlockPos bottomLeft() {
		return this.bottomLeft;
	}

	public Direction.Axis axis() {
		return this.axis;
	}

	public int width() {
		return this.width;
	}

	public int height() {
		return this.height;
	}
}

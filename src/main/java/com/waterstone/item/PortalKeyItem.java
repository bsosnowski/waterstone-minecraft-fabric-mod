package com.waterstone.item;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import com.waterstone.portal.PortalLinkData;
import com.waterstone.portal.PortalType;
import com.waterstone.portal.WaterstonePortalShape;

/**
 * Right-click a frame block from inside the frame to fill it with a portal. Costs one durability.
 */
public class PortalKeyItem extends Item {
	private final PortalType type;

	public PortalKeyItem(Item.Properties properties, PortalType type) {
		super(properties);
		this.type = type;
	}

	public PortalType portalType() {
		return this.type;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos clicked = context.getClickedPos();
		if (!this.type.isFrame(level.getBlockState(clicked))) {
			return InteractionResult.PASS;
		}

		BlockPos inside = clicked.relative(context.getClickedFace());
		Direction.Axis preferredAxis = context.getHorizontalDirection().getCounterClockWise().getAxis();
		Optional<WaterstonePortalShape> shape = WaterstonePortalShape.findEmptyPortalShape(level, inside, preferredAxis, this.type);
		Player player = context.getPlayer();
		if (shape.isEmpty()) {
			if (player != null && !level.isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.waterstone.portal_frame_incomplete"));
			}
			return InteractionResult.FAIL;
		}

		if (level instanceof ServerLevel serverLevel) {
			WaterstonePortalShape portal = shape.get();
			portal.createPortalBlocks(serverLevel);
			PortalLinkData.get(serverLevel).add(this.type, portal.bottomLeft());
			serverLevel.playSound(null, inside, this.type.igniteSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
			serverLevel.gameEvent(player, GameEvent.BLOCK_PLACE, inside);
			if (player != null) {
				context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
			}
		}

		return InteractionResult.SUCCESS;
	}
}

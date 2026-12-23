package com.waterstone.portal;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import com.waterstone.WaterStone;

/**
 * Remembers where Water &amp; Stone portals are in one level, so a return trip lands in the portal the
 * player came through instead of building a new one. Stored per level in {@code data/waterstone/portals.dat}.
 * Positions are a portal's bottom corner; entries whose block is gone are pruned on lookup.
 */
public final class PortalLinkData extends SavedData {
	private static final Codec<PortalLinkData> CODEC = Codec.unboundedMap(Codec.STRING, BlockPos.CODEC.listOf())
			.xmap(PortalLinkData::fromSerialized, PortalLinkData::toSerialized);

	// DataFixTypes = null: Fabric API skips datafixing for modded saved data.
	public static final SavedDataType<PortalLinkData> TYPE = new SavedDataType<>(WaterStone.id("portals"), PortalLinkData::new, CODEC, null);

	private final Map<PortalType, List<BlockPos>> portals = new EnumMap<>(PortalType.class);

	public PortalLinkData() {
	}

	public static PortalLinkData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(TYPE);
	}

	/** Live, mutable view; call {@link #setDirty()} after changing it. */
	public List<BlockPos> positions(PortalType type) {
		return this.portals.computeIfAbsent(type, t -> new ArrayList<>());
	}

	public void add(PortalType type, BlockPos pos) {
		List<BlockPos> list = this.positions(type);
		BlockPos immutable = pos.immutable();
		if (!list.contains(immutable)) {
			list.add(immutable);
			this.setDirty();
		}
	}

	public void remove(PortalType type, BlockPos pos) {
		if (this.positions(type).remove(pos)) {
			this.setDirty();
		}
	}

	private static PortalLinkData fromSerialized(Map<String, List<BlockPos>> map) {
		PortalLinkData data = new PortalLinkData();
		map.forEach((name, list) -> {
			PortalType type = PortalType.byName(name);
			if (type != null) {
				data.positions(type).addAll(list);
			} else {
				WaterStone.LOGGER.warn("Ignoring saved portals of unknown type '{}'", name);
			}
		});
		return data;
	}

	private Map<String, List<BlockPos>> toSerialized() {
		Map<String, List<BlockPos>> map = new java.util.HashMap<>();
		this.portals.forEach((type, list) -> {
			if (!list.isEmpty()) {
				map.put(type.getSerializedName(), List.copyOf(list));
			}
		});
		return map;
	}
}

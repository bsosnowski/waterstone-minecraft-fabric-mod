package com.waterstone.registry;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;

import com.waterstone.WaterStone;
import com.waterstone.item.PortalKeyItem;
import com.waterstone.portal.PortalType;

public final class ModItems {
	public static final Item ISLAND_STONE = block(ModBlocks.ISLAND_STONE);
	public static final Item ISLAND_STONE_BRICKS = block(ModBlocks.ISLAND_STONE_BRICKS);
	public static final Item SEA_GLASS = block(ModBlocks.SEA_GLASS);
	public static final Item QUARTZITE = block(ModBlocks.QUARTZITE);
	public static final Item POLISHED_QUARTZITE = block(ModBlocks.POLISHED_QUARTZITE);
	public static final Item CAVE_CRYSTAL = block(ModBlocks.CAVE_CRYSTAL);

	public static final Item TIDE_KEY = register("tide_key",
			p -> new PortalKeyItem(p, PortalType.SKY_SEA), new Item.Properties().durability(16).rarity(Rarity.UNCOMMON));
	public static final Item STONE_KEY = register("stone_key",
			p -> new PortalKeyItem(p, PortalType.STONE_REACH), new Item.Properties().durability(16).rarity(Rarity.UNCOMMON));

	private static Item block(Block block) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BuiltInRegistries.BLOCK.getKey(block));
		Item item = new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix());
		((BlockItem) item).registerBlocks(Item.BY_BLOCK, item);
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, WaterStone.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	public static void init() {
	}

	private ModItems() {
	}
}

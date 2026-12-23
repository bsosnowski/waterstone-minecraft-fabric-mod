package com.waterstone.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import com.waterstone.WaterStone;

public final class ModCreativeTab {
	public static final ResourceKey<CreativeModeTab> KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, WaterStone.id("main"));

	public static void init() {
		CreativeModeTab tab = FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.waterstone.main"))
				.icon(() -> new ItemStack(ModItems.TIDE_KEY))
				.displayItems((parameters, output) -> {
					output.accept(ModItems.TIDE_KEY);
					output.accept(ModItems.STONE_KEY);
					output.accept(ModItems.ISLAND_STONE);
					output.accept(ModItems.ISLAND_STONE_BRICKS);
					output.accept(ModItems.SEA_GLASS);
					output.accept(ModItems.QUARTZITE);
					output.accept(ModItems.POLISHED_QUARTZITE);
					output.accept(ModItems.CAVE_CRYSTAL);
				})
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, KEY, tab);
	}

	private ModCreativeTab() {
	}
}

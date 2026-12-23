package com.waterstone;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

import com.waterstone.registry.ModBlocks;
import com.waterstone.registry.ModCreativeTab;
import com.waterstone.registry.ModItems;

public class WaterStone implements ModInitializer {
	public static final String MOD_ID = "waterstone";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		ModItems.init();
		ModCreativeTab.init();
		LOGGER.info("Water & Stone initialized");
	}
}

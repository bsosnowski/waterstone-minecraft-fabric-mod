package com.waterstone.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * {@code ./gradlew runDatagen} writes block/item models, loot tables, recipes and translations to
 * {@code src/main/generated}. Worldgen and tags are hand-written in {@code src/main/resources}.
 */
public class WaterStoneDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ModModelProvider::new);
		pack.addProvider(ModBlockLootProvider::new);
		pack.addProvider(ModRecipeProvider::new);
		pack.addProvider(ModLanguageProviders.English::new);
		pack.addProvider(ModLanguageProviders.Polish::new);
	}
}

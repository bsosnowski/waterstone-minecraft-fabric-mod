package com.waterstone.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;

import com.waterstone.registry.ModBlocks;
import com.waterstone.registry.ModItems;

public final class ModLanguageProviders {
	public static class English extends FabricLanguageProvider {
		public English(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, "en_us", registries);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder t) {
			t.add("itemGroup.waterstone.main", "Water & Stone");
			t.add(ModItems.TIDE_KEY, "Tide Key");
			t.add(ModItems.STONE_KEY, "Stone Key");
			t.add(ModBlocks.ISLAND_STONE, "Island Stone");
			t.add(ModBlocks.ISLAND_STONE_BRICKS, "Island Stone Bricks");
			t.add(ModBlocks.SEA_GLASS, "Sea Glass");
			t.add(ModBlocks.QUARTZITE, "Quartzite");
			t.add(ModBlocks.POLISHED_QUARTZITE, "Polished Quartzite");
			t.add(ModBlocks.CAVE_CRYSTAL, "Cave Crystal");
			t.add(ModBlocks.SKY_SEA_PORTAL, "Sky Sea Portal");
			t.add(ModBlocks.STONE_REACH_PORTAL, "Stone Reach Portal");
			t.add("message.waterstone.portal_frame_incomplete", "The portal frame is incomplete");
			t.add("biome.waterstone.sky_sea_islands", "Sky Islands");
			t.add("biome.waterstone.sky_sea_ocean", "Sky Sea");
			t.add("biome.waterstone.sky_sea_reef", "Sky Reef");
			t.add("biome.waterstone.stone_peaks", "Stone Peaks");
			t.add("biome.waterstone.gravel_canyons", "Gravel Canyons");
			t.add("biome.waterstone.tuff_badlands", "Tuff Badlands");
			t.add("biome.waterstone.crystal_caverns", "Crystal Caverns");
			t.add("advancements.waterstone.enter_sky_sea.title", "Above the Tide");
			t.add("advancements.waterstone.enter_sky_sea.description", "Light a prismarine portal with a Tide Key and enter the Sky Sea");
			t.add("advancements.waterstone.enter_stone_reach.title", "Set in Stone");
			t.add("advancements.waterstone.enter_stone_reach.description", "Light a chiseled stone portal with a Stone Key and enter the Stone Reach");
		}
	}

	public static class Polish extends FabricLanguageProvider {
		public Polish(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, "pl_pl", registries);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder t) {
			t.add("itemGroup.waterstone.main", "Woda i Kamień");
			t.add(ModItems.TIDE_KEY, "Klucz Przypływu");
			t.add(ModItems.STONE_KEY, "Klucz Skały");
			t.add(ModBlocks.ISLAND_STONE, "Kamień wyspowy");
			t.add(ModBlocks.ISLAND_STONE_BRICKS, "Cegły z kamienia wyspowego");
			t.add(ModBlocks.SEA_GLASS, "Szkło morskie");
			t.add(ModBlocks.QUARTZITE, "Kwarcyt");
			t.add(ModBlocks.POLISHED_QUARTZITE, "Polerowany kwarcyt");
			t.add(ModBlocks.CAVE_CRYSTAL, "Kryształ jaskiniowy");
			t.add(ModBlocks.SKY_SEA_PORTAL, "Portal Podniebnego Morza");
			t.add(ModBlocks.STONE_REACH_PORTAL, "Portal Kamiennych Rubieży");
			t.add("message.waterstone.portal_frame_incomplete", "Rama portalu jest niekompletna");
			t.add("biome.waterstone.sky_sea_islands", "Podniebne Wyspy");
			t.add("biome.waterstone.sky_sea_ocean", "Podniebne Morze");
			t.add("biome.waterstone.sky_sea_reef", "Podniebna Rafa");
			t.add("biome.waterstone.stone_peaks", "Kamienne Szczyty");
			t.add("biome.waterstone.gravel_canyons", "Żwirowe Kaniony");
			t.add("biome.waterstone.tuff_badlands", "Tufowe Pustkowia");
			t.add("biome.waterstone.crystal_caverns", "Kryształowe Jaskinie");
			t.add("advancements.waterstone.enter_sky_sea.title", "Ponad przypływem");
			t.add("advancements.waterstone.enter_sky_sea.description", "Zapal portal z pryzmarynu Kluczem Przypływu i wejdź do Podniebnego Morza");
			t.add("advancements.waterstone.enter_stone_reach.title", "Wykute w kamieniu");
			t.add("advancements.waterstone.enter_stone_reach.description", "Zapal portal z rzeźbionych kamiennych cegieł Kluczem Skały i wejdź do Kamiennych Rubieży");
		}
	}

	private ModLanguageProviders() {
	}
}

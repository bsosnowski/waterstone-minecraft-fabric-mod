package com.waterstone.datagen;

import java.util.concurrent.CompletableFuture;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;

import com.waterstone.registry.ModItems;

public class ModRecipeProvider extends FabricRecipeProvider {
	public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipeContext,
			BootstrapContext<Advancement> advancementContext) {
		return new RecipeProvider(recipeContext, advancementContext) {
			@Override
			public void buildRecipes() {
				// Keys: the way into each dimension.
				shaped(RecipeCategory.TOOLS, ModItems.TIDE_KEY)
						.pattern(" C ")
						.pattern("SNS")
						.pattern(" S ")
						.define('C', Items.PRISMARINE_CRYSTALS)
						.define('S', Items.PRISMARINE_SHARD)
						.define('N', Items.NAUTILUS_SHELL)
						.unlockedBy(getHasName(Items.NAUTILUS_SHELL), has(Items.NAUTILUS_SHELL))
						.save(output);
				shaped(RecipeCategory.TOOLS, ModItems.STONE_KEY)
						.pattern(" A ")
						.pattern("IDI")
						.pattern(" I ")
						.define('A', Items.AMETHYST_SHARD)
						.define('I', Items.IRON_INGOT)
						.define('D', Items.COBBLED_DEEPSLATE)
						.unlockedBy(getHasName(Items.AMETHYST_SHARD), has(Items.AMETHYST_SHARD))
						.save(output);

				// Building blocks.
				polished(RecipeCategory.BUILDING_BLOCKS, ModItems.ISLAND_STONE_BRICKS, ModItems.ISLAND_STONE);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ModItems.ISLAND_STONE_BRICKS, ModItems.ISLAND_STONE);
				polished(RecipeCategory.BUILDING_BLOCKS, ModItems.POLISHED_QUARTZITE, ModItems.QUARTZITE);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ModItems.POLISHED_QUARTZITE, ModItems.QUARTZITE);
				shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.SEA_GLASS, 8)
						.pattern("GGG")
						.pattern("GCG")
						.pattern("GGG")
						.define('G', Items.GLASS)
						.define('C', Items.PRISMARINE_CRYSTALS)
						.unlockedBy(getHasName(Items.PRISMARINE_CRYSTALS), has(Items.PRISMARINE_CRYSTALS))
						.save(output);
			}
		};
	}

	@Override
	public String getName() {
		return "Water & Stone recipes";
	}
}

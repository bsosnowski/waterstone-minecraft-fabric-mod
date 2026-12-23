package com.waterstone.test;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.BlockUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.waterstone.WaterStone;
import com.waterstone.portal.PortalLinkData;
import com.waterstone.portal.PortalType;
import com.waterstone.portal.WaterstonePortalBlock;
import com.waterstone.portal.WaterstonePortalForcer;
import com.waterstone.registry.ModBlocks;
import com.waterstone.registry.ModItems;
import com.waterstone.world.ModDimensions;

/**
 * Server game tests, run by {@code ./gradlew build} (or {@code runGameTest}). The test world includes our
 * datapack dimensions thanks to {@code GameTestServerMixin}.
 *
 * <p>Frames are built along the X axis at z = 2: outer ring x 1..4, y 1..5; interior x 2..3, y 2..4.
 */
public class WaterStoneGameTest {
	private static final int Z = 2;

	@GameTest
	public void dimensionsAreLoaded(GameTestHelper helper) {
		helper.assertTrue(helper.getLevel().getServer().getLevel(ModDimensions.SKY_SEA) != null, "Sky Sea dimension missing");
		helper.assertTrue(helper.getLevel().getServer().getLevel(ModDimensions.STONE_REACH) != null, "Stone Reach dimension missing");
		helper.succeed();
	}

	@GameTest
	public void dataIsLoaded(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		for (String id : new String[] {"story/enter_sky_sea", "story/enter_stone_reach"}) {
			helper.assertTrue(server.getAdvancements().get(WaterStone.id(id)) != null, "Advancement missing: " + id);
		}
		for (String id : new String[] {"tide_key", "stone_key", "sea_glass", "island_stone_bricks", "polished_quartzite"}) {
			helper.assertTrue(server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, WaterStone.id(id))).isPresent(),
					"Recipe missing: " + id);
		}
		for (String id : new String[] {"island_stone", "sea_glass", "cave_crystal"}) {
			ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, WaterStone.id("blocks/" + id));
			helper.assertTrue(server.reloadableRegistries().getLootTable(key) != LootTable.EMPTY, "Loot table missing: " + id);
		}
		helper.succeed();
	}

	@GameTest
	public void tideKeyLightsPrismarineFrame(GameTestHelper helper) {
		buildFrame(helper, Blocks.PRISMARINE_BRICKS);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack key = new ItemStack(ModItems.TIDE_KEY);

		InteractionResult result = useKeyOnBottomFrame(helper, player, key);

		helper.assertTrue(result.consumesAction(), "Key use should succeed, got " + result);
		assertInterior(helper, ModBlocks.SKY_SEA_PORTAL);
		helper.assertBlockProperty(new BlockPos(2, 2, Z), WaterstonePortalBlock.AXIS, Direction.Axis.X);
		helper.assertTrue(key.getDamageValue() == 1, "Key should lose 1 durability, damage = " + key.getDamageValue());
		BlockPos bottomLeft = helper.absolutePos(new BlockPos(3, 2, Z));
		helper.assertTrue(PortalLinkData.get(helper.getLevel()).positions(PortalType.SKY_SEA).contains(bottomLeft),
				"Lit portal should be remembered at " + bottomLeft);
		helper.succeed();
	}

	@GameTest
	public void stoneKeyLightsStoneFrame(GameTestHelper helper) {
		buildFrame(helper, Blocks.CHISELED_STONE_BRICKS);
		useKeyOnBottomFrame(helper, helper.makeMockPlayer(GameType.SURVIVAL), new ItemStack(ModItems.STONE_KEY));
		assertInterior(helper, ModBlocks.STONE_REACH_PORTAL);
		helper.succeed();
	}

	@GameTest
	public void incompleteFrameDoesNotLight(GameTestHelper helper) {
		buildFrame(helper, Blocks.PRISMARINE);
		helper.setBlock(2, 5, Z, Blocks.AIR); // gap in the top edge
		InteractionResult result = useKeyOnBottomFrame(helper, helper.makeMockPlayer(GameType.SURVIVAL), new ItemStack(ModItems.TIDE_KEY));
		helper.assertTrue(!result.consumesAction(), "Incomplete frame must not light, got " + result);
		assertInterior(helper, Blocks.AIR);
		helper.succeed();
	}

	@GameTest
	public void keyIgnoresOtherPortalsFrame(GameTestHelper helper) {
		buildFrame(helper, Blocks.CHISELED_STONE_BRICKS);
		InteractionResult result = useKeyOnBottomFrame(helper, helper.makeMockPlayer(GameType.SURVIVAL), new ItemStack(ModItems.TIDE_KEY));
		helper.assertTrue(result == InteractionResult.PASS, "Tide key on a stone frame should pass, got " + result);
		assertInterior(helper, Blocks.AIR);
		helper.succeed();
	}

	@GameTest
	public void breakingFrameRemovesPortal(GameTestHelper helper) {
		buildFrame(helper, Blocks.DARK_PRISMARINE);
		useKeyOnBottomFrame(helper, helper.makeMockPlayer(GameType.SURVIVAL), new ItemStack(ModItems.TIDE_KEY));
		assertInterior(helper, ModBlocks.SKY_SEA_PORTAL);

		helper.setBlock(1, 3, Z, Blocks.AIR); // knock out a side of the frame
		helper.succeedWhen(() -> assertInterior(helper, Blocks.AIR));
	}

	@GameTest
	public void forcerBuildsThenReusesExitPortal(GameTestHelper helper) {
		ServerLevel skySea = helper.getLevel().getServer().getLevel(ModDimensions.SKY_SEA);
		WaterstonePortalForcer forcer = new WaterstonePortalForcer(skySea, PortalType.SKY_SEA);
		BlockPos target = new BlockPos(20_000, 70, -20_000);

		Optional<BlockUtil.FoundRectangle> created = forcer.createPortal(target, Direction.Axis.X);
		helper.assertTrue(created.isPresent(), "Forcer should always manage to build a portal");
		BlockPos corner = created.get().minCorner;
		helper.assertTrue(skySea.getBlockState(corner).is(ModBlocks.SKY_SEA_PORTAL), "Built portal missing at " + corner);
		helper.assertTrue(corner.getY() > skySea.getSeaLevel(), "Portal must stand above the sea, y = " + corner.getY());

		Optional<BlockPos> found = forcer.findClosestPortalPosition(target, skySea.getWorldBorder());
		helper.assertTrue(found.isPresent() && found.get().equals(corner), "Forcer should find the portal it built, got " + found);
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void mobTravelsThroughPortal(GameTestHelper helper) {
		buildFrame(helper, Blocks.PRISMARINE_BRICKS);
		useKeyOnBottomFrame(helper, helper.makeMockPlayer(GameType.SURVIVAL), new ItemStack(ModItems.TIDE_KEY));
		helper.spawn(EntityTypes.PIG, new BlockPos(2, 2, Z));
		BlockPos origin = helper.absolutePos(new BlockPos(2, 2, Z));
		ServerLevel skySea = helper.getLevel().getServer().getLevel(ModDimensions.SKY_SEA);

		helper.succeedWhen(() -> {
			helper.assertEntityNotPresent(EntityTypes.PIG);
			AABB column = new AABB(origin.getX() - 64, skySea.getMinY(), origin.getZ() - 64, origin.getX() + 64, skySea.getMaxY(), origin.getZ() + 64);
			helper.assertTrue(!skySea.getEntities(EntityTypes.PIG, column, pig -> true).isEmpty(),
					"Pig should have arrived in the Sky Sea near " + origin);
		});
	}

	@GameTest
	public void returnTripLandsInOriginalPortal(GameTestHelper helper) {
		// Other tests run side by side and light Sky Sea portals of their own. Portals link to the closest portal
		// (like the Nether), so this round trip happens thousands of blocks away from them.
		ServerLevel overworld = helper.getLevel();
		BlockPos origin = helper.absolutePos(BlockPos.ZERO).offset(4096, 0, 4096).atY(120);
		for (int i = 0; i < 4; i++) {
			overworld.setBlockAndUpdate(origin.east(i), Blocks.PRISMARINE.defaultBlockState());
			overworld.setBlockAndUpdate(origin.east(i).above(4), Blocks.PRISMARINE.defaultBlockState());
		}
		for (int y = 1; y <= 3; y++) {
			overworld.setBlockAndUpdate(origin.above(y), Blocks.PRISMARINE.defaultBlockState());
			overworld.setBlockAndUpdate(origin.east(3).above(y), Blocks.PRISMARINE.defaultBlockState());
		}
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		ItemStack key = new ItemStack(ModItems.TIDE_KEY);
		player.setItemInHand(InteractionHand.MAIN_HAND, key);
		BlockPos bottom = origin.east(1);
		key.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
				new BlockHitResult(Vec3.atCenterOf(bottom).add(0, 0.5, 0), Direction.UP, bottom, false)));
		BlockPos entry = origin.offset(1, 1, 0);
		helper.assertTrue(overworld.getBlockState(entry).is(ModBlocks.SKY_SEA_PORTAL), "Entry portal should be lit at " + entry);
		WaterstonePortalBlock portal = (WaterstonePortalBlock) ModBlocks.SKY_SEA_PORTAL;

		// Overworld -> Sky Sea: builds (and remembers) an exit portal there.
		var pig = EntityTypes.PIG.create(overworld, EntitySpawnReason.COMMAND);
		pig.snapTo(Vec3.atBottomCenterOf(entry));
		TeleportTransition there = portal.getPortalDestination(overworld, pig, entry);
		helper.assertTrue(there != null && there.newLevel().dimension() == ModDimensions.SKY_SEA, "First trip should lead to the Sky Sea");
		ServerLevel skySea = there.newLevel();
		BlockPos arrival = BlockPos.containing(there.position());
		Optional<BlockPos> exitPortal = new WaterstonePortalForcer(skySea, PortalType.SKY_SEA).findClosestPortalPosition(arrival, skySea.getWorldBorder());
		helper.assertTrue(exitPortal.isPresent(), "Exit portal should be remembered in the Sky Sea near " + arrival);

		// Sky Sea -> Overworld: must come back to the portal we lit, not build a new one.
		int overworldPortals = PortalLinkData.get(overworld).positions(PortalType.SKY_SEA).size();
		var traveller = EntityTypes.PIG.create(skySea, EntitySpawnReason.COMMAND);
		traveller.snapTo(Vec3.atBottomCenterOf(exitPortal.get()));
		TeleportTransition back = portal.getPortalDestination(skySea, traveller, exitPortal.get());
		helper.assertTrue(back != null && back.newLevel().dimension() == overworld.dimension(), "Return trip should lead to the Overworld");
		BlockPos landed = BlockPos.containing(back.position());
		helper.assertTrue(landed.distManhattan(entry) <= 3, "Should land in the original portal at " + entry + ", landed at " + landed);
		helper.assertTrue(PortalLinkData.get(overworld).positions(PortalType.SKY_SEA).size() == overworldPortals,
				"Return trip must not build another Overworld portal");
		helper.succeed();
	}

	private static void buildFrame(GameTestHelper helper, Block frame) {
		for (int x = 1; x <= 4; x++) {
			helper.setBlock(x, 1, Z, frame);
			helper.setBlock(x, 5, Z, frame);
		}
		for (int y = 2; y <= 4; y++) {
			helper.setBlock(1, y, Z, frame);
			helper.setBlock(4, y, Z, frame);
		}
	}

	private static InteractionResult useKeyOnBottomFrame(GameTestHelper helper, Player player, ItemStack key) {
		player.setItemInHand(InteractionHand.MAIN_HAND, key);
		BlockPos frame = helper.absolutePos(new BlockPos(2, 1, Z));
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(frame).add(0, 0.5, 0), Direction.UP, frame, false);
		return key.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
	}

	private static void assertInterior(GameTestHelper helper, Block expected) {
		for (int x = 2; x <= 3; x++) {
			for (int y = 2; y <= 4; y++) {
				helper.assertBlockPresent(expected, new BlockPos(x, y, Z));
			}
		}
	}

}

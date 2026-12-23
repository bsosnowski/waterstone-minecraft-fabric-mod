package com.waterstone.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import com.waterstone.portal.PortalType;
import com.waterstone.portal.WaterstonePortalShape;
import com.waterstone.registry.ModBlocks;
import com.waterstone.world.ModDimensions;

/**
 * End-to-end checks in a real client ({@code ./gradlew runClientGameTest}). Screenshots land in
 * {@code build/run/clientGameTest/screenshots}.
 * <ol>
 *   <li>Singleplayer: both portals and all blocks render, a walk through the Sky Sea portal works, plus views of both dimensions.</li>
 *   <li>Dedicated server: the client syncs our blocks/dimensions and a walk through the Stone Reach portal works.</li>
 * </ol>
 */
public class WaterStoneClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		singleplayer(context);
		dedicatedServer(context);
	}

	private static void singleplayer(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			world.getConnection().waitForChunksRender();
			prepare(server);

			// A showcase platform high above the Overworld: both portals and every new block.
			server.runCommand("execute in minecraft:overworld run tp @a 0.5 151 -6.5 0 10");
			buildPortalPair(server, 150);
			String[] blocks = {"island_stone", "island_stone_bricks", "sea_glass", "quartzite", "polished_quartzite", "cave_crystal"};
			for (int i = 0; i < blocks.length; i++) {
				server.runCommand("setblock " + (i - 3) + " 151 -3 waterstone:" + blocks[i]);
			}
			server.runCommand("give @a waterstone:tide_key");
			server.runCommand("give @a waterstone:stone_key");
			world.getConnection().waitForChunksRender();
			context.waitTicks(40);
			context.takeScreenshot("waterstone_portals");

			// Walk into the Sky Sea portal (east one) and wait for the dimension change.
			server.runCommand("tp @a 3.5 152 0.5");
			context.waitFor(mc -> mc.level != null && mc.level.dimension() == ModDimensions.SKY_SEA, 600);
			world.getConnection().waitForChunksRender();
			context.waitTicks(40);
			context.takeScreenshot("waterstone_sky_sea_arrival");

			// Step back and up to look at the island the exit portal was built on.
			server.runOnServer(WaterStoneClientGameTest::fly);
			server.runCommand("execute as @a at @s run tp @s ~-28 ~16 ~-28 -45 25");
			world.getConnection().waitForChunksRender();
			context.waitTicks(40);
			context.takeScreenshot("waterstone_sky_sea_island");

			server.runCommand("execute in waterstone:stone_reach run tp @a 0.5 300 0.5");
			context.waitFor(mc -> mc.level != null && mc.level.dimension() == ModDimensions.STONE_REACH, 600);
			world.getConnection().waitForChunksDownload();
			server.runOnServer(WaterStoneClientGameTest::fly);
			server.runCommand("execute in waterstone:stone_reach positioned 0 0 0 positioned over motion_blocking run tp @a ~ ~40 ~ -135 25");
			world.getConnection().waitForChunksRender();
			context.waitTicks(40);
			context.takeScreenshot("waterstone_stone_reach_view");
		}
	}

	private static void dedicatedServer(ClientGameTestContext context) {
		try (TestDedicatedServerContext server = context.worldBuilder().createServer();
				TestDedicatedServerConnection connection = server.connect()) {
			connection.waitForChunksRender();
			prepare(server);
			server.runCommand("execute in minecraft:overworld run tp @a 0.5 151 -6.5 0 10");
			buildPortalPair(server, 150);
			connection.waitForChunksRender();
			context.waitTicks(20);

			BlockPos portal = new BlockPos(-3, 152, 0);
			boolean synced = context.computeOnClient(mc -> mc.level.getBlockState(portal).is(ModBlocks.STONE_REACH_PORTAL));
			if (!synced) {
				throw new AssertionError("Client did not receive the Stone Reach portal block from the dedicated server");
			}
			context.takeScreenshot("waterstone_server_portals");

			server.runCommand("tp @a -2.5 152 0.5");
			context.waitFor(mc -> mc.level != null && mc.level.dimension() == ModDimensions.STONE_REACH, 600);
			connection.waitForChunksRender();
			context.waitTicks(40);
			context.takeScreenshot("waterstone_server_stone_reach_arrival");
		}
	}

	private static void prepare(TestServerContext server) {
		server.runCommand("gamemode creative @a");
		server.runCommand("time set noon");
		server.runCommand("weather clear");
		server.runCommand("gamerule advance_time false");
	}

	/** Stone Reach frame at x -5..-2 and Sky Sea frame at x 2..5, both along X at z = 0, lit directly. */
	private static void buildPortalPair(TestServerContext server, int floorY) {
		int y = floorY;
		server.runCommand("fill -8 " + y + " -8 8 " + y + " 8 minecraft:smooth_stone");
		server.runCommand("fill -5 " + (y + 1) + " 0 -2 " + (y + 5) + " 0 minecraft:chiseled_stone_bricks");
		server.runCommand("fill -4 " + (y + 2) + " 0 -3 " + (y + 4) + " 0 minecraft:air");
		server.runCommand("fill 2 " + (y + 1) + " 0 5 " + (y + 5) + " 0 minecraft:prismarine_bricks");
		server.runCommand("fill 3 " + (y + 2) + " 0 4 " + (y + 4) + " 0 minecraft:air");
		server.runOnServer(s -> {
			ServerLevel overworld = s.overworld();
			light(overworld, new BlockPos(-4, y + 2, 0), PortalType.STONE_REACH);
			light(overworld, new BlockPos(3, y + 2, 0), PortalType.SKY_SEA);
		});
	}

	private static void light(ServerLevel level, BlockPos inside, PortalType type) {
		WaterstonePortalShape.findEmptyPortalShape(level, inside, Direction.Axis.X, type)
				.orElseThrow(() -> new AssertionError("No " + type + " frame found at " + inside))
				.createPortalBlocks(level);
	}

	private static void fly(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			player.getAbilities().flying = true;
			player.onUpdateAbilities();
		}
	}
}

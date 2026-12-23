package com.waterstone.test;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import javax.imageio.ImageIO;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import com.waterstone.world.ModDimensions;

/**
 * Developer tool, not a real test: renders terrain previews of both dimensions so worldgen can be tuned
 * without starting the client. Does nothing unless the WATERSTONE_PREVIEW env var names an output directory:
 * {@code WATERSTONE_PREVIEW=build/preview ./gradlew runGameTest}. Optional WATERSTONE_PREVIEW_RADIUS (blocks, default 160).
 */
public class TerrainPreviewTest {
	private static int centerX;
	private static int centerZ;

	@GameTest(required = false, maxTicks = 20)
	public void renderPreviews(GameTestHelper helper) {
		String out = System.getenv("WATERSTONE_PREVIEW");
		if (out == null) {
			helper.succeed();
			return;
		}

		int radius = Integer.parseInt(System.getenv().getOrDefault("WATERSTONE_PREVIEW_RADIUS", "160"));
		String[] center = System.getenv().getOrDefault("WATERSTONE_PREVIEW_CENTER", "0,0").split(",");
		centerX = Integer.parseInt(center[0].trim());
		centerZ = Integer.parseInt(center[1].trim());
		MinecraftServer server = helper.getLevel().getServer();
		try {
			Path dir = Path.of(out);
			Files.createDirectories(dir);
			render(server.getLevel(ModDimensions.SKY_SEA), dir, "sky_sea", radius);
			render(server.getLevel(ModDimensions.STONE_REACH), dir, "stone_reach", radius);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		helper.succeed();
	}

	private static void render(ServerLevel level, Path dir, String name, int radius) throws IOException {
		if (level == null) {
			throw new IllegalStateException("Dimension " + name + " is not loaded");
		}
		long start = System.currentTimeMillis();
		int size = radius * 2;
		int minY = level.getMinY();
		int maxY = level.getMaxY();
		int seaLevel = level.getSeaLevel();
		BufferedImage top = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
		BufferedImage biomes = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
		BufferedImage sideX = new BufferedImage(size, maxY - minY + 1, BufferedImage.TYPE_INT_RGB);
		BufferedImage sideZ = new BufferedImage(size, maxY - minY + 1, BufferedImage.TYPE_INT_RGB);
		Map<String, Integer> biomeCounts = new TreeMap<>();
		Map<String, Integer> surfaceBlocks = new HashMap<>();
		int islandColumns = 0;
		int islandMinY = Integer.MAX_VALUE;
		int islandMaxY = Integer.MIN_VALUE;
		int floorMin = Integer.MAX_VALUE;
		int floorMax = Integer.MIN_VALUE;
		long floorSum = 0;
		int waterColumns = 0;
		int waterAboveSea = 0;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Climate.Sampler sampler = level.getChunkSource().randomState().createClimateSampler(SamplerContext.EMPTY_UNCACHED);
		double[][] climate = new double[6][];
		for (int i = 0; i < 6; i++) {
			climate[i] = new double[]{Double.MAX_VALUE, -Double.MAX_VALUE, 0};
		}
		int climateSamples = 0;

		for (int dx = 0; dx < size; dx++) {
			for (int dz = 0; dz < size; dz++) {
				int x = centerX + dx - radius;
				int z = centerZ + dz - radius;
				LevelChunk chunk = level.getChunk(x >> 4, z >> 4);
				int h = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
				pos.set(x, h, z);
				BlockState state = chunk.getBlockState(pos);
				surfaceBlocks.merge(state.getBlock().getDescriptionId().replace("block.minecraft.", "").replace("block.", ""), 1, Integer::sum);
				int color;
				if (state.is(Blocks.WATER)) {
					int floor = h;
					while (floor > minY && chunk.getBlockState(pos.set(x, floor, z)).is(Blocks.WATER)) {
						floor--;
					}
					int depth = h - floor;
					color = shade(0x3355ff, 1.0 - Math.min(depth, 60) / 90.0);
				} else {
					color = shade(state.getMapColor(level, pos).col, 0.55 + 0.45 * Math.clamp((h - minY) / (double) (maxY - minY), 0.0, 1.0));
				}
				top.setRGB(dx, dz, color);

				if ((dx & 7) == 0 && (dz & 7) == 0) {
					Climate.TargetPoint point = sampler.sample(x >> 2, h >> 2, z >> 2);
					long[] values = {point.temperature(), point.humidity(), point.continentalness(), point.erosion(), point.depth(), point.weirdness()};
					for (int i = 0; i < 6; i++) {
						double v = Climate.unquantizeCoord(values[i]);
						climate[i][0] = Math.min(climate[i][0], v);
						climate[i][1] = Math.max(climate[i][1], v);
						climate[i][2] += v;
					}
					climateSamples++;
				}
				ResourceKey<Biome> biome = level.getBiome(pos.set(x, h, z)).unwrapKey().orElseThrow();
				biomeCounts.merge(biome.identifier().toString(), 1, Integer::sum);
				biomes.setRGB(dx, dz, biome.identifier().toString().hashCode() & 0xffffff | 0x404040);

				// Sky-Sea specific stats: islands = solid blocks above sea level; floor = first solid below the water.
				int lowestIslandBlock = Integer.MAX_VALUE;
				for (int y = seaLevel + 2; y <= h; y++) {
					BlockState s = chunk.getBlockState(pos.set(x, y, z));
					if (s.is(Blocks.WATER)) {
						waterAboveSea++;
					} else if (!s.isAir() && lowestIslandBlock == Integer.MAX_VALUE) {
						lowestIslandBlock = y;
					}
				}
				if (lowestIslandBlock != Integer.MAX_VALUE) {
					islandColumns++;
					islandMinY = Math.min(islandMinY, lowestIslandBlock);
					islandMaxY = Math.max(islandMaxY, h);
				}
				if (chunk.getBlockState(pos.set(x, seaLevel - 1, z)).is(Blocks.WATER)) {
					int floor = seaLevel - 1;
					while (floor > minY && chunk.getBlockState(pos.set(x, floor, z)).is(Blocks.WATER)) {
						floor--;
					}
					waterColumns++;
					floorMin = Math.min(floorMin, floor);
					floorMax = Math.max(floorMax, floor);
					floorSum += floor;
				}
			}
		}

		for (int d = 0; d < size; d++) {
			int c = d - radius;
			for (int y = minY; y <= maxY; y++) {
				sideX.setRGB(d, maxY - y, sideColor(level, pos.set(centerX + c, y, centerZ)));
				sideZ.setRGB(d, maxY - y, sideColor(level, pos.set(centerX, y, centerZ + c)));
			}
		}

		ImageIO.write(top, "png", dir.resolve(name + "_top.png").toFile());
		ImageIO.write(biomes, "png", dir.resolve(name + "_biomes.png").toFile());
		ImageIO.write(sideX, "png", dir.resolve(name + "_side_x.png").toFile());
		ImageIO.write(sideZ, "png", dir.resolve(name + "_side_z.png").toFile());

		int columns = size * size;
		StringBuilder report = new StringBuilder();
		report.append("== ").append(name).append(" @").append(centerX).append(",").append(centerZ).append(" (").append(size).append("x").append(size).append(", ")
				.append(System.currentTimeMillis() - start).append(" ms)\n");
		report.append(String.format("island columns: %.1f%%, island y %d..%d%n", 100.0 * islandColumns / columns, islandMinY, islandMaxY));
		if (waterColumns > 0) {
			report.append(String.format("water at sea level: %.1f%%, floor y %d..%d avg %.1f%n", 100.0 * waterColumns / columns, floorMin, floorMax,
					floorSum / (double) waterColumns));
		}
		report.append("water blocks above sea level (waterfalls/ponds): ").append(waterAboveSea).append('\n');
		String[] names = {"temperature", "humidity", "continentalness", "erosion", "depth", "weirdness"};
		report.append("climate at surface (min/avg/max): ");
		for (int i = 0; i < 6; i++) {
			report.append(String.format("%s %.2f/%.2f/%.2f  ", names[i], climate[i][0], climate[i][2] / climateSamples, climate[i][1]));
		}
		report.append('\n');
		report.append("surface biomes: ");
		biomeCounts.forEach((k, v) -> report.append(k).append(String.format("=%.1f%% ", 100.0 * v / columns)));
		report.append("\nsurface blocks: ");
		surfaceBlocks.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(12)
				.forEach(e -> report.append(e.getKey()).append(String.format("=%.1f%% ", 100.0 * e.getValue() / columns)));
		report.append('\n');
		Files.writeString(dir.resolve(name + "_report.txt"), report.toString());
		System.out.println(report);
	}

	private static int sideColor(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (state.isAir()) {
			return 0xd8ecff;
		}
		if (state.is(Blocks.WATER)) {
			return 0x3355ff;
		}
		if (state.is(Blocks.LAVA)) {
			return 0xff6a00;
		}
		return state.getMapColor(level, pos).col;
	}

	private static int shade(int rgb, double factor) {
		int r = (int) Math.clamp(((rgb >> 16) & 0xff) * factor, 0, 255);
		int g = (int) Math.clamp(((rgb >> 8) & 0xff) * factor, 0, 255);
		int b = (int) Math.clamp((rgb & 0xff) * factor, 0, 255);
		return r << 16 | g << 8 | b;
	}
}

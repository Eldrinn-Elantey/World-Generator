package com.irythill.rwg3.world.decorations.features;

import java.util.Random;
import java.util.function.IntBinaryOperator;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.cardinalstar.cubicchunks.api.worldgen.DetachedGenerationRegion;
import com.irythill.rwg3.utils.PeriodicNoise;
import com.irythill.rwg3.world.terrain.TerrainSurface;

public final class TaigaFeatures {

    private TaigaFeatures() {}

    public static boolean lakesideGroundCover(IntBinaryOperator elevationAt, boolean mushrooms,
        DetachedGenerationRegion region, Random rng, int x, int y, int z) {
        if (y < TerrainSurface.SEA || region.getBlock(x, y, z) != Blocks.air) return false;
        Block ground = region.getBlock(x, y - 1, z);
        if (ground != Blocks.grass && ground != Blocks.dirt) return false;
        if (mushrooms && ground == Blocks.dirt
            && region.getMetadata(x, y - 1, z) == 2
            && rng.nextInt(24) == 0
            && underCanopy(region, x, y, z)
            && mushroomGroup(elevationAt, region, rng, x, y, z)) return true;
        boolean fern = y <= TerrainSurface.SEA + 4 || rng.nextInt(3) == 0;
        region.setBlock(x, y, z, Blocks.tallgrass, fern ? 2 : 1);
        return true;
    }

    public static boolean taigaGroundCover(IntBinaryOperator elevationAt, PeriodicNoise noise,
        DetachedGenerationRegion region, Random rng, int x, int y, int z) {
        if (region.getBlock(x, y, z) != Blocks.air) return false;
        Block ground = region.getBlock(x, y - 1, z);
        if (ground != Blocks.grass && ground != Blocks.dirt) return false;
        boolean shaded = underCanopy(region, x, y, z);
        boolean podzol = ground == Blocks.dirt && region.getMetadata(x, y - 1, z) == 2;
        if (shaded && ground == Blocks.grass && noise.gradient(x, z, 9) > -0.12) {
            region.setBlock(x, y - 1, z, Blocks.dirt, 2);
            podzol = true;
        }
        if (shaded && podzol && rng.nextInt(16) == 0 && mushroomGroup(elevationAt, region, rng, x, y, z)) return true;
        if (rng.nextInt(shaded ? 3 : 2) == 0) {
            boolean fern = rng.nextInt(4) < (shaded ? 3 : 1);
            region.setBlock(x, y, z, Blocks.tallgrass, fern ? 2 : 1);
        } else return podzol && ground == Blocks.grass;
        return true;
    }

    private static boolean underCanopy(DetachedGenerationRegion region, int x, int y, int z) {
        for (int dy = 4; dy <= 28; dy += 4) {
            if (region.getBlock(x, y + dy, z) == Blocks.leaves) return true;
        }
        return false;
    }

    private static boolean mushroomGroup(IntBinaryOperator elevationAt, DetachedGenerationRegion region, Random rng,
        int x, int y, int z) {
        Block mushroom = rng.nextInt(4) == 0 ? Blocks.red_mushroom : Blocks.brown_mushroom;
        int target = 2 + rng.nextInt(3);
        int count = 1;
        int start = rng.nextInt(8);
        for (int i = 0; i < 8 && count < target; i++) {
            int slot = (start + i * 3) % 8;
            if (slot >= 4) slot++;
            int bx = x + slot % 3 - 1;
            int bz = z + slot / 3 - 1;
            int ground = elevationAt.applyAsInt(bx, bz);
            if (ground < y - 2 || ground > y
                || region.getBlock(bx, ground + 1, bz) != Blocks.air
                || region.getBlock(bx, ground, bz) != Blocks.dirt
                || region.getMetadata(bx, ground, bz) != 2
                || !underCanopy(region, bx, ground + 1, bz)) continue;
            region.setBlock(bx, ground + 1, bz, mushroom, 0);
            count++;
        }
        if (count == 1) return false;
        region.setBlock(x, y, z, mushroom, 0);
        return true;
    }

    public static boolean plantPineWithPodzol(SmallPineFeature pine, IntBinaryOperator elevationAt,
        DetachedGenerationRegion region, PeriodicNoise noise, Random rng, int bx, int y, int bz) {
        if (!pine.generate(region, rng, bx, y, bz)) return false;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                int distance = dx * dx + dz * dz;
                if (distance > 9 || distance > 5 + 6 * noise.gradient(bx + dx, bz + dz, 5)) continue;
                int ground = elevationAt.applyAsInt(bx + dx, bz + dz);
                if (ground >= TerrainSurface.SEA && region.getBlock(bx + dx, ground, bz + dz) == Blocks.grass)
                    region.setBlock(bx + dx, ground, bz + dz, Blocks.dirt, 2);
            }
        }
        return true;
    }
}

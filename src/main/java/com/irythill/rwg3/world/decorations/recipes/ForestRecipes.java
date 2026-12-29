package com.irythill.rwg3.world.decorations.recipes;

import java.util.Random;

import net.minecraft.init.Blocks;

import com.irythill.rwg3.utils.PeriodicNoise;
import com.irythill.rwg3.world.decorations.features.BirchFeature;
import com.irythill.rwg3.world.decorations.features.BlobFeature;
import com.irythill.rwg3.world.decorations.features.BroadleafFeature;
import com.irythill.rwg3.world.decorations.features.LogFeature;
import com.irythill.rwg3.world.decorations.features.PlantFeatures;
import com.irythill.rwg3.world.decorations.features.ShrubFeature;
import com.irythill.rwg3.world.decorations.features.SmallPineFeature;
import com.irythill.rwg3.world.decorations.features.StructuralFeature;
import com.irythill.rwg3.world.decorations.features.TaigaFeatures;
import com.irythill.rwg3.world.decorations.features.TieredConifers;
import com.irythill.rwg3.world.decorations.recipes.DecorationRecipe.DecorationPass;
import com.irythill.rwg3.world.decorations.recipes.DecorationRecipe.Placement;
import com.irythill.rwg3.world.terrain.TerrainSurface;

public final class ForestRecipes {

    private static final StructuralFeature ROCK = new BlobFeature(Blocks.cobblestone);
    private static final StructuralFeature MOSSY_ROCK = new BlobFeature(Blocks.mossy_cobblestone);

    public enum ConiferLayout {
        HEIGHT_LIMITED,
        OPEN
    }

    public enum RedwoodDensity {
        LIGHT,
        DENSE,
        LOW_DENSITY
    }

    public static DecorationRecipe sparseConifers(ConiferLayout layout, int pumpkinChance) {
        return withPumpkins(
            context -> sparseConifers(layout == ConiferLayout.OPEN, context.random(), context.placement()),
            pumpkinChance,
            100);
    }

    public static DecorationRecipe pineAndSpruce(ConiferLayout layout, int pumpkinRange) {
        return withPumpkins(
            context -> pineAndSpruce(
                context.noise(),
                layout == ConiferLayout.OPEN,
                context.x(),
                context.z(),
                context.random(),
                context.placement()),
            20,
            pumpkinRange);
    }

    public static DecorationPass lakesideGroundCover(boolean mushrooms) {
        return new DecorationPass(0x3D0C4968F5A26B17L, mushrooms ? 1 : 0, 0, context -> {
            context.placement()
                .surface(
                    24,
                    110,
                    (region, rng, x, y, z) -> TaigaFeatures
                        .lakesideGroundCover(context.placement()::elevationAt, mushrooms, region, rng, x, y, z));
        });
    }

    public static DecorationRecipe denseTaiga() {
        return withPumpkins(context -> {
            Placement placement = context.placement();
            double density = 8 + 18 * context.noise()
                .gradient(context.x(), context.z(), 52);
            rocks(placement, MOSSY_ROCK, 2, 95, 8);
            placement.surface(attempts(Math.min(16, density)), 110, (region, rng, x, y, z) -> {
                SmallPineFeature tree = rng.nextInt(3) == 0
                    ? new SmallPineFeature(1 + rng.nextInt(3), 5 + rng.nextInt(5))
                    : SmallPineFeature.large(9 + rng.nextInt(7), 12 + rng.nextInt(8), 1);
                return tree.generate(region, rng, x, y, z);
            });
            placement.surface(
                3,
                110,
                (region, rng, x, y, z) -> new ShrubFeature(1 + rng.nextInt(3), 1, 1).generate(region, rng, x, y, z));
            if (context.random()
                .nextInt(8) == 0) log(placement, 1, 110);
        }, 15, 100);
    }

    public static DecorationPass taigaGroundCover() {
        return new DecorationPass(0x54BCAC719CA9FD32L, 1, 0, context -> {
            context.placement()
                .surface(
                    72,
                    110,
                    (region, rng, x, y, z) -> TaigaFeatures
                        .taigaGroundCover(context.placement()::elevationAt, context.noise(), region, rng, x, y, z));
        });
    }

    public static DecorationRecipe tallPineGroves(RedwoodDensity density) {
        return withPumpkins(
            context -> tallPineGroves(
                context.noise(),
                density,
                context.x(),
                context.z(),
                context.random(),
                context.placement()),
            15,
            100);
    }

    public static DecorationRecipe mixedPineAndBroadleaf() {
        return withPumpkins(
            context -> mixedPineAndBroadleaf(
                context.noise(),
                context.x(),
                context.z(),
                context.random(),
                context.placement()),
            20,
            128);
    }

    public static DecorationRecipe broadleafPatches() {
        return withPumpkins(
            context -> broadleafPatches(
                context.noise(),
                context.x(),
                context.z(),
                context.random(),
                context.placement()),
            15,
            100);
    }

    private static DecorationRecipe withPumpkins(DecorationRecipe trees, int chance, int range) {
        return DecorationRecipes.sequence(
            trees,
            DecorationRecipes
                .chance(chance, DecorationRecipes.scatter(1, 0, range, range, PlantFeatures::pumpkinPatch)));
    }

    private static void sparseConifers(boolean plains, Random random, Placement placement) {
        rocks(placement, ROCK, plains ? 3 : 1, plains ? 85 : 95, plains ? 5 : 1);
        // Use the inland rates for tundra hills because RWG3 has no river-strength field.
        if (random.nextInt(plains ? 2 : 4) == 0) {
            placement.surface(1, plains ? Integer.MAX_VALUE : 120, (region, rng, x, y, z) -> {
                if (rng.nextInt(plains ? 7 : 3) == 0)
                    return TieredConifers.spruce(region, rng, x, y, z, rng.nextInt(2));
                return new SmallPineFeature(
                    plains ? 2 + rng.nextInt(3) : 1 + rng.nextInt(3),
                    plains ? 4 + rng.nextInt(4) : 3 + rng.nextInt(5),
                    plains ? rng.nextInt(2) : 0).generate(region, rng, x, y, z);
            });
        }
        if (plains || random.nextBoolean()) shrubs(placement, 1, plains ? 90 : 110, false, 2, 2);
    }

    private static void pineAndSpruce(PeriodicNoise noise, boolean plains, int x, int z, Random random,
        Placement placement) {
        if (plains) {
            placement.surface(
                3,
                95,
                (region, rng, bx, y, bz) -> y > TerrainSurface.SEA + 5 && rng.nextInt(7) == 0
                    && MOSSY_ROCK.generate(region, rng, bx, y, bz));
        } else rocks(placement, MOSSY_ROCK, 6, 95, 15);
        double density = noise.gradient(x, z, 100) * (plains ? 6 : 12) + (plains ? 0.8 : 4);
        placement.surface(
            attempts(plains ? density * 4 : density),
            plains ? Integer.MAX_VALUE : 180,
            (region, rng, bx, y, bz) -> {
                if (plains) {
                    if (y < TerrainSurface.SEA) return false;
                    SmallPineFeature pine;
                    if (rng.nextInt(4) == 0) pine = new SmallPineFeature(1, 5 + rng.nextInt(4));
                    else pine = rng.nextInt(6) == 0 ? new SmallPineFeature(1 + rng.nextInt(3), 4 + rng.nextInt(4))
                        : new SmallPineFeature(4 + rng.nextInt(6), 5 + rng.nextInt(10));
                    return TaigaFeatures
                        .plantPineWithPodzol(pine, placement::elevationAt, region, noise, rng, bx, y, bz);
                }
                int ground = y - 1;
                if (ground > 90 && rng.nextInt(90) < ground - 90) return false;
                SmallPineFeature pine = ground < 90 ? new SmallPineFeature(3 + rng.nextInt(6), 6 + rng.nextInt(8), 1)
                    : new SmallPineFeature(1 + rng.nextInt(3), 3 + rng.nextInt(5), 1);
                return TaigaFeatures.plantPineWithPodzol(pine, placement::elevationAt, region, noise, rng, bx, y, bz);
            });
        if (plains ? density > 0 && random.nextInt(6) == 0 : random.nextInt(4) == 0)
            log(placement, 1, plains ? Integer.MAX_VALUE : 100);
        if (plains) {
            placement.surface(2, Integer.MAX_VALUE, (region, rng, bx, y, bz) -> {
                if (y <= TerrainSurface.SEA + 2) return false;
                return new ShrubFeature(1 + rng.nextInt(3), 1, 1).generate(region, rng, bx, y, bz);
            });
        } else placement.surface(
            4,
            110,
            (region, rng, x1, y, z1) -> new ShrubFeature(1 + rng.nextInt(4), 1, 1).generate(region, rng, x1, y, z1));
    }

    private static void tallPineGroves(PeriodicNoise noise, RedwoodDensity layout, int x, int z, Random random,
        Placement placement) {
        boolean light = layout == RedwoodDensity.LIGHT;
        boolean plains = layout == RedwoodDensity.LOW_DENSITY;
        boolean highland = layout == RedwoodDensity.DENSE;
        double density = noise.gradient(x, z, 80) * (light ? 40 : 60) + (plains ? -15 : 10);
        placement.surface(attempts(density), 110, (region, rng, bx, y, bz) -> {
            if (rng.nextInt(light ? 10 : 6) != 0) return false;
            double heightPenalty = (y - 70) / 5.0;
            int base = plains ? 11 + rng.nextInt(11) : (int) (14 - heightPenalty) + rng.nextInt(light ? 8 : 6);
            int crown = plains ? 15 + rng.nextInt(15) : (int) (15 - heightPenalty) + rng.nextInt(light ? 12 : 10);
            SmallPineFeature pine = SmallPineFeature.large(base, crown, light ? 0 : 1);
            if (!light)
                return TaigaFeatures.plantPineWithPodzol(pine, placement::elevationAt, region, noise, rng, bx, y, bz);
            return pine.generate(region, rng, bx, y, bz);
        });
        if (density > 5) placement.surface(light ? 6 : 3, 120, (region, rng, bx, y, bz) -> {
            if (!light) {
                SmallPineFeature pine = plains ? new SmallPineFeature(2 + rng.nextInt(5), 5 + rng.nextInt(7))
                    : new SmallPineFeature(4 + rng.nextInt(7), 6 + rng.nextInt(9));
                return TaigaFeatures.plantPineWithPodzol(pine, placement::elevationAt, region, noise, rng, bx, y, bz);
            }
            StructuralFeature feature = rng.nextInt(4) == 0
                ? new SmallPineFeature(4 + rng.nextInt(7), 6 + rng.nextInt(9), 0)
                : ordinaryBroadleaf(rng);
            return feature.generate(region, rng, bx, y, bz);
        });
        if (random.nextInt(highland ? 8 : 4) == 0) log(placement, 1, 100);
        if (highland) rocks(placement, MOSSY_ROCK, 2, 95, 8);
        if (!light) {
            placement.surface(
                3,
                110,
                (region, rng, bx, y, bz) -> y > TerrainSurface.SEA + 2
                    && new ShrubFeature(1 + rng.nextInt(3), 1, 1).generate(region, rng, bx, y, bz));
        } else shrubs(placement, 3, 110, false, 1, 3);
    }

    private static void mixedPineAndBroadleaf(PeriodicNoise noise, int x, int z, Random random, Placement placement) {
        rocks(placement, ROCK, 3, 95, 7);
        double density = noise.gradient(x + 16, z + 16, 60) * 6 + 0.2;
        placement.surface(attempts(density * 4), Integer.MAX_VALUE, (region, rng, bx, y, bz) -> {
            StructuralFeature feature = rng.nextInt(6) == 0 ? BroadleafFeature.OAK
                : rng.nextInt(12) == 0 ? new BirchFeature(4 + rng.nextInt(5), 6 + rng.nextInt(5))
                    : rng.nextInt(6) == 0 ? new SmallPineFeature(3 + rng.nextInt(2), 3 + rng.nextInt(3), 0)
                        : new SmallPineFeature(6 + rng.nextInt(5), 3 + rng.nextInt(6), 0);
            return feature.generate(region, rng, bx, y, bz);
        });
        if (density > 0 && random.nextInt(6) == 0) log(placement, 0, Integer.MAX_VALUE);
        shrubs(placement, 2, Integer.MAX_VALUE, true, 2, 1);
    }

    private static void broadleafPatches(PeriodicNoise noise, int x, int z, Random random, Placement placement) {
        double density = noise.gradient(x, z, 80) * 20;
        placement.surface(
            attempts(density),
            120,
            (region, rng, bx, y, bz) -> (rng.nextInt(10) == 0 ? BroadleafFeature.BRANCHED_OAK : ordinaryBroadleaf(rng))
                .generate(region, rng, bx, y, bz));
        if (density > -1) {
            if (random.nextInt(4) == 0) log(placement, 1, 100);
            shrubs(placement, 3, 110, false, 1, 3);
        }
    }

    private static BroadleafFeature ordinaryBroadleaf(Random random) {
        return random.nextInt(6) != 0 ? BroadleafFeature.OAK : BroadleafFeature.BIRCH;
    }

    private static void rocks(Placement placement, StructuralFeature rock, int count, int ceiling, int chance) {
        placement.surface(
            count,
            ceiling,
            (region, rng, x, y, z) -> (y < 64 || rng.nextInt(chance) == 0) && rock.generate(region, rng, x, y, z));
    }

    private static void shrubs(Placement placement, int count, int ceiling, boolean varied, int logTypes,
        int leafTypes) {
        placement.surface(count, ceiling, (region, rng, x, y, z) -> {
            int size = varied && rng.nextInt(10) == 0 ? 4 + rng.nextInt(5) : 1 + rng.nextInt(4);
            return new ShrubFeature(size, rng.nextInt(logTypes), rng.nextInt(leafTypes)).generate(region, rng, x, y, z);
        });
    }

    private static void log(Placement placement, int wood, int ceiling) {
        placement.surface(
            1,
            ceiling,
            (region, rng, x, y, z) -> new LogFeature(wood, 3 + rng.nextInt(4), false).generate(region, rng, x, y, z));
    }

    private static int attempts(double density) {
        return Math.max(0, (int) Math.ceil(density));
    }
}

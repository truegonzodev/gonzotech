package com.gonzotech.core.worldgen;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;

/** Version-one, bounded procedural geometry. Never reads a world or consumes chunk RNG. */
final class FactoryPlan {
    final long seed;
    final int version;
    final int a, b, width, depth, height, burial, rotation, shape;
    final boolean brick;
    final double coreRadius, outerRadius;
    final int margin;
    final List<Integer> residents = new ArrayList<>();
    private final boolean[] footprint, walls, solid;
    private double[] floorRanks;
    private int rankSide;

    FactoryPlan(long seed) {
        this(seed, 2);
    }

    FactoryPlan(long seed, int version) {
        this.seed = seed;
        this.version = version;
        RandomSource r = RandomSource.create(seed);
        int aa = 5, bb = 4;
        // Rejection sampling favours elongated buildings without removing square ones.
        for (int attempt = 0; attempt < 8; attempt++) {
            aa = 5 + r.nextInt(16);
            bb = 4 + r.nextInt(19);
            if (Math.max(aa, bb) >= Math.min(aa, bb) * 1.4 || r.nextFloat() < .25f) break;
        }
        a = aa; b = bb; height = 6 + r.nextInt(5);
        burial = Math.max(a, b) < 10 ? 2 : 3;
        rotation = r.nextInt(4);
        width = rotation % 2 == 0 ? a : b;
        depth = rotation % 2 == 0 ? b : a;
        brick = r.nextBoolean();
        int choice = r.nextInt(100);
        shape = a >= 9 && b >= 9 ? (choice < 65 ? 0 : choice < 85 ? 1 : 2) : 0;
        coreRadius = Math.hypot(width, depth) * .27;
        outerRadius = Math.hypot(width, depth) * .5 + 7;
        margin = (int)Math.ceil(outerRadius);
        if (version >= 2) buildFloorRanks();
        footprint = new boolean[width * depth];
        walls = new boolean[width * depth];
        solid = new boolean[width * depth * height];
        for (int z = 0; z < depth; z++) for (int x = 0; x < width; x++) {
            int u = switch (rotation) { case 1 -> z; case 2 -> a - 1 - x; case 3 -> a - 1 - z; default -> x; };
            int v = switch (rotation) { case 1 -> b - 1 - x; case 2 -> b - 1 - z; case 3 -> x; default -> z; };
            footprint[index(x, z)] = !(shape == 1 && u >= a / 2 && v >= b / 2)
                && !(shape == 2 && u >= a / 3 && u < a - a / 3 && v >= b / 2);
        }
        boolean partition = width >= 9 && depth >= 9 && r.nextFloat() < .4f;
        for (int z = 0; z < depth; z++) for (int x = 0; x < width; x++) {
            walls[index(x, z)] = inside(x, z) && (!inside(x - 1, z) || !inside(x + 1, z)
                || !inside(x, z - 1) || !inside(x, z + 1)
                || (partition && x == width / 2 && Math.abs(z - depth / 2) > 1));
        }
        // Coherent top depressions and two broad, ground-level breaches.
        double[][] cuts = new double[5][4];
        for (int i = 0; i < cuts.length; i++) {
            int x, z;
            do { x = r.nextInt(width); z = r.nextInt(depth); } while (!wall(x, z));
            cuts[i] = new double[]{x, z, 2 + r.nextDouble() * 3, 2 + r.nextDouble() * (height - 2)};
        }
        for (int z = 0; z < depth; z++) for (int x = 0; x < width; x++) {
            if (!wall(x, z)) continue;
            double top = height - .4 - 1.1 * (1 + Math.sin(x * .57 + z * .39 + unit(1, 0, 0) * 6));
            for (int i = 0; i < 3; i++) {
                double distance = Math.hypot(x - cuts[i][0], z - cuts[i][1]);
                top -= cuts[i][3] * Math.max(0, 1 - distance / cuts[i][2]);
            }
            for (int y = 0; y < height; y++) {
                boolean keep = y < Math.max(burial - 1, top);
                if (y >= burial - 1) for (int i = 3; i < cuts.length; i++) {
                    double horizontal = Math.hypot(x - cuts[i][0], z - cuts[i][1]) / cuts[i][2];
                    double vertical = (y - burial) / (cuts[i][3] * .65);
                    if (horizontal * horizontal + vertical * vertical < 1) keep = false;
                }
                solid[voxel(x, y, z)] = keep;
            }
        }
        removeFloatingFragments();
        if (r.nextInt(100) < 33) {
            List<Integer> available = new ArrayList<>();
            for (int z = 1; z < depth - 1; z++) for (int x = 1; x < width - 1; x++)
                if (inside(x, z) && !wall(x, z)) available.add(index(x, z));
            int count = 1 + r.nextInt(5);
            while (!available.isEmpty() && residents.size() < count)
                residents.add(available.remove(r.nextInt(available.size())));
        }
    }

    int index(int x, int z) { return z * width + x; }
    private int voxel(int x, int y, int z) { return (y * depth + z) * width + x; }
    boolean inside(int x, int z) { return x >= 0 && z >= 0 && x < width && z < depth && footprint[index(x, z)]; }
    boolean wall(int x, int z) { return x >= 0 && z >= 0 && x < width && z < depth && walls[index(x, z)]; }
    boolean solid(int x, int y, int z) { return y >= 0 && y < height && wall(x, z) && solid[voxel(x, y, z)]; }
    int top(int x, int z) {
        for (int y = height - 1; y >= 0; y--) if (solid(x, y, z)) return y;
        return -1;
    }
    double damage(int x, int y, int z) {
        int distance = Math.min(4, height - y);
        for (int dz = -3; dz <= 3; dz++) for (int dx = -3; dx <= 3; dx++) {
            if (!wall(x + dx, z + dz)) continue;
            for (int dy = -3; dy <= 3; dy++) {
                int d = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
                if (d < distance && y + dy >= burial - 1 && !solid(x + dx, y + dy, z + dz)) distance = d;
            }
        }
        return (4 - distance) / 3.0;
    }
    double radius(int x, int z) { return Math.hypot(x - (width - 1) * .5, z - (depth - 1) * .5); }
    double coverage(int x, int z) {
        double distance = radius(x, z);
        if (distance > outerRadius) return 0;
        if (distance <= coreRadius) return 1;
        return 1 - .95 * (distance - coreRadius) / (outerRadius - coreRadius);
    }
    int floorDepth(int x, int z) { return radius(x, z) < coreRadius * .65 ? 2 : 1; }
    /** Forty percent coherent quantiles, sixty percent grain; both keep the same palette weights. */
    double floorRoll(int x, int z, int layer) {
        if (version < 2 || unit(211, x, z) >= .4) return unit(11 + layer, x, z);
        int ix = x - width / 2 + margin, iz = z - depth / 2 + margin;
        if (ix < 0 || iz < 0 || ix >= rankSide || iz >= rankSide) return unit(11 + layer, x, z);
        return floorRanks[iz * rankSide + ix];
    }
    private void buildFloorRanks() {
        rankSide = margin * 2 + 1;
        floorRanks = new double[rankSide * rankSide];
        double[] sorted = new double[floorRanks.length];
        for (int z = 0; z < rankSide; z++) for (int x = 0; x < rankSide; x++) {
            double fx = (x - margin) / 5.0, fz = (z - margin) / 5.0;
            int gx = (int)Math.floor(fx), gz = (int)Math.floor(fz);
            double tx = fx - gx, tz = fz - gz;
            tx = tx * tx * (3 - 2 * tx); tz = tz * tz * (3 - 2 * tz);
            double a = unit(210, gx, gz) * (1 - tx) + unit(210, gx + 1, gz) * tx;
            double b = unit(210, gx, gz + 1) * (1 - tx) + unit(210, gx + 1, gz + 1) * tx;
            sorted[z * rankSide + x] = floorRanks[z * rankSide + x] = a * (1 - tz) + b * tz;
        }
        java.util.Arrays.sort(sorted);
        for (int i = 0; i < floorRanks.length; i++)
            floorRanks[i] = (java.util.Arrays.binarySearch(sorted, floorRanks[i]) + .5) / sorted.length;
    }
    /** Independent random streams keep floor/material/NPC choices stable across chunk order. */
    double unit(int stream, int x, int z) {
        long n = seed ^ ((long)x * 0x9E3779B97F4A7C15L) ^ ((long)z * 0xC2B2AE3D27D4EB4FL) ^ ((long)stream * 0x165667B19E3779F9L);
        n = (n ^ (n >>> 30)) * 0xBF58476D1CE4E5B9L;
        n = (n ^ (n >>> 27)) * 0x94D049BB133111EBL;
        return ((n ^ (n >>> 31)) >>> 11) * 0x1.0p-53;
    }
    private void removeFloatingFragments() {
        boolean[] supported = new boolean[solid.length];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int z = 0; z < depth; z++) for (int x = 0; x < width; x++) if (solid(x, 0, z)) {
            int i = voxel(x, 0, z); supported[i] = true; queue.add(i);
        }
        int[][] offsets = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        while (!queue.isEmpty()) {
            int i = queue.removeFirst(), x = i % width, z = (i / width) % depth, y = i / (width * depth);
            for (int[] d : offsets) if (solid(x + d[0], y + d[1], z + d[2])) {
                int next = voxel(x + d[0], y + d[1], z + d[2]);
                if (!supported[next]) { supported[next] = true; queue.add(next); }
            }
        }
        for (int i = 0; i < solid.length; i++) solid[i] &= supported[i];
    }
}

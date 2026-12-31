package ru.snowgatherer;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.UUID;

public class ZoneManager {
    public static BlockPos corner1 = null;
    public static BlockPos corner2 = null;
    public static UUID npcId = null;
    public static String npcName = null;
    public static boolean running = false;
    public static boolean breakLayers = true;
    public static boolean breakBlocks = true;
    public static boolean overlay = true;
    public static int collected = 0;

    public static boolean zoneReady() {
        return corner1 != null && corner2 != null;
    }

    public static Box zone() {
        if (!zoneReady()) return null;
        return new Box(
                Math.min(corner1.getX(), corner2.getX()),
                Math.min(corner1.getY(), corner2.getY()),
                Math.min(corner1.getZ(), corner2.getZ()),
                Math.max(corner1.getX(), corner2.getX()) + 1,
                Math.max(corner1.getY(), corner2.getY()) + 1,
                Math.max(corner1.getZ(), corner2.getZ()) + 1);
    }

    public static String fmt(BlockPos p) {
        return p.getX() + " " + p.getY() + " " + p.getZ();
    }
}

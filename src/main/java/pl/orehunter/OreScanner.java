package pl.orehunter;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class OreScanner {
    public static final int RADIUS = 16;
    public static final int MAX_RESULTS = 12;

    private OreScanner() {}

    public static List<FoundOre> scan(MinecraftClient client) {
        List<FoundOre> found = new ArrayList<>();
        if (client.world == null || client.player == null) return found;

        BlockPos origin = client.player.getBlockPos();
        BlockPos.Mutable cursor = new BlockPos.Mutable();

        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int y = -RADIUS; y <= RADIUS; y++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    cursor.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    if (!client.world.isChunkLoaded(cursor)) continue;

                    Block block = client.world.getBlockState(cursor).getBlock();
                    if (isOre(block)) {
                        BlockPos resultPos = cursor.toImmutable();
                        found.add(new FoundOre(resultPos, block, origin.getSquaredDistance(resultPos)));
                    }
                }
            }
        }

        found.sort(Comparator.comparingDouble(FoundOre::distanceSquared));
        return found.size() > MAX_RESULTS ? new ArrayList<>(found.subList(0, MAX_RESULTS)) : found;
    }

    private static boolean isOre(Block block) {
        return block == Blocks.IRON_ORE
            || block == Blocks.DEEPSLATE_IRON_ORE
            || block == Blocks.DIAMOND_ORE
            || block == Blocks.DEEPSLATE_DIAMOND_ORE;
    }

    public record FoundOre(BlockPos position, Block block, double distanceSquared) {}
}

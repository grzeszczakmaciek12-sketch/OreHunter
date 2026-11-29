package pl.orehunter;

import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;

public final class OreHunterAutomation {
    private static boolean autoWalk;
    private static boolean autoMine;
    private static boolean autoCollect = true;
    private static BlockPos target;
    private static BlockPos miningTarget;
    private static int scanCooldown;

    private OreHunterAutomation() {}

    public static boolean isAutoWalk() { return autoWalk; }
    public static boolean isAutoMine() { return autoMine; }
    public static boolean isAutoCollect() { return autoCollect; }
    public static void toggleWalk() { autoWalk = !autoWalk; }
    public static void toggleMine() { autoMine = !autoMine; }
    public static void toggleCollect() { autoCollect = !autoCollect; }

    public static void stop(MinecraftClient client) {
        autoWalk = false;
        autoMine = false;
        target = null;
        miningTarget = null;
        releaseMovement(client);
        if (client.interactionManager != null) client.interactionManager.cancelBlockBreaking();
    }

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) {
            releaseMovement(client);
            return;
        }
        if (!autoWalk && !autoMine) {
            releaseMovement(client);
            return;
        }

        // Pick up nearby drops first; the player must walk close enough for vanilla pickup.
        if (autoWalk && autoCollect) {
            ItemEntity drop = client.world.getEntitiesByClass(
                ItemEntity.class, client.player.getBoundingBox().expand(12.0),
                entity -> entity.isAlive()
            ).stream().min(Comparator.comparingDouble(e -> e.squaredDistanceTo(client.player))).orElse(null);

            if (drop != null) {
                Vec3d dropPos = drop.getPos();
                if (client.player.getPos().squaredDistanceTo(dropPos) > 1.6) {
                    aimAt(client, dropPos);
                    client.options.forwardKey.setPressed(true);
                } else {
                    releaseMovement(client);
                }
                return;
            }
        }

        if (target == null || client.world.getBlockState(target).isAir() || scanCooldown-- <= 0) {
            List<OreScanner.FoundOre> ores = OreScanner.scan(client);
            target = ores.isEmpty() ? null : ores.get(0).position();
            scanCooldown = 20;
            miningTarget = null;
        }

        if (target == null) {
            releaseMovement(client);
            return;
        }

        Vec3d center = Vec3d.ofCenter(target);
        double distance = client.player.getEyePos().distanceTo(center);
        aimAt(client, center);

        if (distance > 4.2) {
            if (autoWalk) client.options.forwardKey.setPressed(true);
            else releaseMovement(client);
            return;
        }

        releaseMovement(client);
        if (autoMine) {
            Block block = client.world.getBlockState(target).getBlock();
            if (client.world.getBlockState(target).isAir()) {
                target = null;
                miningTarget = null;
                return;
            }
            if (!target.equals(miningTarget)) {
                client.interactionManager.attackBlock(target, Direction.UP);
                miningTarget = target.toImmutable();
            }
            client.interactionManager.updateBlockBreakingProgress(target, Direction.UP);
        } else {
            client.interactionManager.cancelBlockBreaking();
            miningTarget = null;
        }
    }

    private static void aimAt(MinecraftClient client, Vec3d targetPos) {
        Vec3d delta = targetPos.subtract(client.player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        client.player.setYaw((float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0));
        client.player.setPitch((float) -Math.toDegrees(Math.atan2(delta.y, horizontal)));
    }

    private static void releaseMovement(MinecraftClient client) {
        if (client.options != null) client.options.forwardKey.setPressed(false);
    }
}

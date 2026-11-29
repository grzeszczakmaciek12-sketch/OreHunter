package pl.orehunter;

import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class OreHunterAutomation {
    private static boolean autoWalk;
    private static boolean autoMine;
    private static boolean autoCollect = true;
    private static BlockPos target;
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
        if (client.options != null) client.options.forwardKey.setPressed(false);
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

        if (target == null || client.world.getBlockState(target).isAir() || scanCooldown-- <= 0) {
            List<OreScanner.FoundOre> ores = OreScanner.scan(client);
            target = ores.isEmpty() ? null : ores.get(0).position();
            scanCooldown = 20;
        }

        if (target == null) {
            releaseMovement(client);
            return;
        }

        Vec3d eye = client.player.getEyePos();
        Vec3d center = Vec3d.ofCenter(target);
        double distance = eye.distanceTo(center);
        aimAt(client, center);

        if (distance > 4.2) {
            if (autoWalk) {
                client.options.forwardKey.setPressed(true);
            } else {
                releaseMovement(client);
            }
            return;
        }

        releaseMovement(client);
        if (autoMine) {
            Block block = client.world.getBlockState(target).getBlock();
            if (client.world.getBlockState(target).isAir()) {
                target = null;
                return;
            }
            client.interactionManager.attackBlock(target, Direction.UP);
            client.interactionManager.updateBlockBreakingProgress(target, Direction.UP);
        }
    }

    private static void aimAt(MinecraftClient client, Vec3d targetPos) {
        Vec3d delta = targetPos.subtract(client.player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float yaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        client.player.setYaw(yaw);
        client.player.setPitch(pitch);
    }

    private static void releaseMovement(MinecraftClient client) {
        if (client.options != null) client.options.forwardKey.setPressed(false);
    }
}

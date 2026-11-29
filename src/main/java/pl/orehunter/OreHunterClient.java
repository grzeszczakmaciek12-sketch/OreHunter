package pl.orehunter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class OreHunterClient implements ClientModInitializer {
    private static final int SCAN_RADIUS = 16;
    private static final int MAX_RESULTS = 8;
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.orehunter.open_gui", net.minecraft.client.util.InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.orehunter"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                client.setScreen(new OreHunterScreen());
            }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("orehunter")
                .then(ClientCommandManager.literal("scan").executes(context -> {
                    scan();
                    return 1;
                }))
            )
        );
    }

    public static void scan() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        BlockPos origin = client.player.getBlockPos();
        List<FoundOre> found = new ArrayList<>();
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int x = -SCAN_RADIUS; x <= SCAN_RADIUS; x++) {
            for (int y = -SCAN_RADIUS; y <= SCAN_RADIUS; y++) {
                for (int z = -SCAN_RADIUS; z <= SCAN_RADIUS; z++) {
                    pos.set(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
                    if (!client.world.isChunkLoaded(pos)) continue;
                    Block block = client.world.getBlockState(pos).getBlock();
                    if (isTarget(block)) {
                        BlockPos immutable = pos.toImmutable();
                        found.add(new FoundOre(immutable, block, origin.getSquaredDistance(immutable)));
                    }
                }
            }
        }

        found.sort(Comparator.comparingDouble(FoundOre::distanceSquared));
        client.player.sendMessage(Text.literal("[OreHunter] Znaleziono " + found.size()
            + " rud żelaza/diamentu w załadowanym obszarze."), false);
        for (int i = 0; i < Math.min(MAX_RESULTS, found.size()); i++) {
            FoundOre ore = found.get(i);
            BlockPos p = ore.position();
            client.player.sendMessage(Text.literal("- " + ore.block().getName().getString()
                + " @ " + p.getX() + ", " + p.getY() + ", " + p.getZ()
                + " (" + Math.round(Math.sqrt(ore.distanceSquared())) + " bloków)"), false);
        }
    }

    private static boolean isTarget(Block block) {
        return block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE
            || block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE;
    }

    private record FoundOre(BlockPos position, Block block, double distanceSquared) {}
}

package pl.orehunter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public final class OreHunterScreen extends Screen {
    private List<OreScanner.FoundOre> results = List.of();
    private String status = "Ready to scan nearby loaded blocks";

    public OreHunterScreen() { super(Text.literal("OreHunter")); }

    @Override
    protected void init() {
        int left = (width - 300) / 2;
        int top = Math.max(34, (height - 230) / 2);
        addDrawableChild(ButtonWidget.builder(Text.literal("SCAN NEARBY ORES"), button -> runScan())
            .dimensions(left + 18, top + 102, 264, 24).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
            .dimensions(left + 18, top + 196, 264, 20).build());
    }

    private void runScan() {
        results = OreScanner.scan(MinecraftClient.getInstance());
        status = "Scan complete - " + results.size() + " result(s)";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = (width - 300) / 2;
        int top = Math.max(34, (height - 230) / 2);
        context.fill(left - 2, top - 2, left + 302, top + 232, 0xFF42D6A4);
        context.fill(left, top, left + 300, top + 230, 0xF0101724);
        context.fill(left, top, left + 300, top + 42, 0xFF18283A);
        context.drawTextWithShadow(textRenderer, Text.literal("ORE HUNTER"), left + 18, top + 12, 0xFF66F0BD);
        context.drawTextWithShadow(textRenderer, Text.literal("FABRIC  /  MINECRAFT 1.21.4"), left + 18, top + 28, 0xFFB7C7D9);
        context.drawTextWithShadow(textRenderer, Text.literal("NEARBY SCANNER"), left + 18, top + 58, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal(status), left + 18, top + 79, 0xFFB7C7D9);
        int y = top + 137;
        if (results.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.literal("Iron ore  /  Diamond ore"), left + 18, y, 0xFF8EA3B8);
            context.drawTextWithShadow(textRenderer, Text.literal("Scan a 16-block radius around you."), left + 18, y + 15, 0xFF8EA3B8);
        } else {
            for (int i = 0; i < Math.min(3, results.size()); i++) {
                OreScanner.FoundOre ore = results.get(i);
                var p = ore.position();
                context.drawTextWithShadow(textRenderer,
                    Text.literal(ore.block().getName().getString() + " [" + p.getX() + ", " + p.getY() + ", " + p.getZ() + "]"),
                    left + 18, y + i * 15, 0xFFE7F2FA);
            }
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}

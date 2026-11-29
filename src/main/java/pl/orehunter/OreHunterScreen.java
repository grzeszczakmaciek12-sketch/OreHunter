package pl.orehunter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public final class OreHunterScreen extends Screen {
    private List<OreScanner.FoundOre> results = List.of();
    private String status = "Ready - scan nearby loaded blocks";

    public OreHunterScreen() { super(Text.literal("OreHunter")); }

    @Override
    protected void init() {
        int left = (width - 340) / 2;
        int top = Math.max(20, (height - 286) / 2);
        addDrawableChild(ButtonWidget.builder(Text.literal("SCAN NEARBY ORES"), b -> runScan())
            .dimensions(left + 18, top + 92, 304, 22).build());
        addDrawableChild(ButtonWidget.builder(walkLabel(), b -> {
            OreHunterAutomation.toggleWalk();
            refreshButtons();
        }).dimensions(left + 18, top + 122, 147, 22).build());
        addDrawableChild(ButtonWidget.builder(mineLabel(), b -> {
            OreHunterAutomation.toggleMine();
            refreshButtons();
        }).dimensions(left + 175, top + 122, 147, 22).build());
        addDrawableChild(ButtonWidget.builder(collectLabel(), b -> {
            OreHunterAutomation.toggleCollect();
            refreshButtons();
        }).dimensions(left + 18, top + 151, 304, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("STOP ALL"), b -> {
            OreHunterAutomation.stop(MinecraftClient.getInstance());
            refreshButtons();
            status = "Automation stopped";
        }).dimensions(left + 18, top + 181, 147, 22).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("DONE"), b -> close())
            .dimensions(left + 175, top + 181, 147, 22).build());
    }

    private Text walkLabel() { return Text.literal("AutoWalk: " + onOff(OreHunterAutomation.isAutoWalk())); }
    private Text mineLabel() { return Text.literal("AutoMine: " + onOff(OreHunterAutomation.isAutoMine())); }
    private Text collectLabel() { return Text.literal("AutoCollect: " + onOff(OreHunterAutomation.isAutoCollect())); }
    private String onOff(boolean enabled) { return enabled ? "ON" : "OFF"; }

    private void refreshButtons() {
        clearChildren();
        init();
    }

    private void runScan() {
        results = OreScanner.scan(MinecraftClient.getInstance());
        status = "Found " + results.size() + " nearby ore block(s)";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = (width - 340) / 2;
        int top = Math.max(20, (height - 286) / 2);
        context.fill(left - 2, top - 2, left + 342, top + 288, 0xFF42D6A4);
        context.fill(left, top, left + 340, top + 286, 0xF0101724);
        context.fill(left, top, left + 340, top + 42, 0xFF18283A);
        context.drawTextWithShadow(textRenderer, Text.literal("ORE HUNTER"), left + 18, top + 11, 0xFF66F0BD);
        context.drawTextWithShadow(textRenderer, Text.literal("FABRIC  /  MINECRAFT 1.21.4"), left + 18, top + 27, 0xFFB7C7D9);
        context.drawTextWithShadow(textRenderer, Text.literal(status), left + 18, top + 69, 0xFFE7F2FA);
        context.drawTextWithShadow(textRenderer, Text.literal("Automation only where server rules allow it."), left + 18, top + 213, 0xFFFFD18A);
        int y = top + 239;
        if (results.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.literal("Targets: Iron Ore + Diamond Ore"), left + 18, y, 0xFF8EA3B8);
        } else {
            var ore = results.get(0);
            var p = ore.position();
            context.drawTextWithShadow(textRenderer,
                Text.literal("Nearest: " + ore.block().getName().getString() + " @ " + p.getX() + ", " + p.getY() + ", " + p.getZ()),
                left + 18, y, 0xFF8EA3B8);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}

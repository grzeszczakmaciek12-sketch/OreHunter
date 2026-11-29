package pl.orehunter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class OreHunterScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 210;

    public OreHunterScreen() {
        super(Text.literal("OreHunter"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int buttonWidth = 250;
        int buttonLeft = (this.width - buttonWidth) / 2;

        addDrawableChild(ButtonWidget.builder(Text.literal("⌕  SKANUJ OKOLICĘ"), button -> {
            OreHunterClient.scan();
        }).dimensions(buttonLeft, top + 105, buttonWidth, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("ZAMKNIJ"), button -> close())
            .dimensions(buttonLeft, top + 145, buttonWidth, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        context.fill(left - 2, top - 2, right + 2, bottom + 2, 0xFF49D6A0);
        context.fill(left, top, right, bottom, 0xF0101724);
        context.fill(left, top, right, top + 54, 0xFF18283B);
        context.fill(left, top + 53, right, top + 55, 0xFF49D6A0);

        context.drawTextWithShadow(this.textRenderer, Text.literal("OREHUNTER"),
            left + 18, top + 15, 0xFF70F0B7);
        context.drawTextWithShadow(this.textRenderer, Text.literal("FABRIC  •  MINECRAFT 1.21.4"),
            left + 18, top + 32, 0xFFB8C7D9);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Skanuje załadowane bloki w pobliżu."),
            left + 25, top + 72, 0xFFE5EDF5);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Rudy: żelazo  •  diamenty"),
            left + 25, top + 86, 0xFF9FB2C8);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}

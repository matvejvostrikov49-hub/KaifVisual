package ru.kaifvisual.ui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.kaifvisual.module.Module;
import ru.kaifvisual.module.ModuleManager;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL = 0xEE15171D, HEADER = 0xFF20232C;
    private static final int ROW = 0xFF292D38, ROW_ON = 0xFF354B43;
    private static final int TEXT = 0xFFF1F2F5, MUTED = 0xFF9BA3B4;

    public ClickGuiScreen() { super(Text.literal("KaifVisual")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int x = width / 2 - 115, y = height / 2 - 92, w = 230, h = 184;
        context.fill(x, y, x + w, y + h, PANEL);
        context.fill(x, y, x + w, y + 28, HEADER);
        context.drawText(textRenderer, "KAIFVISUAL", x + 12, y + 9, TEXT, false);
        context.drawText(textRenderer, "1.21.4 | FABRIC", x + w - 91, y + 10, MUTED, false);
        int rowY = y + 36;
        for (Module module : ModuleManager.all()) {
            context.fill(x + 8, rowY, x + w - 8, rowY + 29, module.isEnabled() ? ROW_ON : ROW);
            context.drawText(textRenderer, module.name(), x + 17, rowY + 6, TEXT, false);
            context.drawText(textRenderer, module.isEnabled() ? "ON" : "OFF", x + w - 37, rowY + 6,
                    module.isEnabled() ? 0xFF7DE0A6 : MUTED, false);
            rowY += 34;
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int x = width / 2 - 115, firstY = height / 2 - 92 + 36, row = 0;
            for (Module module : ModuleManager.all()) {
                int top = firstY + row * 34;
                if (mouseX >= x + 8 && mouseX <= x + 222 && mouseY >= top && mouseY <= top + 29) {
                    module.setEnabled(!module.isEnabled());
                    return true;
                }
                row++;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    @Override public boolean shouldPause() { return false; }
}

package ru.kaifvisual.ui;

import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import ru.kaifvisual.KaifVisualClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import ru.kaifvisual.config.ClientConfig;
import ru.kaifvisual.module.Module;
import ru.kaifvisual.module.ModuleManager;
import ru.kaifvisual.module.impl.AimAssistModule;
import ru.kaifvisual.module.impl.TriggerBotModule;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL = 0xEE15171D, HEADER = 0xFF20232C;
    private static final int ROW = 0xFF292D38, ROW_ON = 0xFF354B43;
    private static final int TEXT = 0xFFF1F2F5, MUTED = 0xFF9BA3B4;
    private Module settingsModule;
    private Module waitingForKey;
    private int draggingSlider = -1;

    public ClickGuiScreen() { super(Text.literal("KaifVisual")); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        if (settingsModule == null) renderModuleList(context);
        else renderSettings(context, mouseX, mouseY);
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderModuleList(DrawContext context) {
        int x = width / 2 - 135, y = height / 2 - 112, w = 270, h = 224;
        context.fill(x, y, x + w, y + h, PANEL);
        context.fill(x, y, x + w, y + 29, HEADER);
        context.drawText(textRenderer, "KAIFVISUAL", x + 12, y + 10, TEXT, false);
        context.drawText(textRenderer, "1.21.4 | FABRIC", x + w - 98, y + 10, MUTED, false);
        int rowY = y + 38;
        for (Module module : ModuleManager.all()) {
            context.fill(x + 8, rowY, x + w - 8, rowY + 34,
                    module.isEnabled() ? ROW_ON : ROW);
            context.drawText(textRenderer, module.name(), x + 17, rowY + 12, TEXT, false);
            context.drawText(textRenderer, module.isEnabled() ? "ON" : "OFF",
                    x + w - 63, rowY + 12, module.isEnabled() ? 0xFF7DE0A6 : MUTED, false);
            String keyLabel = waitingForKey == module ? "PRESS KEY..." : KaifVisualClient.boundKeyName(module);
            context.drawText(textRenderer, keyLabel, x + w - 126, rowY + 12,
                    waitingForKey == module ? 0xFFFFD479 : MUTED, false);
            if (hasSettings(module)) {
                context.fill(x + w - 48, rowY + 5, x + w - 12, rowY + 29, HEADER);
                context.drawText(textRenderer, "SET", x + w - 43, rowY + 13, TEXT, false);
            }
            rowY += 42;
        }
        String hint = waitingForKey == null
                ? "LMB: toggle | SET: settings | MMB: bind key"
                : "Press a key to bind | ESC: cancel";
        context.drawText(textRenderer, hint, x + 12, y + h - 16, MUTED, false);
    }

    private boolean hasSettings(Module module) {
        return module instanceof AimAssistModule || module instanceof TriggerBotModule;
    }

    private void renderSettings(DrawContext context, int mouseX, int mouseY) {
        int x = width / 2 - 150, y = height / 2 - 112, w = 300, h = 224;
        context.fill(x, y, x + w, y + h, PANEL);
        context.fill(x, y, x + w, y + 30, HEADER);
        context.drawText(textRenderer, settingsModule.name() + " SETTINGS", x + 12, y + 10, TEXT, false);
        context.fill(x + w - 55, y + 5, x + w - 8, y + 25, ROW);
        context.drawText(textRenderer, "BACK", x + w - 49, y + 11, TEXT, false);

        if (settingsModule instanceof AimAssistModule aim) {
            drawSlider(context, x, y, 0, "Range", aim.getRange(), 1, 6,
                    String.format(java.util.Locale.ROOT, "%.1f blocks", aim.getRange()));
            drawSlider(context, x, y, 1, "Max angle", aim.getMaxAngle(), 5, 90,
                    String.format(java.util.Locale.ROOT, "%.0f deg", aim.getMaxAngle()));
            drawSlider(context, x, y, 2, "Smoothing", aim.getSmoothing(), 0.02, 0.50,
                    String.format(java.util.Locale.ROOT, "%.2f", aim.getSmoothing()));
        } else if (settingsModule instanceof TriggerBotModule trigger) {
            drawToggle(context, x, y, 0, "Players only", trigger.isPlayersOnly());
            drawToggle(context, x, y, 1, "Respect attack cooldown", trigger.isRespectCooldown());
            drawSlider(context, x, y, 2, "Minimum cooldown", trigger.getMinimumCooldown(), 0.1, 1.0,
                    String.format(java.util.Locale.ROOT, "%.2f", trigger.getMinimumCooldown()));
            drawSlider(context, x, y, 3, "Hit delay", trigger.getHitDelayTicks(), 0, 20,
                    trigger.getHitDelayTicks() + " ticks");
        }
        context.drawText(textRenderer, "Changes are saved automatically",
                x + 12, y + h - 16, MUTED, false);
    }

    private void drawSlider(DrawContext context, int x, int y, int index, String label,
                            double value, double min, double max, String valueText) {
        int top = y + 43 + index * 39;
        context.drawText(textRenderer, label + ": " + valueText, x + 12, top, TEXT, false);
        int left = x + 12, right = x + 285, barY = top + 17;
        context.fill(left, barY, right, barY + 5, 0xFF414653);
        double fraction = Math.max(0, Math.min(1, (value - min) / (max - min)));
        int knob = left + (int) (fraction * (right - left));
        context.fill(left, barY, knob, barY + 5, 0xFF70C99A);
        context.fill(knob - 3, barY - 3, knob + 4, barY + 8, TEXT);
    }

    private void drawToggle(DrawContext context, int x, int y, int index, String label, boolean enabled) {
        int top = y + 48 + index * 34;
        context.fill(x + 12, top, x + 288, top + 26, ROW);
        context.drawText(textRenderer, label, x + 20, top + 9, TEXT, false);
        context.drawText(textRenderer, enabled ? "ON" : "OFF", x + 250, top + 9,
                enabled ? 0xFF7DE0A6 : MUTED, false);
    }

    private int panelX() { return width / 2 - 150; }
    private int panelY() { return height / 2 - 112; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 2 && settingsModule == null) {
            int x = width / 2 - 135, firstY = height / 2 - 112 + 38, row = 0;
            for (Module module : ModuleManager.all()) {
                int top = firstY + row * 42;
                if (mouseX >= x + 8 && mouseX <= x + 262 && mouseY >= top && mouseY <= top + 34) {
                    waitingForKey = module;
                    return true;
                }
                row++;
            }
            return true;
        }
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (settingsModule == null) {
            int x = width / 2 - 135, firstY = height / 2 - 112 + 38, row = 0;
            for (Module module : ModuleManager.all()) {
                int top = firstY + row * 42;
                if (mouseX >= x + 8 && mouseX <= x + 222 && mouseY >= top && mouseY <= top + 34) {
                    module.setEnabled(!module.isEnabled());
                    ClientConfig.save();
                    return true;
                }
                if (hasSettings(module) && mouseX >= x + 222 && mouseX <= x + 262
                        && mouseY >= top && mouseY <= top + 34) {
                    settingsModule = module;
                    return true;
                }
                row++;
            }
        } else {
            int x = panelX(), y = panelY();
            if (mouseX >= x + 245 && mouseX <= x + 292 && mouseY >= y + 5 && mouseY <= y + 25) {
                settingsModule = null;
                draggingSlider = -1;
                return true;
            }
            if (settingsModule instanceof TriggerBotModule trigger) {
                for (int i = 0; i < 2; i++) {
                    int top = y + 48 + i * 34;
                    if (mouseX >= x + 12 && mouseX <= x + 288 && mouseY >= top && mouseY <= top + 26) {
                        if (i == 0) trigger.setPlayersOnly(!trigger.isPlayersOnly());
                        else trigger.setRespectCooldown(!trigger.isRespectCooldown());
                        ClientConfig.save();
                        return true;
                    }
                }
            }
            int sliderCount = settingsModule instanceof AimAssistModule ? 3 : 0;
            for (int i = 0; i < sliderCount; i++) {
                int top = y + 60 + i * 39;
                if (mouseX >= x + 12 && mouseX <= x + 285 && mouseY >= top - 4 && mouseY <= top + 12) {
                    draggingSlider = i;
                    updateSlider(mouseX);
                    return true;
                }
            }
            if (settingsModule instanceof TriggerBotModule && mouseY >= y + 60 + 2 * 39 - 4
                    && mouseY <= y + 60 + 3 * 39 + 12) {
                draggingSlider = 2 + Math.max(0, Math.min(1, (int) ((mouseY - (y + 60 + 2 * 39)) / 39)));
                updateSlider(mouseX);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }


    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingForKey = null;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_UNKNOWN) return true;
            KaifVisualClient.rebind(waitingForKey, keyCode, scanCode);
            waitingForKey = null;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void updateSlider(double mouseX) {
        int x = panelX();
        double fraction = Math.max(0, Math.min(1, (mouseX - (x + 12)) / 273.0));
        if (settingsModule instanceof AimAssistModule aim) {
            if (draggingSlider == 0) aim.setRange(1.0 + fraction * 5.0);
            if (draggingSlider == 1) aim.setMaxAngle((float) (5.0 + fraction * 85.0));
            if (draggingSlider == 2) aim.setSmoothing((float) (0.02 + fraction * 0.48));
        } else if (settingsModule instanceof TriggerBotModule trigger) {
            if (draggingSlider == 2) trigger.setMinimumCooldown((float) (0.1 + fraction * 0.9));
            if (draggingSlider == 3) trigger.setHitDelayTicks((int) Math.round(fraction * 20));
        }
        ClientConfig.save();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && draggingSlider >= 0) {
            updateSlider(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingSlider >= 0) {
            draggingSlider = -1;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause() { return false; }
}

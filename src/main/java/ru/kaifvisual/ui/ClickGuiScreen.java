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
import ru.kaifvisual.module.impl.ElytraTargetModule;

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
        else renderSettings(context);
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderModuleList(DrawContext context) {
        int x = width / 2 - 135, y = height / 2 - 133, w = 270, h = 266;
        context.fill(x, y, x + w, y + h, PANEL);
        context.fill(x, y, x + w, y + 29, HEADER);
        context.drawText(textRenderer, "KAIFVISUAL", x + 12, y + 10, TEXT, false);
        context.drawText(textRenderer, "1.21.4 | FABRIC", x + w - 98, y + 10, MUTED, false);
        int rowY = y + 38;
        for (Module module : ModuleManager.all()) {
            context.fill(x + 8, rowY, x + w - 8, rowY + 34, module.isEnabled() ? ROW_ON : ROW);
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
        String hint = waitingForKey == null ? "LMB: toggle | SET: settings | MMB: bind key"
                : "Press a key to bind | ESC: cancel";
        context.drawText(textRenderer, hint, x + 12, y + h - 16, MUTED, false);
    }

    private boolean hasSettings(Module module) {
        return module instanceof AimAssistModule || module instanceof TriggerBotModule || module instanceof ElytraTargetModule;
    }

    private void renderSettings(DrawContext context) {
        int x = panelX(), y = panelY(), w = 310, h = 320;
        context.fill(x, y, x + w, y + h, PANEL);
        context.fill(x, y, x + w, y + 30, HEADER);
        context.drawText(textRenderer, settingsModule.name() + " SETTINGS", x + 12, y + 10, TEXT, false);
        context.fill(x + w - 55, y + 5, x + w - 8, y + 25, ROW);
        context.drawText(textRenderer, "BACK", x + w - 49, y + 11, TEXT, false);

        if (settingsModule instanceof AimAssistModule aim) {
            drawSlider(context, x, y, 0, "Target range", aim.getRange(), 1, 8,
                    String.format(java.util.Locale.ROOT, "%.1f blocks", aim.getRange()));
            drawSlider(context, x, y, 1, "FOV / detection angle", aim.getMaxAngle(), 5, 180,
                    String.format(java.util.Locale.ROOT, "%.0f deg", aim.getMaxAngle()));
            drawSlider(context, x, y, 2, "Tracking response", aim.getSmoothing(), 1.0, 24.0,
                    String.format(java.util.Locale.ROOT, "%.1f /s", aim.getSmoothing()));
            drawSlider(context, x, y, 3, "Max turn speed", aim.getMaxTurnSpeed(), 30.0, 720.0,
                    String.format(java.util.Locale.ROOT, "%.0f deg/s", aim.getMaxTurnSpeed()));
        } else if (settingsModule instanceof ElytraTargetModule elytra) {
            drawToggle(context, x, y, 0, "Only while gliding", elytra.isOnlyWhileFlying());
            drawSlider(context, x, y, 0, "Target range", elytra.getRange(), 4, 96,
                    String.format(java.util.Locale.ROOT, "%.0f blocks", elytra.getRange()));
            drawSlider(context, x, y, 1, "Detection angle", elytra.getMaxAngle(), 5, 180,
                    String.format(java.util.Locale.ROOT, "%.0f deg", elytra.getMaxAngle()));
            drawSlider(context, x, y, 2, "Tracking response", elytra.getSmoothing(), 0.5, 18,
                    String.format(java.util.Locale.ROOT, "%.1f /s", elytra.getSmoothing()));
            drawSlider(context, x, y, 3, "Max turn speed", elytra.getMaxTurnSpeed(), 15, 720,
                    String.format(java.util.Locale.ROOT, "%.0f deg/s", elytra.getMaxTurnSpeed()));
            drawSlider(context, x, y, 4, "Target prediction", elytra.getLead(), 0, 0.8,
                    String.format(java.util.Locale.ROOT, "%.2f", elytra.getLead()));
        } else if (settingsModule instanceof TriggerBotModule trigger) {
            drawToggle(context, x, y, 0, "Players only", trigger.isPlayersOnly());
            drawToggle(context, x, y, 1, "Respect attack cooldown", trigger.isRespectCooldown());
            drawSlider(context, x, y, 0, "Attack interval", trigger.getAttackIntervalMs(), 50, 1000,
                    trigger.getAttackIntervalMs() + " ms");
            drawSlider(context, x, y, 1, "Minimum cooldown", trigger.getMinimumCooldown(), 0.1, 1.0,
                    String.format(java.util.Locale.ROOT, "%.2f", trigger.getMinimumCooldown()));
            drawSlider(context, x, y, 2, "Extra hit delay", trigger.getHitDelayTicks(), 0, 20,
                    trigger.getHitDelayTicks() + " ticks");
        }
        context.drawText(textRenderer, "Changes are saved automatically", x + 12, y + h - 16, MUTED, false);
    }

    private void drawSlider(DrawContext context, int x, int y, int index, String label,
                            double value, double min, double max, String valueText) {
        int base = settingsModule instanceof TriggerBotModule ? 112 : (settingsModule instanceof ElytraTargetModule ? 80 : 43);
        int top = y + base + index * 39;
        context.drawText(textRenderer, label + ": " + valueText, x + 12, top, TEXT, false);
        int left = x + 12, right = x + 298, barY = top + 17;
        context.fill(left, barY, right, barY + 5, 0xFF414653);
        double fraction = Math.max(0, Math.min(1, (value - min) / (max - min)));
        int knob = left + (int) (fraction * (right - left));
        context.fill(left, barY, knob, barY + 5, 0xFF70C99A);
        context.fill(knob - 3, barY - 3, knob + 4, barY + 8, TEXT);
    }

    private void drawToggle(DrawContext context, int x, int y, int index, String label, boolean enabled) {
        int top = y + 42 + index * 31;
        context.fill(x + 12, top, x + 298, top + 25, ROW);
        context.drawText(textRenderer, label, x + 20, top + 8, TEXT, false);
        context.drawText(textRenderer, enabled ? "ON" : "OFF", x + 260, top + 8,
                enabled ? 0xFF7DE0A6 : MUTED, false);
    }

    private int panelX() { return width / 2 - 155; }
    private int panelY() { return height / 2 - 160; }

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
                    module.setEnabled(!module.isEnabled()); ClientConfig.save(); return true;
                }
                if (hasSettings(module) && mouseX >= x + 222 && mouseX <= x + 262
                        && mouseY >= top && mouseY <= top + 34) {
                    settingsModule = module; return true;
                }
                row++;
            }
        } else {
            int x = panelX(), y = panelY();
            if (mouseX >= x + 255 && mouseX <= x + 302 && mouseY >= y + 5 && mouseY <= y + 25) {
                settingsModule = null; draggingSlider = -1; return true;
            }
            if (settingsModule instanceof ElytraTargetModule elytra) {
                int top = y + 42;
                if (mouseX >= x + 12 && mouseX <= x + 298 && mouseY >= top && mouseY <= top + 25) {
                    elytra.setOnlyWhileFlying(!elytra.isOnlyWhileFlying());
                    ClientConfig.save(); return true;
                }
            }
            if (settingsModule instanceof TriggerBotModule trigger) {
                for (int i = 0; i < 2; i++) {
                    int top = y + 42 + i * 31;
                    if (mouseX >= x + 12 && mouseX <= x + 298 && mouseY >= top && mouseY <= top + 25) {
                        if (i == 0) trigger.setPlayersOnly(!trigger.isPlayersOnly());
                        else trigger.setRespectCooldown(!trigger.isRespectCooldown());
                        ClientConfig.save(); return true;
                    }
                }
            }
            int count = settingsModule instanceof ElytraTargetModule ? 5 : (settingsModule instanceof AimAssistModule ? 4 : 3);
            int base = settingsModule instanceof TriggerBotModule ? 112 : (settingsModule instanceof ElytraTargetModule ? 80 : 43);
            for (int i = 0; i < count; i++) {
                int top = y + base + i * 39;
                if (mouseX >= x + 12 && mouseX <= x + 298 && mouseY >= top + 13 && mouseY <= top + 28) {
                    draggingSlider = i; updateSlider(mouseX); return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForKey != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) { waitingForKey = null; return true; }
            if (keyCode == GLFW.GLFW_KEY_UNKNOWN) return true;
            KaifVisualClient.rebind(waitingForKey, keyCode, scanCode);
            waitingForKey = null; return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void updateSlider(double mouseX) {
        int x = panelX();
        double fraction = Math.max(0, Math.min(1, (mouseX - (x + 12)) / 286.0));
        if (settingsModule instanceof AimAssistModule aim) {
            if (draggingSlider == 0) aim.setRange(1.0 + fraction * 7.0);
            if (draggingSlider == 1) aim.setMaxAngle((float) (5.0 + fraction * 175.0));
            if (draggingSlider == 2) aim.setSmoothing((float) (1.0 + fraction * 23.0));
            if (draggingSlider == 3) aim.setMaxTurnSpeed((float) (30.0 + fraction * 690.0));
        } else if (settingsModule instanceof ElytraTargetModule elytra) {
            if (draggingSlider == 0) elytra.setRange(4.0 + fraction * 92.0);
            if (draggingSlider == 1) elytra.setMaxAngle((float) (5.0 + fraction * 175.0));
            if (draggingSlider == 2) elytra.setSmoothing((float) (0.5 + fraction * 17.5));
            if (draggingSlider == 3) elytra.setMaxTurnSpeed((float) (15.0 + fraction * 705.0));
            if (draggingSlider == 4) elytra.setLead((float) (fraction * 0.8));
        } else if (settingsModule instanceof TriggerBotModule trigger) {
            if (draggingSlider == 0) trigger.setAttackIntervalMs((int) Math.round(50 + fraction * 950));
            if (draggingSlider == 1) trigger.setMinimumCooldown((float) (0.1 + fraction * 0.9));
            if (draggingSlider == 2) trigger.setHitDelayTicks((int) Math.round(fraction * 20));
        }
        ClientConfig.save();
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && draggingSlider >= 0) { updateSlider(mouseX); return true; }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingSlider >= 0) { draggingSlider = -1; return true; }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause() { return false; }
}

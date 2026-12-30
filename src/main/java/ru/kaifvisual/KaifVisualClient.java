package ru.kaifvisual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import ru.kaifvisual.config.ClientConfig;
import ru.kaifvisual.module.Module;
import ru.kaifvisual.module.ModuleManager;
import ru.kaifvisual.module.impl.AimAssistModule;
import ru.kaifvisual.module.impl.AuraModule;
import ru.kaifvisual.module.impl.HitColorModule;
import ru.kaifvisual.module.impl.TriggerBotModule;
import ru.kaifvisual.module.impl.ElytraTargetModule;
import ru.kaifvisual.ui.ClickGuiScreen;

import java.util.ArrayList;
import java.util.List;

public final class KaifVisualClient implements ClientModInitializer {
    private static KeyBinding openGui;
    private static KeyBinding toggleHud;
    private static KeyBinding toggleAmbient;
    private static KeyBinding toggleHitColor;
    private static KeyBinding toggleColdown;
    private static KeyBinding toggleElytraTarget;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        openGui = register("key.kaifvisual.open_gui", GLFW.GLFW_KEY_P);
        toggleHud = register("key.kaifvisual.toggle_hud", GLFW.GLFW_KEY_F6);
        toggleAmbient = register("key.kaifvisual.toggle_ambient", GLFW.GLFW_KEY_F7);
        toggleHitColor = register("key.kaifvisual.toggle_hitcolor", GLFW.GLFW_KEY_F8);
        toggleColdown = register("key.kaifvisual.toggle_coldown", GLFW.GLFW_KEY_F9);
        toggleElytraTarget = register("key.kaifvisual.toggle_elytratarget", GLFW.GLFW_KEY_F10);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            handleToggle(toggleHud, AuraModule.class);
            handleToggle(toggleAmbient, TriggerBotModule.class);
            handleToggle(toggleHitColor, HitColorModule.class);
            handleToggle(toggleColdown, AimAssistModule.class);
            handleToggle(toggleElytraTarget, ElytraTargetModule.class);
            ModuleManager.tick();
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> renderEnabledModules(drawContext));

        WorldRenderEvents.START.register(context -> {
            AuraModule aura = ModuleManager.get(AuraModule.class);
            if (aura != null && aura.isEnabled()) aura.onRenderFrame();
            AimAssistModule aim = ModuleManager.get(AimAssistModule.class);
            if (aim != null && aim.isEnabled()) aim.onRenderFrame();
            ElytraTargetModule elytra = ModuleManager.get(ElytraTargetModule.class);
            if (elytra != null && elytra.isEnabled()) elytra.onRenderFrame();
        });
    }

    private static void renderEnabledModules(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        List<String> enabled = new ArrayList<>();
        for (Module module : ModuleManager.all()) {
            if (module.isEnabled()) enabled.add(module.name());
        }
        if (enabled.isEmpty()) return;

        int screenWidth = client.getWindow().getScaledWidth();
        int y = 8;
        int lineHeight = client.textRenderer.fontHeight + 4;

        for (String name : enabled) {
            Text label = Text.literal(name);
            int textWidth = client.textRenderer.getWidth(label);
            int right = screenWidth - 8;
            int left = right - textWidth - 12;
            context.fill(left, y, right, y + lineHeight, 0xA010131A);
            context.fill(left, y, left + 2, y + lineHeight, 0xFF55D98A);
            context.drawTextWithShadow(client.textRenderer, label, left + 7, y + 2, 0xFFFFFFFF);
            y += lineHeight + 2;
        }
    }

    public static boolean rebind(Module module, int keyCode, int scanCode) {
        KeyBinding binding = bindingFor(module);
        if (binding == null) return false;
        binding.setBoundKey(InputUtil.fromKeyCode(keyCode, scanCode));
        KeyBinding.updateKeysByCode();
        MinecraftClient.getInstance().options.write();
        return true;
    }

    public static String boundKeyName(Module module) {
        KeyBinding binding = bindingFor(module);
        return binding == null ? "UNBOUND" : binding.getBoundKeyLocalizedText().getString();
    }

    private static KeyBinding bindingFor(Module module) {
        if (module instanceof AuraModule) return toggleHud;
        if (module instanceof TriggerBotModule) return toggleAmbient;
        if (module instanceof HitColorModule) return toggleHitColor;
        if (module instanceof AimAssistModule) return toggleColdown;
        if (module instanceof ElytraTargetModule) return toggleElytraTarget;
        return null;
    }

    private static KeyBinding register(String translationKey, int defaultKey) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey, InputUtil.Type.KEYSYM, defaultKey, "category.kaifvisual"
        ));
    }

    private static void handleToggle(KeyBinding binding, Class<? extends Module> type) {
        while (binding.wasPressed()) {
            Module module = ModuleManager.get(type);
            if (module != null) {
                module.setEnabled(!module.isEnabled());
                ClientConfig.save();
            }
        }
    }
}

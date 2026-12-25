package ru.kaifvisual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import ru.kaifvisual.config.ClientConfig;
import ru.kaifvisual.module.Module;
import ru.kaifvisual.module.ModuleManager;
import ru.kaifvisual.module.impl.AimAssistModule;
import ru.kaifvisual.module.impl.AuraModule;
import ru.kaifvisual.module.impl.HitColorModule;
import ru.kaifvisual.module.impl.TriggerBotModule;
import ru.kaifvisual.ui.ClickGuiScreen;

public final class KaifVisualClient implements ClientModInitializer {
    private static KeyBinding openGui;
    private static KeyBinding toggleHud;
    private static KeyBinding toggleAmbient;
    private static KeyBinding toggleHitColor;
    private static KeyBinding toggleColdown;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        openGui = register("key.kaifvisual.open_gui", GLFW.GLFW_KEY_P);
        toggleHud = register("key.kaifvisual.toggle_hud", GLFW.GLFW_KEY_F6);
        toggleAmbient = register("key.kaifvisual.toggle_ambient", GLFW.GLFW_KEY_F7);
        toggleHitColor = register("key.kaifvisual.toggle_hitcolor", GLFW.GLFW_KEY_F8);
        toggleColdown = register("key.kaifvisual.toggle_coldown", GLFW.GLFW_KEY_F9);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            handleToggle(toggleHud, AuraModule.class);
            handleToggle(toggleAmbient, TriggerBotModule.class);
            handleToggle(toggleHitColor, HitColorModule.class);
            handleToggle(toggleColdown, AimAssistModule.class);
            ModuleManager.tick();
        });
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

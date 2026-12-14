package ru.kaifvisual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import ru.kaifvisual.module.ModuleManager;
import ru.kaifvisual.ui.ClickGuiScreen;

public final class KaifVisualClient implements ClientModInitializer {
    public static final String MOD_ID = "kaifvisual";
    private static KeyBinding openGui;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kaifvisual.open_gui", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_P, "category.kaifvisual"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
        });
    }
}

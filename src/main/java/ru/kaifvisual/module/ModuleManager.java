package ru.kaifvisual.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ru.kaifvisual.config.ClientConfig;
import ru.kaifvisual.module.impl.AimAssistModule;
import ru.kaifvisual.module.impl.AuraModule;
import ru.kaifvisual.module.impl.HitColorModule;
import ru.kaifvisual.module.impl.TriggerBotModule;
import ru.kaifvisual.module.impl.ElytraTargetModule;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private ModuleManager() { }

    public static void init() {
        if (!MODULES.isEmpty()) return;
        MODULES.add(new HitColorModule());
        MODULES.add(new TriggerBotModule());
        MODULES.add(new AuraModule());
        MODULES.add(new AimAssistModule());
        MODULES.add(new ElytraTargetModule());
        ClientConfig.load();
    }

    public static void tick() {
        for (Module module : MODULES) {
            if (module.isEnabled()) module.onTick();
        }
    }

    public static <T extends Module> T get(Class<T> type) {
        for (Module module : MODULES) {
            if (type.isInstance(module)) return type.cast(module);
        }
        return null;
    }

    public static List<Module> all() {
        return Collections.unmodifiableList(MODULES);
    }
}

package ru.kaifvisual.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ru.kaifvisual.module.impl.AimAssistModule;
import ru.kaifvisual.module.impl.AuraModule;
import ru.kaifvisual.module.impl.HitColorModule;
import ru.kaifvisual.module.impl.TriggerBotModule;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private ModuleManager() { }
    public static void init() {
        if (!MODULES.isEmpty()) return;
        MODULES.add(new HitColorModule());
        MODULES.add(new TriggerBotModule());
        MODULES.add(new AuraModule());
        MODULES.add(new AimAssistModule());
    }
    public static List<Module> all() { return Collections.unmodifiableList(MODULES); }
}

package ru.kaifvisual.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.MinecraftClient;
import ru.kaifvisual.module.ModuleManager;
import ru.kaifvisual.module.impl.AimAssistModule;
import ru.kaifvisual.module.impl.TriggerBotModule;
import ru.kaifvisual.module.impl.HitColorModule;

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private ClientConfig() { }

    private static Path configPath() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve("kaifvisual.json");
    }

    public static void load() {
        Path path = configPath();
        if (!Files.exists(path)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            AimAssistModule aim = ModuleManager.get(AimAssistModule.class);
            TriggerBotModule trigger = ModuleManager.get(TriggerBotModule.class);
            loadEnabled(root, "ambient", TriggerBotModule.class);
            loadEnabled(root, "hitColor", HitColorModule.class);
            loadEnabled(root, "coldown", AimAssistModule.class);
            HitColorModule hitBoxes = ModuleManager.get(HitColorModule.class);
            if (hitBoxes != null && root.has("hitBoxesExpansion")) hitBoxes.setExpansion(root.get("hitBoxesExpansion").getAsFloat());
            if (aim != null && root.has("aimAssist")) {
                JsonObject a = root.getAsJsonObject("aimAssist");
                if (a.has("range")) aim.setRange(a.get("range").getAsDouble());
                if (a.has("maxAngle")) aim.setMaxAngle(a.get("maxAngle").getAsFloat());
                if (a.has("smoothing")) aim.setSmoothing(a.get("smoothing").getAsFloat());
                if (a.has("maxTurnSpeed")) aim.setMaxTurnSpeed(a.get("maxTurnSpeed").getAsFloat());
            }
            if (trigger != null && root.has("triggerBot")) {
                JsonObject t = root.getAsJsonObject("triggerBot");
                if (t.has("playersOnly")) trigger.setPlayersOnly(t.get("playersOnly").getAsBoolean());
                if (t.has("respectCooldown")) trigger.setRespectCooldown(t.get("respectCooldown").getAsBoolean());
                if (t.has("minimumCooldown")) trigger.setMinimumCooldown(t.get("minimumCooldown").getAsFloat());
                if (t.has("hitDelayTicks")) trigger.setHitDelayTicks(t.get("hitDelayTicks").getAsInt());
                if (t.has("attackIntervalMs")) trigger.setAttackIntervalMs(t.get("attackIntervalMs").getAsInt());
            }
        } catch (Exception exception) {
            System.err.println("[KaifVisual] Could not load config: " + exception.getMessage());
        }
    }

    private static void loadEnabled(JsonObject root, String key, Class<? extends ru.kaifvisual.module.Module> type) {
        ru.kaifvisual.module.Module module = ModuleManager.get(type);
        if (module != null && root.has(key)) module.setEnabled(root.get(key).getAsBoolean());
    }

    private static void saveEnabled(JsonObject root, String key, Class<? extends ru.kaifvisual.module.Module> type) {
        ru.kaifvisual.module.Module module = ModuleManager.get(type);
        if (module != null) root.addProperty(key, module.isEnabled());
    }

    public static void save() {
        AimAssistModule aim = ModuleManager.get(AimAssistModule.class);
        TriggerBotModule trigger = ModuleManager.get(TriggerBotModule.class);
        if (aim == null || trigger == null) return;
        JsonObject root = new JsonObject();
        saveEnabled(root, "ambient", TriggerBotModule.class);
        saveEnabled(root, "hitColor", HitColorModule.class);
        saveEnabled(root, "coldown", AimAssistModule.class);
        HitColorModule hitBoxes = ModuleManager.get(HitColorModule.class);
        if (hitBoxes != null) root.addProperty("hitBoxesExpansion", hitBoxes.expansion());
        JsonObject a = new JsonObject();
        a.addProperty("range", aim.getRange());
        a.addProperty("maxAngle", aim.getMaxAngle());
        a.addProperty("smoothing", aim.getSmoothing());
        a.addProperty("maxTurnSpeed", aim.getMaxTurnSpeed());
        root.add("aimAssist", a);
        JsonObject t = new JsonObject();
        t.addProperty("playersOnly", trigger.isPlayersOnly());
        t.addProperty("respectCooldown", trigger.isRespectCooldown());
        t.addProperty("minimumCooldown", trigger.getMinimumCooldown());
        t.addProperty("hitDelayTicks", trigger.getHitDelayTicks());
        t.addProperty("attackIntervalMs", trigger.getAttackIntervalMs());
        root.add("triggerBot", t);
        try {
            Path path = configPath();
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(root));
        } catch (IOException exception) {
            System.err.println("[KaifVisual] Could not save config: " + exception.getMessage());
        }
    }
}

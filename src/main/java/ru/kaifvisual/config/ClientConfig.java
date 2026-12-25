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

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private ClientConfig() { }

    private static Path configPath() {
        return MinecraftClient.getInstance().runDirectory.toPath()
                .resolve("config").resolve("kaifvisual.json");
    }

    public static void load() {
        Path path = configPath();
        if (!Files.exists(path)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            AimAssistModule aim = ModuleManager.get(AimAssistModule.class);
            TriggerBotModule trigger = ModuleManager.get(TriggerBotModule.class);
            if (aim != null && root.has("aimAssist")) {
                JsonObject a = root.getAsJsonObject("aimAssist");
                if (a.has("range")) aim.setRange(a.get("range").getAsDouble());
                if (a.has("maxAngle")) aim.setMaxAngle(a.get("maxAngle").getAsFloat());
                if (a.has("smoothing")) aim.setSmoothing(a.get("smoothing").getAsFloat());
            }
            if (trigger != null && root.has("triggerBot")) {
                JsonObject t = root.getAsJsonObject("triggerBot");
                if (t.has("playersOnly")) trigger.setPlayersOnly(t.get("playersOnly").getAsBoolean());
                if (t.has("respectCooldown")) trigger.setRespectCooldown(t.get("respectCooldown").getAsBoolean());
                if (t.has("minimumCooldown")) trigger.setMinimumCooldown(t.get("minimumCooldown").getAsFloat());
                if (t.has("hitDelayTicks")) trigger.setHitDelayTicks(t.get("hitDelayTicks").getAsInt());
            }
        } catch (Exception exception) {
            System.err.println("[KaifVisual] Could not load config: " + exception.getMessage());
        }
    }

    public static void save() {
        AimAssistModule aim = ModuleManager.get(AimAssistModule.class);
        TriggerBotModule trigger = ModuleManager.get(TriggerBotModule.class);
        if (aim == null || trigger == null) return;
        JsonObject root = new JsonObject();
        JsonObject a = new JsonObject();
        a.addProperty("range", aim.getRange());
        a.addProperty("maxAngle", aim.getMaxAngle());
        a.addProperty("smoothing", aim.getSmoothing());
        root.add("aimAssist", a);
        JsonObject t = new JsonObject();
        t.addProperty("playersOnly", trigger.isPlayersOnly());
        t.addProperty("respectCooldown", trigger.isRespectCooldown());
        t.addProperty("minimumCooldown", trigger.getMinimumCooldown());
        t.addProperty("hitDelayTicks", trigger.getHitDelayTicks());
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

package ru.kaifvisual.module.impl;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import ru.kaifvisual.module.Module;

public final class HitColorModule extends Module {
    private static final double RANGE = 12.0;
    private final Set<UUID> highlighted = new HashSet<>();

    public HitColorModule() {
        super("HitColor", "Highlights nearby players with the vanilla glowing outline.");
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || !player.isAlive()
                    || client.player.squaredDistanceTo(player) > RANGE * RANGE) continue;
            if (!player.isGlowing()) {
                player.setGlowing(true);
                highlighted.add(player.getUuid());
            }
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world != null) {
            for (PlayerEntity player : client.world.getPlayers()) {
                if (highlighted.contains(player.getUuid())) player.setGlowing(false);
            }
        }
        highlighted.clear();
    }
}

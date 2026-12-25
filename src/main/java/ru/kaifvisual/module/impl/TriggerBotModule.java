package ru.kaifvisual.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import ru.kaifvisual.module.Module;

public final class TriggerBotModule extends Module {
    public TriggerBotModule() {
        super("Ambient", "Attacks a living entity under the crosshair when the weapon is ready.");
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null
                || !(client.crosshairTarget instanceof EntityHitResult hit)) return;

        if (!(hit.getEntity() instanceof LivingEntity target)
                || target == client.player || !target.isAlive()
                || !client.player.canSee(target)) return;

        if (client.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
        }
    }
}

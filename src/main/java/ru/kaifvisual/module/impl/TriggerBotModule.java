package ru.kaifvisual.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import ru.kaifvisual.module.Module;

public final class TriggerBotModule extends Module {
    private boolean playersOnly = false;
    private boolean respectCooldown = true;
    private float minimumCooldown = 1.0f;
    private int hitDelayTicks = 0;
    private int attackIntervalMs = 250;
    private long lastAttackNanos = 0L;
    private int delayCounter = 0;
    private boolean wasTargeting = false;

    public TriggerBotModule() {
        super("Ambient", "Trigger Bot with configurable target and attack interval.");
    }

    public boolean isPlayersOnly() { return playersOnly; }
    public void setPlayersOnly(boolean value) { playersOnly = value; }
    public boolean isRespectCooldown() { return respectCooldown; }
    public void setRespectCooldown(boolean value) { respectCooldown = value; }
    public float getMinimumCooldown() { return minimumCooldown; }
    public void setMinimumCooldown(float value) { minimumCooldown = Math.max(0.1f, Math.min(1.0f, value)); }
    public int getHitDelayTicks() { return hitDelayTicks; }
    public void setHitDelayTicks(int value) { hitDelayTicks = Math.max(0, Math.min(20, value)); }
    public int getAttackIntervalMs() { return attackIntervalMs; }
    public void setAttackIntervalMs(int value) { attackIntervalMs = Math.max(50, Math.min(1000, value)); }

    private void resetTargetState() {
        wasTargeting = false;
        delayCounter = 0;
        lastAttackNanos = 0L;
    }

    @Override
    protected void onDisable() {
        resetTargetState();
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null
                || !(client.crosshairTarget instanceof EntityHitResult hit)) {
            resetTargetState();
            return;
        }

        if (!(hit.getEntity() instanceof LivingEntity target)
                || target == client.player || !target.isAlive()
                || !client.player.canSee(target)
                || (playersOnly && !(target instanceof PlayerEntity))) {
            resetTargetState();
            return;
        }

        // A newly acquired target gets an immediate first attack.
        // The configured interval applies only to attacks after that first hit.
        if (!wasTargeting) {
            wasTargeting = true;
            lastAttackNanos = 0L;
            delayCounter = 0;
        } else if (delayCounter < hitDelayTicks) {
            delayCounter++;
            return;
        }

        if (respectCooldown && client.player.getAttackCooldownProgress(0.5f) < minimumCooldown) return;

        long now = System.nanoTime();
        if (lastAttackNanos != 0L && now - lastAttackNanos < attackIntervalMs * 1_000_000L) return;

        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(Hand.MAIN_HAND);
        lastAttackNanos = now;
        delayCounter = 0;
    }
}

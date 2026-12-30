package ru.kaifvisual.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import ru.kaifvisual.module.Module;

public final class AuraModule extends Module {
    private static final double TARGET_RANGE = 4.2;
    private static final double ATTACK_RANGE = 3.2;
    // Lower response and a turn-speed cap prevent instant snap rotations.
    private static final float SMOOTHING = 3.2f;
    private static final float MAX_TURN_SPEED = 110.0f;

    private PlayerEntity lockedTarget;
    private long lastFrameNanos;

    public AuraModule() {
        super("Hud", "Smoothly tracks the nearest visible player and attacks in range.");
    }

    @Override
    protected void onDisable() {
        lockedTarget = null;
        lastFrameNanos = 0L;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null || !isValid(client, lockedTarget)) return;

        if (client.player.squaredDistanceTo(lockedTarget) <= ATTACK_RANGE * ATTACK_RANGE
                && client.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
            client.interactionManager.attackEntity(client.player, lockedTarget);
            client.player.swingHand(Hand.MAIN_HAND);
        }
    }

    public void onRenderFrame() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) {
            lockedTarget = null;
            lastFrameNanos = 0L;
            return;
        }

        long now = System.nanoTime();
        float frameSeconds = lastFrameNanos == 0L ? 1.0f / 60.0f
                : MathHelper.clamp((now - lastFrameNanos) / 1_000_000_000.0f, 0.001f, 0.05f);
        lastFrameNanos = now;

        if (!isValid(client, lockedTarget)
                || client.player.squaredDistanceTo(lockedTarget) > TARGET_RANGE * TARGET_RANGE) {
            lockedTarget = client.world.getPlayers().stream()
                    .filter(player -> isValid(client, player))
                    .filter(player -> client.player.squaredDistanceTo(player) <= TARGET_RANGE * TARGET_RANGE)
                    .min((a, b) -> Double.compare(client.player.squaredDistanceTo(a),
                            client.player.squaredDistanceTo(b)))
                    .orElse(null);
        }
        if (lockedTarget == null) return;

        Vec3d delta = lockedTarget.getEyePos().subtract(client.player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float wantedYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float wantedPitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));

        float response = 1.0f - (float) Math.exp(-SMOOTHING * frameSeconds);
        float maxTurn = MAX_TURN_SPEED * frameSeconds;
        float yawDelta = MathHelper.wrapDegrees(wantedYaw - client.player.getYaw());
        float pitchDelta = wantedPitch - client.player.getPitch();
        float yawStep = MathHelper.clamp(yawDelta * response, -maxTurn, maxTurn);
        float pitchStep = MathHelper.clamp(pitchDelta * response, -maxTurn * 0.65f, maxTurn * 0.65f);

        float yaw = client.player.getYaw() + yawStep;
        client.player.setYaw(yaw);
        client.player.setHeadYaw(yaw);
        client.player.setBodyYaw(yaw);
        client.player.setPitch(MathHelper.clamp(client.player.getPitch() + pitchStep, -90.0f, 90.0f));
    }

    private boolean isValid(MinecraftClient client, PlayerEntity player) {
        return player != null && player != client.player && player.isAlive() && !player.isSpectator()
                && !player.isInvisible() && client.player.canSee(player);
    }
}

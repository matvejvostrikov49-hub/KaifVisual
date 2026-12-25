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
    private static final float ROTATION_SPEED = 0.42f;

    public AuraModule() {
        super("Hud", "Selects the nearest visible player, aims and attacks in range.");
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null) return;

        PlayerEntity target = client.world.getPlayers().stream()
                .filter(p -> p != client.player && p.isAlive() && !p.isSpectator()
                        && !p.isInvisible() && client.player.canSee(p))
                .filter(p -> client.player.squaredDistanceTo(p) <= TARGET_RANGE * TARGET_RANGE)
                .min((a, b) -> Double.compare(client.player.squaredDistanceTo(a),
                        client.player.squaredDistanceTo(b)))
                .orElse(null);

        if (target == null) return;
        rotateTo(client, target);

        if (client.player.squaredDistanceTo(target) <= ATTACK_RANGE * ATTACK_RANGE
                && client.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private static void rotateTo(MinecraftClient client, PlayerEntity target) {
        Vec3d delta = target.getEyePos().subtract(client.player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float wantedYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float wantedPitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        float yaw = client.player.getYaw()
                + MathHelper.wrapDegrees(wantedYaw - client.player.getYaw()) * ROTATION_SPEED;
        float pitch = client.player.getPitch()
                + MathHelper.wrapDegrees(wantedPitch - client.player.getPitch()) * ROTATION_SPEED;
        client.player.setYaw(yaw);
        client.player.setHeadYaw(yaw);
        client.player.setBodyYaw(yaw);
        client.player.setPitch(MathHelper.clamp(pitch, -90.0f, 90.0f));
    }
}

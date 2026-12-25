package ru.kaifvisual.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import ru.kaifvisual.module.Module;

public final class AimAssistModule extends Module {
    private double range = 5.0;
    private float maxAngle = 38.0f;
    private float smoothing = 0.16f;

    public AimAssistModule() {
        super("Coldown", "Aim Assist with configurable range, angle and smoothing.");
    }

    public double getRange() { return range; }
    public void setRange(double value) { range = MathHelper.clamp(value, 1.0, 6.0); }
    public float getMaxAngle() { return maxAngle; }
    public void setMaxAngle(float value) { maxAngle = MathHelper.clamp(value, 5.0f, 90.0f); }
    public float getSmoothing() { return smoothing; }
    public void setSmoothing(float value) { smoothing = MathHelper.clamp(value, 0.02f, 0.50f); }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) return;

        PlayerEntity target = client.world.getPlayers().stream()
                .filter(p -> p != client.player && p.isAlive() && !p.isSpectator()
                        && !p.isInvisible() && client.player.canSee(p))
                .filter(p -> client.player.squaredDistanceTo(p) <= range * range)
                .min((a, b) -> Double.compare(client.player.squaredDistanceTo(a),
                        client.player.squaredDistanceTo(b)))
                .orElse(null);
        if (target == null) return;

        Vec3d delta = target.getEyePos().subtract(client.player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float wantedYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float wantedPitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        float yawDelta = MathHelper.wrapDegrees(wantedYaw - client.player.getYaw());
        float pitchDelta = MathHelper.wrapDegrees(wantedPitch - client.player.getPitch());
        if (Math.abs(yawDelta) > maxAngle) return;

        float yaw = client.player.getYaw() + yawDelta * smoothing;
        float pitch = client.player.getPitch() + pitchDelta * smoothing;
        client.player.setYaw(yaw);
        client.player.setHeadYaw(yaw);
        client.player.setBodyYaw(yaw);
        client.player.setPitch(MathHelper.clamp(pitch, -90.0f, 90.0f));
    }
}

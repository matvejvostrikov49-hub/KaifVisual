package ru.kaifvisual.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import ru.kaifvisual.module.Module;

public final class AimAssistModule extends Module {
    private double range = 5.0;
    private float maxAngle = 65.0f;
    private float smoothing = 0.02f;
    private float maxTurnSpeed = 0.75f;
    private PlayerEntity lockedTarget;

    public AimAssistModule() {
        super("Coldown", "Smooth aim assistance with configurable range and FOV.");
    }

    public double getRange() { return range; }
    public void setRange(double value) { range = MathHelper.clamp(value, 1.0, 8.0); }
    public float getMaxAngle() { return maxAngle; }
    public void setMaxAngle(float value) { maxAngle = MathHelper.clamp(value, 5.0f, 180.0f); }
    public float getSmoothing() { return smoothing; }
    public void setSmoothing(float value) { smoothing = MathHelper.clamp(value, 0.01f, 0.25f); }
    public float getMaxTurnSpeed() { return maxTurnSpeed; }
    public void setMaxTurnSpeed(float value) { maxTurnSpeed = MathHelper.clamp(value, 0.5f, 12.0f); }

    @Override
    protected void onDisable() { lockedTarget = null; }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null) {
            lockedTarget = null;
            return;
        }

        PlayerEntity target = null;
        if (lockedTarget != null && isValid(client, lockedTarget)
                && client.player.squaredDistanceTo(lockedTarget) <= range * range) {
            float yawToLocked = yawTo(client.player.getEyePos(), lockedTarget.getEyePos());
            float angleToLocked = Math.abs(MathHelper.wrapDegrees(yawToLocked - client.player.getYaw()));
            if (angleToLocked <= Math.min(180.0f, maxAngle * 1.6f)) target = lockedTarget;
        }

        if (target == null) {
            lockedTarget = null;
            target = client.world.getPlayers().stream()
                    .filter(p -> isValid(client, p))
                    .filter(p -> client.player.squaredDistanceTo(p) <= range * range)
                    .filter(p -> Math.abs(MathHelper.wrapDegrees(
                            yawTo(client.player.getEyePos(), p.getEyePos()) - client.player.getYaw())) <= maxAngle)
                    .min((a, b) -> Double.compare(client.player.squaredDistanceTo(a),
                            client.player.squaredDistanceTo(b)))
                    .orElse(null);
            lockedTarget = target;
        }
        if (target == null) return;

        Vec3d delta = target.getEyePos().subtract(client.player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float wantedYaw = yawTo(client.player.getEyePos(), target.getEyePos());
        float wantedPitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));
        float yawDelta = MathHelper.wrapDegrees(wantedYaw - client.player.getYaw());
        float pitchDelta = wantedPitch - client.player.getPitch();

        // Conservative per-tick cap and easing reduce visible step-like camera movement.
        float yawStep = MathHelper.clamp(yawDelta * smoothing, -maxTurnSpeed, maxTurnSpeed);
        float pitchStep = MathHelper.clamp(pitchDelta * smoothing, -maxTurnSpeed * 0.65f,
                maxTurnSpeed * 0.65f);
        client.player.setYaw(client.player.getYaw() + yawStep);
        client.player.setPitch(MathHelper.clamp(client.player.getPitch() + pitchStep, -90.0f, 90.0f));
    }

    private boolean isValid(MinecraftClient client, PlayerEntity player) {
        return player != client.player && player.isAlive() && !player.isSpectator()
                && !player.isInvisible() && client.player.canSee(player);
    }

    private float yawTo(Vec3d from, Vec3d to) {
        Vec3d delta = to.subtract(from);
        return (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
    }
}

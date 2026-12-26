package ru.kaifvisual.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import ru.kaifvisual.module.Module;

public final class AimAssistModule extends Module {
    private double range = 5.0;
    private float maxAngle = 65.0f;
    private float smoothing = 6.0f; // response per second
    private float maxTurnSpeed = 180.0f; // degrees per second
    private PlayerEntity lockedTarget;
    private long lastFrameNanos;

    public AimAssistModule() {
        super("Coldown", "Smooth aim assistance with configurable range and FOV.");
    }

    public double getRange() { return range; }
    public void setRange(double value) { range = MathHelper.clamp(value, 1.0, 8.0); }
    public float getMaxAngle() { return maxAngle; }
    public void setMaxAngle(float value) { maxAngle = MathHelper.clamp(value, 5.0f, 180.0f); }
    public float getSmoothing() { return smoothing; }
    public void setSmoothing(float value) { smoothing = MathHelper.clamp(value, 1.0f, 24.0f); }
    public float getMaxTurnSpeed() { return maxTurnSpeed; }
    public void setMaxTurnSpeed(float value) { maxTurnSpeed = MathHelper.clamp(value, 30.0f, 720.0f); }

    @Override
    protected void onDisable() {
        lockedTarget = null;
        lastFrameNanos = 0L;
    }

    @Override
    public void onTick() {
        // Rotation is updated from the render event, not at the 20 Hz client-tick rate.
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

        // Frame-time based exponential easing keeps rotation continuous between client ticks.
        float response = 1.0f - (float) Math.exp(-smoothing * frameSeconds);
        float maxFrameTurn = maxTurnSpeed * frameSeconds;
        float yawStep = MathHelper.clamp(yawDelta * response, -maxFrameTurn, maxFrameTurn);
        float pitchStep = MathHelper.clamp(pitchDelta * response,
                -maxFrameTurn * 0.65f, maxFrameTurn * 0.65f);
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

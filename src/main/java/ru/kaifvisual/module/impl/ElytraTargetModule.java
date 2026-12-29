package ru.kaifvisual.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import ru.kaifvisual.module.Module;

/**
 * ElytraTarget tracks a visible player and steers the player's view while gliding.
 * Elytra flight direction in vanilla is controlled by the player's look direction,
 * so steering the camera is also the supported way to influence the flight path.
 */
public final class ElytraTargetModule extends Module {
    private double range = 32.0;
    private float maxAngle = 110.0f;
    private float smoothing = 5.0f;
    private float maxTurnSpeed = 180.0f;
    private float lead = 0.18f;
    private boolean onlyWhileFlying = true;
    private PlayerEntity lockedTarget;
    private long lastFrameNanos;

    public ElytraTargetModule() {
        super("ElytraTarget", "Tracks a visible player and steers your view while gliding.");
    }

    public double getRange() { return range; }
    public void setRange(double value) { range = MathHelper.clamp(value, 4.0, 96.0); }
    public float getMaxAngle() { return maxAngle; }
    public void setMaxAngle(float value) { maxAngle = MathHelper.clamp(value, 5.0f, 180.0f); }
    public float getSmoothing() { return smoothing; }
    public void setSmoothing(float value) { smoothing = MathHelper.clamp(value, 0.5f, 18.0f); }
    public float getMaxTurnSpeed() { return maxTurnSpeed; }
    public void setMaxTurnSpeed(float value) { maxTurnSpeed = MathHelper.clamp(value, 15.0f, 720.0f); }
    public float getLead() { return lead; }
    public void setLead(float value) { lead = MathHelper.clamp(value, 0.0f, 0.8f); }
    public boolean isOnlyWhileFlying() { return onlyWhileFlying; }
    public void setOnlyWhileFlying(boolean value) { onlyWhileFlying = value; }

    @Override
    protected void onDisable() {
        lockedTarget = null;
        lastFrameNanos = 0L;
    }

    public void onRenderFrame() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null
                || (onlyWhileFlying && !client.player.isFallFlying())) {
            lockedTarget = null;
            lastFrameNanos = 0L;
            return;
        }

        long now = System.nanoTime();
        float dt = lastFrameNanos == 0L ? 1.0f / 60.0f
                : MathHelper.clamp((now - lastFrameNanos) / 1_000_000_000.0f, 0.001f, 0.05f);
        lastFrameNanos = now;

        PlayerEntity target = null;
        if (isValid(client, lockedTarget)) {
            double distance = client.player.squaredDistanceTo(lockedTarget);
            float angle = angleTo(client.player.getEyePos(), lockedTarget.getEyePos(),
                    client.player.getYaw(), client.player.getPitch());
            if (distance <= range * range && angle <= Math.min(180.0f, maxAngle * 1.5f)) {
                target = lockedTarget;
            }
        }

        if (target == null) {
            lockedTarget = null;
            target = client.world.getPlayers().stream()
                    .filter(p -> isValid(client, p))
                    .filter(p -> client.player.squaredDistanceTo(p) <= range * range)
                    .filter(p -> angleTo(client.player.getEyePos(), p.getEyePos(),
                            client.player.getYaw(), client.player.getPitch()) <= maxAngle)
                    .min((a, b) -> Double.compare(
                            score(client, a), score(client, b)))
                    .orElse(null);
            lockedTarget = target;
        }
        if (target == null) return;

        // Small velocity lead helps keep the target centered during fast gliding.
        Vec3d predicted = target.getEyePos().add(target.getVelocity().multiply(lead));
        Vec3d delta = predicted.subtract(client.player.getEyePos());
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float wantedYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float wantedPitch = (float) -Math.toDegrees(Math.atan2(delta.y, horizontal));

        float yawDelta = MathHelper.wrapDegrees(wantedYaw - client.player.getYaw());
        float pitchDelta = wantedPitch - client.player.getPitch();
        float response = 1.0f - (float) Math.exp(-smoothing * dt);
        float maxStep = maxTurnSpeed * dt;
        float yawStep = MathHelper.clamp(yawDelta * response, -maxStep, maxStep);
        float pitchStep = MathHelper.clamp(pitchDelta * response, -maxStep * 0.7f, maxStep * 0.7f);
        client.player.setYaw(client.player.getYaw() + yawStep);
        client.player.setPitch(MathHelper.clamp(client.player.getPitch() + pitchStep, -90.0f, 90.0f));
    }

    private boolean isValid(MinecraftClient client, PlayerEntity player) {
        return player != null && player != client.player && player.isAlive()
                && !player.isSpectator() && !player.isInvisible() && client.player.canSee(player);
    }

    private double score(MinecraftClient client, PlayerEntity player) {
        float angle = angleTo(client.player.getEyePos(), player.getEyePos(),
                client.player.getYaw(), client.player.getPitch());
        return angle * 0.7 + Math.sqrt(client.player.squaredDistanceTo(player)) * 0.3;
    }

    private float angleTo(Vec3d from, Vec3d to, float yaw, float pitch) {
        Vec3d d = to.subtract(from);
        double horizontal = Math.sqrt(d.x * d.x + d.z * d.z);
        float targetYaw = (float) (Math.toDegrees(Math.atan2(d.z, d.x)) - 90.0);
        float targetPitch = (float) -Math.toDegrees(Math.atan2(d.y, horizontal));
        float dy = MathHelper.wrapDegrees(targetYaw - yaw);
        float dp = targetPitch - pitch;
        return (float) Math.sqrt(dy * dy + dp * dp);
    }
}

package ru.kaifvisual.module.impl;

import net.minecraft.util.math.MathHelper;
import ru.kaifvisual.module.Module;

public final class HitColorModule extends Module {
    private float expansion = 0.30f;

    public HitColorModule() {
        super("HitBoxes", "Client-side player targeting margin adjustment.");
    }

    public float expansion() { return expansion; }
    public void setExpansion(float value) {
        expansion = MathHelper.clamp(value, 0.0f, 0.60f);
    }
}
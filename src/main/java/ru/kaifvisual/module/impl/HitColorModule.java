package ru.kaifvisual.module.impl;

import ru.kaifvisual.module.Module;

public final class HitColorModule extends Module {
    private static final double EXPANSION = 0.30;

    public HitColorModule() {
        super("HitColor", "Expands player hitboxes on this client for easier targeting.");
    }

    public double expansion() {
        return EXPANSION;
    }
}

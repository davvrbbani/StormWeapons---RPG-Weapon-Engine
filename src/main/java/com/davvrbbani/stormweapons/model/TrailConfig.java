package com.davvrbbani.stormweapons.model;

public final class TrailConfig {
    private final String particle;
    private final int density;
    private final String ability;
    private final int abilityIntervalTicks;

    public TrailConfig(String particle, int density, String ability, int abilityIntervalTicks) {
        this.particle = particle;
        this.density = density > 0 ? density : 3;
        this.ability = ability != null ? ability.toUpperCase().trim() : null;
        this.abilityIntervalTicks = abilityIntervalTicks > 0 ? abilityIntervalTicks : 5;
    }

    public String getParticle() {
        return particle;
    }

    public int getDensity() {
        return density;
    }

    public String getAbility() {
        return ability;
    }

    public int getAbilityIntervalTicks() {
        return abilityIntervalTicks;
    }

    public boolean hasAbility() {
        return ability != null && !ability.isBlank();
    }
}

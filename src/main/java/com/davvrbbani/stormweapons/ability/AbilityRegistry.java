package com.davvrbbani.stormweapons.ability;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AbilityRegistry {
    private final Map<String, Ability> registry = new ConcurrentHashMap<>();

    public void register(Ability ability) {
        if (ability == null) return;
        registry.put(ability.getName().toUpperCase(), ability);
    }

    public Ability get(String name) {
        if (name == null) return null;
        return registry.get(name.toUpperCase());
    }

    public int getRegisteredCount() {
        return registry.size();
    }

    public void clear() {
        registry.clear();
    }
}

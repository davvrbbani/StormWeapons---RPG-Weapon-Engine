package com.davvrbbani.stormweapons.ability;

import com.davvrbbani.stormweapons.model.WeaponAbility;

public interface Ability {
    String getName();
    void execute(AbilityContext context, WeaponAbility config);
}

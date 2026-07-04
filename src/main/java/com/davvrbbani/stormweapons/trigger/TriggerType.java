package com.davvrbbani.stormweapons.trigger;

public enum TriggerType {
    RIGHT_CLICK,
    LEFT_CLICK,
    BOW_SHOOT,
    PROJECTILE_HIT,
    ENTITY_HIT,
    SWAP,
    DROP,
    SNEAK,
    SPRINT,
    KILL,
    HOLDING;

    public static TriggerType fromString(String val) {
        if (val == null) return null;
        try {
            return TriggerType.valueOf(val.toUpperCase().replace("-", "_").trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}

package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;

public class FireProtectionRune extends DamageReductionRune {
    @Config
    public static Double damageReduction = 0.30d;

    @Override
    public String getName() {
        return "Fire Protection";
    }

    @Override
    public String getDescription() {
        return "Reduces damage taken by lava and fire";
    }

    @Override
    public float damageReduction() {
        return damageReduction.floatValue();
    }
}

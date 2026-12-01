package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;

public class MeleeProtectionRune extends DamageReductionRune {
    @Config
    public static Double damageReduction = 0.30d;

    @Override
    public String getName() {
        return "Melee Protection";
    }

    @Override
    public String getDescription() {
        return "Reduces damage taken by melee attacks";
    }

    @Override
    public float damageReduction() {
        return damageReduction.floatValue();
    }
}

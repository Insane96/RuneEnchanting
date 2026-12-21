package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;

public class MeleeProtectionRune extends DamageReductionRune {
    @Config(min = 1, description = DESCRIPTION_DAMAGE_DIVISOR)
    public static Double damageDivisor = 1.7d;

    @Override
    public String getName() {
        return "Melee Protection";
    }

    @Override
    public String getDescription() {
        return "Reduces damage taken by melee attacks";
    }

    @Override
    public float damageDivisor() {
        return damageDivisor.floatValue();
    }
}

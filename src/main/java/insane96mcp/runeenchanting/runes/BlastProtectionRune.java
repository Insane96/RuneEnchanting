package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;

public class BlastProtectionRune extends DamageReductionRune {
    @Config(min = 1, description = DESCRIPTION_DAMAGE_DIVISOR)
    public static Double damageDivisor = 1.7d;

    @Override
    public String getName() {
        return "Blast Protection";
    }

    @Override
    public String getDescription() {
        return "Reduces damage taken by explosions";
    }

    @Override
    public float damageDivisor() {
        return damageDivisor.floatValue();
    }
}

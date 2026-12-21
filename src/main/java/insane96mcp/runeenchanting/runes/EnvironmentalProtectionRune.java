package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;

public class EnvironmentalProtectionRune extends DamageReductionRune {
    @Config(min = 1, description = DESCRIPTION_DAMAGE_DIVISOR)
    public static Double damageDivisor = 1.7d;

    @Override
    public String getName() {
        return "Environmental Protection";
    }

    @Override
    public String getDescription() {
        return "Reduces damage taken from the environment (fire, drowning, suffocation, cactus, freezing, lightning, falling blocks, flying into walls, ...)";
    }

    @Override
    public float damageDivisor() {
        return damageDivisor.floatValue();
    }
}

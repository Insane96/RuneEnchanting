package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;

public class EnvironmentalProtectionRune extends DamageReductionRune {
    @Config
    public static Double damageReduction = 0.30d;

    @Override
    public String getName() {
        return "Environmental Protection";
    }

    @Override
    public String getDescription() {
        return "Reduces damage taken from the environment (fire, drowning, suffocation, cactus, freezing, lightning, falling blocks, flying into walls, ...)";
    }

    @Override
    public float damageReduction() {
        return damageReduction.floatValue();
    }
}

package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.feature.config.Config;

public class BlastProtectionRune extends DamageReductionRune {
    @Config
    public static Double damageReduction = 0.30d;

    @Override
    public String getName() {
        return "Blast Protection";
    }

    @Override
    public String getDescription() {
        return "Reduces damage taken by explosions";
    }

    @Override
    public float damageReduction() {
        return damageReduction.floatValue();
    }
}

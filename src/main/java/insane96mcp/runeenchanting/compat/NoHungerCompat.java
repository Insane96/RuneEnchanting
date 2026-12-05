package insane96mcp.runeenchanting.compat;

import net.neoforged.fml.ModList;

import javax.annotation.Nullable;

/**
 * Checks whether No Hunger is installed (hunger is removed, so extra exhaustion isn't shown in tooltips). Never
 * references No Hunger's classes.
 */
public class NoHungerCompat {
    public static final String MOD_ID = "nohunger";
    @Nullable
    private static Boolean loaded;

    public static boolean isLoaded() {
        if (loaded == null)
            loaded = ModList.get().isLoaded(MOD_ID);
        return loaded;
    }
}

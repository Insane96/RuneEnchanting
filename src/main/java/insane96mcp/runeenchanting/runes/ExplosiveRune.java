package insane96mcp.runeenchanting.runes;

import insane96mcp.insanelib.core.ModNBTData;
import insane96mcp.insanelib.core.feature.config.Config;
import insane96mcp.insanelib.util.WeaponDamageSource;
import insane96mcp.runeenchanting.CurseKnowledge;
import insane96mcp.runeenchanting.RuneEnchanting;
import insane96mcp.runeenchanting.data.provider.REItemTagProvider;
import insane96mcp.runeenchanting.setup.REAttachments;
import insane96mcp.runeenchanting.setup.REMobEffects;
import insane96mcp.runeenchanting.setup.RERunes;
import insane96mcp.runeenchanting.setup.RESoundEvents;
import insane96mcp.runeenchanting.util.REUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentTarget;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;
import java.util.UUID;

public class ExplosiveRune extends Rune {
    ///No longer written (the delay is now the Primed effect), only removed from entities saved with it
    private static final ResourceLocation NBT_LEGACY_TIME = RuneEnchanting.id("explosive/time");
    public static final ResourceLocation NBT_POWER = RuneEnchanting.id("explosive/power");
    public static final ResourceLocation NBT_DESTROY_BLOCKS = RuneEnchanting.id("explosive/destroy_blocks");
    public static final ResourceLocation NBT_ATTACKER = RuneEnchanting.id("explosive/attacker");
    ///Set when the explosion was scheduled by Curse of Explosion, to reveal the curse when it explodes
    public static final ResourceLocation NBT_FROM_CURSE = RuneEnchanting.id("explosive/from_curse");

    @Config(min = 0.1)
    public static Double explosionPower = 0.6d;
    @Config
    public static Boolean destroyBlocks = true;
    @Config(min = 0.05)
    public static Double delaySeconds = 3d;

    @Override
    public String getName() {
        return "Explosive";
    }

    @Override
    public String getDescription() {
        return "Attacks mark the target to explode after a delay";
    }

    @Override
    public @org.jetbrains.annotations.Nullable String getInfo() {
        return "Explosion power: %s, Delay: %ss";
    }

    @Override
    public void addItemsToApplicableTag(IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item> appender) {
        appender.addTag(REItemTagProvider.WEAPONS)
                .addTag(REItemTagProvider.RANGED_WEAPONS);
    }

    @Override
    public void onPostAttack(ServerLevel level, @Nullable ItemStack stack, EnchantmentTarget target, Entity attacked, DamageSource damageSource) {
        if (target != EnchantmentTarget.ATTACKER || !(attacked instanceof LivingEntity))
            return;
        if (!REUtils.isAttackCharged(damageSource))
            return;
        LivingEntity livingAttacked = (LivingEntity) attacked;
        if (!livingAttacked.hasEffect(REMobEffects.PRIMED))
            playPrimedSound(level, attacked);
        applyPrimed(livingAttacked, delaySeconds);
        ModNBTData.put(attacked, NBT_POWER, explosionPower.floatValue());
        ModNBTData.put(attacked, NBT_DESTROY_BLOCKS, destroyBlocks);
        ModNBTData.put(attacked, NBT_ATTACKER, damageSource.getEntity().getUUID());
        attacked.setData(REAttachments.EXPLOSIVE_WEAPON, stack.copy());
        ModNBTData.remove(attacked, NBT_FROM_CURSE);
    }

    @Override
    public void tickTarget(ServerLevel level, LivingEntity entity) {
        tickScheduledExplosion(level, entity);
    }

    /// (Re)applies the Primed effect, resetting the delay. Without particles, the fuse ones are spawned by {@link #tickScheduledExplosion}
    public static void applyPrimed(LivingEntity entity, double delaySeconds) {
        entity.removeEffect(REMobEffects.PRIMED);
        entity.addEffect(new MobEffectInstance(REMobEffects.PRIMED, Math.max(1, (int) (delaySeconds * 20)), 0, false, false, true));
    }

    /// Ticks the explosion scheduled on the entity, by either Explosive or Curse of Explosion (they share the same data).<br>
    /// The entity explodes on the last tick of the Primed effect. It's not done in {@link net.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired}, as that's
    /// fired while vanilla iterates the entity's effects: if the explosion changed them (e.g. a Totem of Undying) the effect would not be removed and would explode again.<br>
    /// If the effect is gone (removed by a command, death, ...) the explosion is defused and its data cleared
    public static void tickScheduledExplosion(ServerLevel level, LivingEntity entity) {
        if (entity.isDeadOrDying())
            return;
        MobEffectInstance primed = entity.getEffect(REMobEffects.PRIMED);
        if (primed == null) {
            if (ModNBTData.contains(entity, NBT_POWER) || ModNBTData.contains(entity, NBT_LEGACY_TIME))
                clearExplosionData(entity);
            return;
        }
        if (primed.getDuration() > 1) {
            spawnFuseParticles(level, entity, primed.getDuration());
            return;
        }
        //Without data (e.g. the effect given with a command) Explosive's values are used
        boolean hasData = ModNBTData.contains(entity, NBT_POWER);
        float power = hasData ? ModNBTData.get(entity, NBT_POWER, Float.class) : explosionPower.floatValue();
        boolean shouldDestroyBlocks = hasData ? ModNBTData.get(entity, NBT_DESTROY_BLOCKS, Boolean.class) : destroyBlocks;
        UUID attackerUUID = ModNBTData.get(entity, NBT_ATTACKER, UUID.class);
        ItemStack weapon = entity.getData(REAttachments.EXPLOSIVE_WEAPON);
        boolean fromCurse = ModNBTData.contains(entity, NBT_FROM_CURSE);
        clearExplosionData(entity);
        entity.removeEffect(REMobEffects.PRIMED);
        Entity attacker = attackerUUID != null ? level.getEntity(attackerUUID) : null;
        // The explosion has no source entity, otherwise the attacker would be excluded from its damage. The attacker is only
        // the causing entity of the damage (no direct entity, so it doesn't count as a melee hit) and the one asked for griefing
        boolean griefing = shouldDestroyBlocks && EventHooks.canEntityGrief(level, attacker);
        // The weapon is only for the drops (e.g. Luck) of the entities killed
        DamageSource damageSource = new WeaponDamageSource(level.damageSources().explosion(null, attacker).typeHolder(), null, attacker,
                weapon == null ? ItemStack.EMPTY : weapon);
        level.explode(null, damageSource, null, entity.getX(), entity.getY(), entity.getZ(), power, false,
                griefing ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE);
        if (fromCurse)
            CurseKnowledge.reveal(entity, RERunes.CURSE_OF_EXPLOSION);
    }

    private static void clearExplosionData(LivingEntity entity) {
        ModNBTData.remove(entity, NBT_LEGACY_TIME);
        ModNBTData.remove(entity, NBT_POWER);
        ModNBTData.remove(entity, NBT_DESTROY_BLOCKS);
        ModNBTData.remove(entity, NBT_ATTACKER);
        ModNBTData.remove(entity, NBT_FROM_CURSE);
        entity.removeData(REAttachments.EXPLOSIVE_WEAPON);
    }

    /// Fuse-like particles at the entity's feet, more frequent as the explosion approaches
    private static void spawnFuseParticles(ServerLevel level, LivingEntity entity, long remainingTicks) {
        int interval = remainingTicks > 40 ? 10 : remainingTicks > 20 ? 5 : 2;
        if (remainingTicks % interval != 0)
            return;
        double y = entity.getY() + 0.1d;
        double spread = entity.getBbWidth() / 2d;
        level.sendParticles(ParticleTypes.SMALL_FLAME, entity.getX(), y, entity.getZ(), 2, spread, 0.05d, spread, 0.04d);
        level.sendParticles(ParticleTypes.SMOKE, entity.getX(), y, entity.getZ(), 3, spread, 0.05d, spread, 0.06d);
    }

    public static void playPrimedSound(ServerLevel level, Entity entity) {
        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), RESoundEvents.EXPLOSIVE.get(), entity.getSoundSource(), 0.6f, 1.2f);
    }

    @Override
    public MutableComponent getInfoComponent() {
        return Component.translatable(getInfoTranslationKey(), explosionPower, delaySeconds);
    }
}

package insane96mcp.runeenchanting.mixin;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import insane96mcp.runeenchanting.RuneHooks;
import insane96mcp.runeenchanting.runes.InvulnerabilityRune;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyExpressionValue(method = "hurt", at = @At(value = "CONSTANT", args = "floatValue=10.0", ordinal = 0))
    private float runeenchanting$invulnerabilityTime(float original) {
        return InvulnerabilityRune.getInvulnerableTime((LivingEntity) (Object) this, original);
    }

    @ModifyExpressionValue(method = "hurt", at = @At(value = "CONSTANT", args = "intValue=10", ordinal = 0))
    private int runeenchanting$hurtDuration(int original) {
        return InvulnerabilityRune.getHurtDuration((LivingEntity) (Object) this, original);
    }

    @ModifyExpressionValue(method = "handleDamageEvent", at = @At(value = "CONSTANT", args = "intValue=10", ordinal = 0))
    private int runeenchanting$hurtDuration2(int original) {
        return InvulnerabilityRune.getHurtDuration((LivingEntity) (Object) this, original);
    }

    @ModifyExpressionValue(method = "animateHurt", at = @At(value = "CONSTANT", args = "intValue=10", ordinal = 0))
    private int runeenchanting$hurtDuration3(int original) {
        return InvulnerabilityRune.getHurtDuration((LivingEntity) (Object) this, original);
    }

    @Inject(method = "onChangedBlock", at = @At("TAIL"))
    private void runeenchanting$onChangedBlock(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        RuneHooks.onLocationChanged(level, (LivingEntity) (Object) this);
    }

    /*
     * Protection runes: applied where vanilla applies the enchantments' protection (after armor and resistance, skipped for
     * bypasses_effects and bypasses_enchantments), multiplied on top of it. Since NeoForge ignores the return value of
     * getDamageAfterMagicAbsorb, the reduction must end up in the setReduction(ENCHANTMENTS, ...) vanilla calls there,
     * which also lets other mods see it in the DamageContainer.
     */

    // Stores 1 - the runes' damage multiplier (0 = no reduction, the default when the method isn't reached, e.g. client side)
    @WrapOperation(method = "getDamageAfterMagicAbsorb", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getDamageProtection(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;)F"))
    private float runeenchanting$computeRuneProtection(ServerLevel level, LivingEntity entity, DamageSource damageSource, Operation<Float> original, @Share("runeProtection") LocalFloatRef runeProtection) {
        runeProtection.set(1f - RuneHooks.getProtectionRuneMultiplier(entity, damageSource));
        return original.call(level, entity, damageSource);
    }

    // Vanilla applies the protection only if the enchantments' protection points are > 0 (`f3 > 0.0F`, the second `> 0` in the method after the resistance one)
    @Expression("? > 0.0")
    @ModifyExpressionValue(method = "getDamageAfterMagicAbsorb", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1))
    private boolean runeenchanting$applyRuneProtection(boolean original, @Share("runeProtection") LocalFloatRef runeProtection) {
        return original || runeProtection.get() > 0f;
    }

    @WrapOperation(method = "getDamageAfterMagicAbsorb", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/CombatRules;getDamageAfterMagicAbsorb(FF)F"))
    private float runeenchanting$reduceByRuneProtection(float damage, float enchantModifiers, Operation<Float> original, @Share("runeProtection") LocalFloatRef runeProtection) {
        return original.call(damage, enchantModifiers) * (1f - runeProtection.get());
    }
}

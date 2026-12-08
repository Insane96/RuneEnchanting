package insane96mcp.runeenchanting.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import insane96mcp.runeenchanting.runes.DoubleJumpRune;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    //Double Jump triggers when jump starts being pressed, read from the movement input (after other mods changed it) instead of the keyboard, so it works with controllers (Controlify) too
    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/ClientHooks;onMovementInputUpdate(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/client/player/Input;)V", shift = At.Shift.AFTER))
    private void runeenchanting$onJumpInput(CallbackInfo ci, @Local(ordinal = 0) boolean wasJumping) {
        LocalPlayer self = (LocalPlayer) (Object) this;
        if (!wasJumping && self.input.jumping)
            DoubleJumpRune.tryDoubleJump(self);
    }
}

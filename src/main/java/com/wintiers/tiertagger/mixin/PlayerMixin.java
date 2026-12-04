package com.wintiers.tiertagger.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.wintiers.tiertagger.tier.TierFormatter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @ModifyReturnValue(method = "getDisplayName", at = @At("RETURN"))
    private Component wintiers$addTier(Component name) {
        Player player = (Player) (Object) this;
        if (!player.level().isClientSide()) {
            return name;
        }
        return TierFormatter.decorate(player.getUUID(), name);
    }
}

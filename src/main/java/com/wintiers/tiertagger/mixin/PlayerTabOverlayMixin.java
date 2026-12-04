package com.wintiers.tiertagger.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.tier.TierFormatter;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    @ModifyReturnValue(method = "getNameForDisplay", at = @At("RETURN"))
    private Component wintiers$addTier(Component name, PlayerInfo info) {
        if (!WinTiersTagger.config().showInTabList()) {
            return name;
        }
        return TierFormatter.decorate(info.getProfile().id(), name);
    }
}

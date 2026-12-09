package com.wintiers.tiertagger.mixin;

import com.wintiers.tiertagger.tier.TierFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Many servers hide the normal nametag and show their own above each player with a text display riding the player.
 * This puts the tier in front of the line of that text which holds the player's name. Only the render state of this
 * frame is changed, never the entity, so the tier is never added twice.
 */
@Mixin(DisplayRenderer.TextDisplayRenderer.class)
public abstract class TextDisplayRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Display$TextDisplay;Lnet/minecraft/client/renderer/entity/state/TextDisplayEntityRenderState;F)V",
            at = @At("RETURN"))
    private void wintiers$addTier(Display.TextDisplay display, TextDisplayEntityRenderState state, float partialTick, CallbackInfo ci) {
        Display.TextDisplay.CachedInfo info = state.cachedInfo;
        if (info == null || !(display.getVehicle() instanceof Player player)) {
            return;
        }
        String name = player.getScoreboardName();
        List<Display.TextDisplay.CachedLine> lines = info.lines();
        for (int i = 0; i < lines.size(); i++) {
            Display.TextDisplay.CachedLine line = lines.get(i);
            if (!plain(line.contents()).contains(name)) {
                continue;
            }
            Optional<Component> prefix = TierFormatter.prefixFor(player.getUUID());
            if (prefix.isEmpty()) {
                return;
            }
            int width = line.width() + Minecraft.getInstance().font.width(prefix.get());
            List<Display.TextDisplay.CachedLine> changed = new ArrayList<>(lines);
            changed.set(i, new Display.TextDisplay.CachedLine(
                    FormattedCharSequence.composite(prefix.get().getVisualOrderText(), line.contents()), width));
            state.cachedInfo = new Display.TextDisplay.CachedInfo(changed, Math.max(info.width(), width));
            return;
        }
    }

    private static String plain(FormattedCharSequence text) {
        StringBuilder builder = new StringBuilder();
        text.accept((index, style, codePoint) -> {
            builder.appendCodePoint(codePoint);
            return true;
        });
        return builder.toString();
    }
}

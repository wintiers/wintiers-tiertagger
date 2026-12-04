package com.wintiers.tiertagger;

import com.mojang.blaze3d.platform.InputConstants;
import com.wintiers.tiertagger.api.WinTiersApi;
import com.wintiers.tiertagger.compat.ScreenAccess;
import com.wintiers.tiertagger.config.TaggerConfig;
import com.wintiers.tiertagger.gui.MenuButton;
import com.wintiers.tiertagger.gui.TaggerScreen;
import com.wintiers.tiertagger.tier.GameModes;
import com.wintiers.tiertagger.tier.TierCache;
import com.wintiers.tiertagger.tier.TierFormatter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WinTiersTagger implements ClientModInitializer {
    public static final String MOD_ID = "wintiers-tiertagger";
    public static final Logger LOGGER = LoggerFactory.getLogger("WinTiers Tier Tagger");

    private static TaggerConfig config;
    private static WinTiersApi api;
    private static TierCache cache;

    @Override
    public void onInitializeClient() {
        config = TaggerConfig.load(FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json"));
        api = new WinTiersApi(version());
        cache = new TierCache(api);
        GameModes.refresh(api);

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        KeyMapping openMenu = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.wintiers-tiertagger.open", InputConstants.UNKNOWN.getValue(), category));
        KeyMapping cycleGameMode = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.wintiers-tiertagger.cycle", InputConstants.UNKNOWN.getValue(), category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                ScreenAccess.open(client, new TaggerScreen(ScreenAccess.current(client)));
            }
            while (cycleGameMode.consumeClick()) {
                cycleGameMode(client);
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> cache.clear());
        MenuButton.register();
    }

    private static void cycleGameMode(Minecraft client) {
        config.setGameMode(GameModes.next(config.gameMode()));
        config.save();
        if (client.player != null) {
            client.player.sendOverlayMessage(Component.translatable("wintiers-tiertagger.overlay.gamemode", TierFormatter.gameModeName(config.gameMode())));
        }
    }

    private static String version() {
        return FabricLoader.getInstance().getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static TaggerConfig config() {
        return config;
    }

    public static WinTiersApi api() {
        return api;
    }

    public static TierCache cache() {
        return cache;
    }
}

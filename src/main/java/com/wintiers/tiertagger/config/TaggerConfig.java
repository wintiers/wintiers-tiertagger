package com.wintiers.tiertagger.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.gui.theme.GuiStyle;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TaggerConfig {
    public static final String BEST_TIER = "best";

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private transient Path path;

    private boolean enabled = true;
    private String gameMode = BEST_TIER;
    private boolean fallbackToBest = true;
    private boolean showRetired = false;
    private boolean showIcons = true;
    private boolean showInTabList = true;
    private boolean showMenuButton = true;
    private GuiStyle guiStyle = GuiStyle.WINTIERS;

    public static TaggerConfig load(Path path) {
        TaggerConfig config = null;
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                config = GSON.fromJson(reader, TaggerConfig.class);
            } catch (IOException | JsonParseException e) {
                WinTiersTagger.LOGGER.warn("Could not read {}, using defaults", path, e);
            }
        }
        if (config == null) {
            config = new TaggerConfig();
        }
        if (config.gameMode == null || config.gameMode.isBlank()) {
            config.gameMode = BEST_TIER;
        }
        if (config.guiStyle == null) {
            config.guiStyle = GuiStyle.WINTIERS;
        }
        config.path = path;
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            WinTiersTagger.LOGGER.warn("Could not save {}", path, e);
        }
    }

    public boolean enabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String gameMode() {
        return gameMode;
    }

    public void setGameMode(String gameMode) {
        this.gameMode = gameMode;
    }

    public boolean fallbackToBest() {
        return fallbackToBest;
    }

    public void setFallbackToBest(boolean fallbackToBest) {
        this.fallbackToBest = fallbackToBest;
    }

    public boolean showRetired() {
        return showRetired;
    }

    public void setShowRetired(boolean showRetired) {
        this.showRetired = showRetired;
    }

    public boolean showIcons() {
        return showIcons;
    }

    public void setShowIcons(boolean showIcons) {
        this.showIcons = showIcons;
    }

    public boolean showInTabList() {
        return showInTabList;
    }

    public void setShowInTabList(boolean showInTabList) {
        this.showInTabList = showInTabList;
    }

    public boolean showMenuButton() {
        return showMenuButton;
    }

    public void setShowMenuButton(boolean showMenuButton) {
        this.showMenuButton = showMenuButton;
    }

    public GuiStyle guiStyle() {
        return guiStyle;
    }

    public void setGuiStyle(GuiStyle guiStyle) {
        this.guiStyle = guiStyle;
    }
}

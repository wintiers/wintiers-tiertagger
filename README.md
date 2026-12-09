# WinTiers Tier Tagger

Display your tiers from https://wintiers.com/ inside Minecraft with this mod.

## Features

- Shows each player's WinTiers tier in front of their name, on nametags and in the tab list
- Also works on servers that draw their own nametags above players
- Pick a gamemode or show everyone's best tier, with an optional fallback to the best tier
- Show Retired: show players' peak tiers instead of their current ones
- Gamemode icons drawn from the game's own textures, so they follow your resource pack
- Search any player and see their skin, points, title, leaderboard position and every tier
- Menus in the WinTiers style, or plain Minecraft menus if you prefer
- A WinTiers button in the Options menu, plus optional key bindings to open the menu and cycle gamemodes
- Works with [Mod Menu](https://modrinth.com/mod/modmenu) when it is installed

## Requirements

| Minecraft     | Fabric Loader | Fabric API | Java |
|---------------|---------------|------------|------|
| 1.21.11       | 0.20.1+       | required   | 21+  |
| 26.1 – 26.1.2 | 0.20.1+       | required   | 25+  |
| 26.2          | 0.20.1+       | required   | 25+  |
| 26.3          | 0.20.1+       | required   | 25+  |

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) and the WinTiers Tier Tagger jar for your Minecraft version.
3. Put both jars in your `mods` folder and start the game.

Open the settings from **Options → WinTiers button** (the crown next to *Credits & Attribution*), from Mod Menu, or with the *Open Tier Tagger* key binding under **Controls → Key Binds**.

## Settings

| Setting              | Default   | Description                                                            |
|----------------------|-----------|------------------------------------------------------------------------|
| Enabled              | On        | Show tiers next to player names                                        |
| Gamemode             | Best Tier | The gamemode whose tier is shown, or each player's best tier           |
| Best Tier If Missing | On        | Show the best tier when a player has none in the chosen gamemode       |
| Show Retired         | Off       | Show each player's peak tier; players without one keep their current tier |
| Gamemode Icons       | On        | Show the gamemode icon in front of the tier                            |
| Tab List             | On        | Also show tiers in the player list                                     |
| Menu Button          | On        | Show the WinTiers button in the Options menu                           |
| GUI Style            | WinTiers  | The look of the Tier Tagger menus: WinTiers or Vanilla                 |

Settings are saved to `config/wintiers-tiertagger.json`.

## Privacy

To look up tiers, the mod sends `wintiers.com` the Minecraft UUIDs of the players on your server's player list and nametags, and any name you search for. Lookups are batched and cached for ten minutes, and the cache is cleared when you leave a server. Nothing else about you or your game is sent. When you open a player's profile, the game loads their skin from Mojang, the same way it does for players you meet in game.

## Building

```sh
./gradlew build                      # Minecraft 26.3 (default)
./gradlew build -Pminecraft=26.2
./gradlew build -Pminecraft=26.1     # works on 26.1, 26.1.1 and 26.1.2
./gradlew build -Pminecraft=1.21.11
```

Jars are written to `build/libs/`. Each supported version has a file in [`versions/`](versions) with its Fabric API and Mod Menu versions.

To run a development client against a local WinTiers API:

```sh
./gradlew runClient -Pwintiers.api=http://localhost:8787/api/tagger/v1
```

## License

[MIT](LICENSE)

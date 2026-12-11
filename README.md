# Pocket Beta

A Minecraft Beta 1.7.3 jar mod that recreates the look and feel of the **Minecraft Pocket Edition 0.2.1 demo**, with a few selective modern additions. It runs in MultiMC.

This repository contains only the mod's changes, as a patch against decompiled Beta 1.7.3, plus build tools. It contains no Minecraft code jars, decompiled source or textures. You build it from your own copies of the game files.

## Features

**PE 0.2.1 look**
- PE title screen with the touch-style Start Game / Join Game / Options tiles, the PE world list header, and the PE textures, font, GUI and mob skins, all taken from your demo APK.
- A creative block picker laid out like the demo's, using its pre-rendered icons, plus an All Items tab.
- Classic fog (whitish haze, fixed light-blue sky), void fog and depth particles near bedrock.
- Eight render distance steps, from 256 blocks down to 16.
- A **Classic Occlusion** lighting option: chunky per-corner shading in the old style.

**Gameplay**
- Survival or Creative per world, with Hunger on or off. Both can be switched from the pause menu.
- Hunger bar, sprinting (double-tap W or hold Left Ctrl), and creative flight (double-tap Space).
- Infinite terrain, crafting for armor and tools, rails and minecarts (push to ride).
- **Nether reactor core**: build the PE pattern of gold, cobblestone and the core, and activate it. It raises a netherrack spire, drops loot, and spawns hostile zombie pigmen.
- **Sky Islands**: build a glowstone frame and pour a water bucket inside to make a blue portal to Beta's floating-islands dimension.
- Nether portals work as normal. Each portal type leads to its own dimension from anywhere.
- Ruby and emerald (ore, gem and block), melon, glowing obsidian, beef and chicken, a blue rose, and a working **quiver**. The quiver is crafted from 3 leather and 1 string and holds 128 arrows; right-click it to fill, sneak-right-click to empty.

**Removed to keep it basic:** redstone, stone bricks, music discs and the jukebox, ghasts.

## Building

Requirements:
- JDK 8 for RetroMCP, and Java 11 or newer to run `tools/BuildRes.java`.
- `git`, `unzip` and a POSIX shell (Git Bash works on Windows).
- [RetroMCP-Java](https://github.com/MCPHackers/RetroMCP-Java/releases) CLI v1.2, saved as `work/RetroMCP-Java-CLI.jar`.
- Your own Minecraft PE 0.2.1 demo APK and a Minecraft 1.7.10 client jar (for the classic emerald textures).

```sh
PE_APK=/path/to/minecraft-pe-0.2.1-demo.apk \
MC1710_JAR=/path/to/minecraft-1.7.10-client.jar \
JAVA8_HOME=/path/to/jdk8 \
./build.sh
```

The first run downloads Beta 1.7.3 through RetroMCP, decompiles it and applies `patches/pocketbeta.patch`. The output is `work/PocketBeta-jarmod.jar`.

Optional third-party textures can be dropped into `custom-textures/`; see the README there.

## Installing in MultiMC

1. Create an instance folder containing everything in `instance/`.
2. Put `PocketBeta-jarmod.jar` in it as `jarmods/pocketbeta.jar`.
3. Put [LegacyFix](https://github.com/betacraftuk/legacyfix) `legacyfix-26.11.2.jar` in the instance's `.minecraft/` folder. The instance's JVM arguments load it, unquoted: `-Dlf.version=b1.7.3 -javaagent:legacyfix-26.11.2.jar`.
4. Launch with Java 8.

## Credits

- Mojang: Minecraft Beta 1.7.3 and Minecraft Pocket Edition. This project is not affiliated with or endorsed by Mojang or Microsoft.
- [RetroMCP-Java](https://github.com/MCPHackers/RetroMCP-Java) for decompiling and recompiling.
- [LegacyFix](https://github.com/betacraftuk/legacyfix) for launching Beta in modern launchers.
- The hunger drumstick sprite design comes from Beta Shader Patcher (MIT License, © 2026 Beta Shader Patcher contributors).

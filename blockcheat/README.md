# Block Cheat Menu — Fabric 1.21.1

A client-side Fabric mod that gives you a block-picker GUI even without operator permissions.

## How to Build

**Requirements:** Java 21, internet connection (to download Gradle + Fabric)

### Steps:
1. Download and install the [Fabric Loom template](https://fabricmc.net/develop/) or just run:

```
./gradlew build
```

On Windows:
```
gradlew.bat build
```

The compiled `.jar` will be in `build/libs/blockcheat-1.0.0.jar`

2. Drop the `.jar` into your `.minecraft/mods/` folder (alongside Fabric API).

## Usage

| Action | Result |
|--------|--------|
| Press **G** in-game | Opens the Block Cheat Menu |
| **Left-click** a block | Gives you 1 of that block |
| **Right-click** a block | Gives you a full stack (64) |
| **Scroll** | Browse all blocks |
| **Search box** | Filter by name |

## Important Note

This mod sends a `/give` command as your player. For this to work on your server,
you need **one** of these:
- Be operator (`/op yourname`) on the server — OR —
- Install a permissions plugin (like LuckPerms) and grant `minecraft.command.give` to yourself

If you're running a **local/LAN world**, just enable cheats when creating the world.

## Dependencies
- Fabric Loader 0.16.5+
- Fabric API 0.102.0+1.21.1.

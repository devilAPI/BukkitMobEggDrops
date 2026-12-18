# MobEggDrops (Reloaded)

A simple Bukkit/Paper plugin that gives mobs a configurable chance to drop their corresponding spawn egg when killed.

This repository is a modernized fork/update of the original [BukkitMobEggDrops](https://github.com/parlough/BukkitMobEggDrops) plugin, updated for current Bukkit/Paper APIs.

## Features

- Configurable drop chance per mob type
- Optional permission check (`mobeggdrops.drops`) before drops are awarded
- `/med` command to reload configuration
- `/medchances` command to view configured chances
- Works with modern spawn egg materials (e.g. `ZOMBIE_SPAWN_EGG`) instead of legacy `MONSTER_EGG` data

## Requirements

- Java 21+
- Paper (or a compatible Bukkit-based server) 1.21+

## Commands

- `/med` - Reloads the plugin configuration (`mobeggdrops.reload`)
- `/medchances` - Shows configured drop chances (`mobeggdrops.chances`)

## Permissions

- `mobeggdrops.reload` - Reload config (default: op)
- `mobeggdrops.chances` - View chances (default: true)
- `mobeggdrops.drops` - Receive egg drops when `check-permission` is enabled (default: op)

## Configuration

`config.yml`:

```yml
check-permission: false
ZOMBIE: 1.0
CREEPER: 1.0
# ... one entry per supported mob type
```

- Chances are percentages (`0` to `100`).
- Set a value to `0` to disable drops for that mob.
- Legacy keys (`MUSHROOM_COW`, `PIG_ZOMBIE`, `SNOWMAN`) are still recognized for compatibility.

## Building

```bash
mvn -B package
```

The built jar will be in `target/`.

## CI

GitHub Actions builds the plugin on pushes/PRs and uploads the jar as a workflow artifact. Tagged releases (`v*`) also publish a GitHub Release with the built jar.

## License

MIT (see [LICENSE](LICENSE)).

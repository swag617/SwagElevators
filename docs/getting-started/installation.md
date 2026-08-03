# Installation

## Requirements

- **Paper or Spigot** 1.21.1+ (the plugin declares `api-version: 1.21` in `plugin.yml`)
- **Java 17** or higher

SwagElevators does not require Vault, PlaceholderAPI, or any economy plugin. It lists
[SwagAPI](https://github.com/swag617/SwagAPI) as a soft dependency (`softdepend` in `plugin.yml`)
purely as a load-order hint — if SwagAPI is installed, SwagElevators loads after it, leaving room
for a shared-service integration later. No SwagAPI services are called today, so installing it is
entirely optional and has no effect on current functionality.

## Steps

1. Download or build the plugin JAR (see [Building from Source](#building-from-source) below if you're compiling it yourself).
2. Drop the JAR into your server's `plugins/` folder.
3. Start (or restart) the server.
4. On first boot the plugin will generate `plugins/SwagElevators/config.yml` automatically.

That's it — there is no setup wizard, no database, and no additional configuration required to start using elevators. Players with the default permissions can place and ride elevators immediately.

## Building from Source

```bash
mvn clean package
```

The compiled JAR will be produced at `target/SwagElevators-1.0.0.jar`.

## Default Permissions

Out of the box:

- Every player can **ride** elevators (`swagelevators.use` defaults to `true`)
- Every player can **dye** elevators (`swagelevators.dye` defaults to `true`)
- Only **operators** can use `/elevators give` to hand out elevator shulkers (`swagelevators.give` defaults to `op`)

See [Permissions](../permissions/permissions.md) for the full list and how to change these with a permissions plugin.

## Next Steps

- [Configuration](configuration.md) — tune cooldown, sounds, particles, and messages
- [Quick Start](quick-start.md) — get your first elevator running in under a minute

# Permissions

SwagElevators defines exactly three permission nodes, declared in `plugin.yml`.

| Permission | Default | Description |
|---|---|---|
| `swagelevators.give` | `op` | Allows giving elevator shulkers via `/elevators give`. |
| `swagelevators.use` | `true` (everyone) | Allows using elevators — sneaking to go down and jumping to go up. |
| `swagelevators.dye` | `true` (everyone) | Allows right-click dyeing of elevator shulkers to change their color. |

## Notes

- **`swagelevators.use`** and **`swagelevators.dye`** default to `true`, meaning every player can ride and recolor elevators out of the box with no permissions plugin configuration required. If you want to restrict either, negate the node for the relevant group in your permissions plugin (e.g. LuckPerms).
- **`swagelevators.give`** defaults to `op`-only, since it's the command used to distribute elevator-creating items.
- There is no `swagelevators.*` wildcard defined explicitly, but most permissions plugins support wildcard matching (`swagelevators.*`) if your permissions manager implements it.
- Players lacking `swagelevators.use` don't get an error message when they try to ride an elevator — the sneak/jump handlers simply return early and nothing happens.
- Players lacking `swagelevators.dye` **do** get a message: `[SwagElevators] You don't have permission to dye elevators!`

## See Also

- [Riding Elevators](../core-features/riding-elevators.md)
- [Dyeing Elevators](../core-features/dyeing.md)
- [Admin Commands](../admin-commands/commands.md)

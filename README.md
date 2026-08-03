# SwagElevators

Simple shulker-based elevators for Minecraft servers. Shift to go down, jump to go up.

---

## Features

✅ **Dead simple** - Place shulkers vertically, shift/jump to teleport  
✅ **No permissions** - Everyone can use elevators  
✅ **No commands** - Just place and use  
✅ **Configurable** - Customize sounds, particles, cooldowns, messages  
✅ **Lightweight** - Minimal CPU/memory usage  
✅ **No bloat** - No holograms, no GUIs, no unnecessary features  

---

## How to Use

### For Players:
1. **Place shulker boxes** vertically (on top of each other)
2. **Stand on a shulker**
3. **Shift** = teleport DOWN to next shulker below
4. **Jump** = teleport UP to next shulker above

That's it!

---

## Building from Source

### Requirements:
- Java 17 or higher
- Maven 3.6+

### Build Command:
```bash
mvn clean package
```

The compiled JAR will be in `target/SwagElevators-1.0.0.jar`

---

## Installation

1. Download or build the JAR
2. Drop it in your server's `plugins/` folder
3. Restart server
4. Done!

---

## Configuration

Edit `plugins/SwagElevators/config.yml`:

```yaml
elevators:
  cooldown-ms: 1000              # Time between teleports (1 second)
  max-search-distance: 256       # How far to search vertically
  teleport-sound: ENTITY_ENDERMAN_TELEPORT
  teleport-particle: PORTAL
  particle-count: 50
  no-floor-above: "&c[SwagElevators] No floor above!"
  no-floor-below: "&c[SwagElevators] No floor below!"
```

---

## How It Works

### PDC Tags
When a shulker is placed, it gets tagged with:
- `swagelevators:elevator_id` - Unique UUID
- `swagelevators:chain_id` - Links shulkers at same X,Z
- `swagelevators:floor_name` - Floor label (for future features)

### Teleportation
1. Player shifts/jumps on tagged shulker
2. Plugin searches vertically (same X,Z coordinates) for next shulker
3. Teleports player with sound/particle effects
4. 1-second cooldown prevents spam

---

## Technical Details

### File Structure:
```
src/main/
├── java/com/swag/elevators/
│   ├── SwagElevatorsPlugin.java       # Main plugin class
│   ├── listeners/
│   │   ├── ShulkerPlaceListener.java  # Tags shulkers as elevators
│   │   ├── ElevatorUseListener.java   # Handles jump/sneak
│   │   └── ShulkerBreakListener.java  # Cleanup on break
│   ├── manager/
│   │   └── ElevatorManager.java       # Core logic
│   └── util/
│       └── ElevatorKeys.java          # PDC key constants
└── resources/
    ├── plugin.yml                      # Plugin metadata
    └── config.yml                      # Configuration
```

### Dependencies:
- Spigot API 1.21.1+
- Java 17+
- [SwagAPI](https://github.com/swag617/SwagAPI) *(optional, softdepend)* — purely a load-order hint so SwagElevators starts after SwagAPI if it's present; no SwagAPI services are used yet

### Performance:
- **RAM**: ~2MB
- **CPU**: Negligible (only runs on player movement)
- **Thread-safe**: Yes
- **Memory leaks**: None

---

## Troubleshooting

### "No floor above/below!" appears
- **Solution**: Place another shulker above/below at the exact same X,Z coordinates

### Teleport doesn't work
- **Check**: Are you standing directly on top of the shulker?
- **Check**: Is there another shulker above/below?
- **Check**: Is cooldown still active? (Wait 1 second)

### "Destination blocked!"
- **Solution**: Clear 2 blocks of air space above the destination shulker

---

## License

This plugin is provided as-is. Feel free to modify and redistribute.

---

## Support

For issues or feature requests, contact the developer.

**Version**: 1.0.0  
**Author**: SwagDev  
**Minecraft**: 1.21.1+

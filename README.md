# ChunkingHopper
ChunkingHopper is a Spigot/Paper plugin that provides item chunk collection utilities
such as chunk collectors.

## Support
This plugin supports Minecraft 1.21, and is tested on Paper 1.21.10.

## Integrations
### RoseStacker
Supports RoseStacker and will collect stacked items accurately.

### PlayerPoints
PlayerPoints is used as upgrade currency for collectors is are not required. If
PlayerPoints is not installed, upgrades will be disabled.

### SuperiorSkyblock 2
Adds a new island privilege `chunkinghopper.access`. Players cannot interact with collectors
on other people's islands unless they are given this privilege. The privilege can be added to the
island permissions menu with the example config below. 

```  chunkinghopper_access:
    display-menu: true
    permission-enabled:
      type: HOPPER
      name: '&6Chunk Collector Access'
      lore:
        - '&7Access to chunk collectors on the island.'
        - '&7Currently &aENABLED&7.'
    permission-disabled:
      type: HOPPER
      name: '&6Chunk Collector Access'
      lore:
        - '&7Access to chunk collectors on the island.'
        - '&7Currently &cDISABLED&7.'
    role-permission:
      type: HOPPER
      name: '&6Chunk Collector Access'
      lore:
        - '&7Access to chunk collectors on the island.'
        - '&7Role: &e{}&7.'
        - ''
        - '{0}'
    has-access:
      sound:
        type: ENTITY_EXPERIENCE_ORB_PICKUP
        volume: 0.2
        pitch: 0.2
    no-access:
      sound:
        type: BLOCK_ANVIL_PLACE
        volume: 0.2
        pitch: 0.2
```
The integration also prevents players from linking a collector to a storage medium on
a different island.

## Commands & Permissions
`/chunkinghopper give <player> <item> <amount>` - Gives ChunkingHopper items to a player.\
`/chunkinghopper reload` - Reloads the plugin.

`chunkinghopper.manage` - Sole permission which allows access to the above commands.
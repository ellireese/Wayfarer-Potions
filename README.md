# Wayfarer Potions

Wayfarer Potions 2.0 adds four brewable teleportation potions to Minecraft 26.3 on Fabric and NeoForge.

| Potion | Brew an Awkward Potion with | Destination |
| --- | --- | --- |
| Home | Compass | Your last bed |
| Returning | Ender Pearl | Your last death |
| Wanderlust | Chorus Fruit | A random destination in the current dimension |
| Friendship (Unlinked) | Eye of Ender | An online player who accepts your request, after linking with a player head |

Brew Home, Returning, or Wanderlust with gunpowder for splash variants. These three potions have a three-second countdown before teleportation.

Splash potions affect players in the splash area, including the thrower if they are close enough. Each player hit by Home goes to their own recorded bed. Returning uses each player's own last death location, and Wanderlust selects a random destination separately for each player. A player without a recorded bed or death location stays in place when hit by the corresponding potion.

## Install

Install the JAR for your loader on the client and server. Fabric requires Fabric Loader 0.20.1 or later and Fabric API for Minecraft 26.3. The NeoForge build targets NeoForge 26.3.0.118 or later in the 26.3 series. Both builds use Java 25.

To use the alternate bottle art, enable **Custom Wayfarer Potion Sprite** under **Options > Resource Packs**. The pack ships inside the mod and starts disabled.

When switching loaders on an existing world, player waypoint and cooldown data use the original loader's attachment storage. Record new bed and death waypoints after switching. Item, effect, and potion IDs are the same on both builds.

## Potion of Friendship

Brew an Awkward Potion with an Eye of Ender to make a Potion of Friendship
(Unlinked). Shapelessly craft it with a player head to bind the potion. A
profiled head binds by player UUID. A head renamed in an anvil binds by the
exact username written on it.

Use the linked potion while its target is online. The target gets a centered
**Teleport Request** dialog with **Accept**, **Decline**, and **Block** buttons.
The requester sees a 30-second countdown. An unanswered request expires. Keep
the bottle in the same hand while waiting. Only a successful teleport spends the
potion. The **Block** hover tooltip explains that blocking declines the current
request and prevents new requests from that player for 30 minutes, even if they
reconnect or the world restarts. Friendship has no splash or cleric variant.

A player killed by another player has a 50% chance to drop their named head
with their skin. Keep Inventory suppresses the drop. The top-level
`playerHeadDropChance` config field accepts a number from 0 to 1.

## Configure Potions

The first launch creates `config/wayfarer-potions.json`. On a dedicated server,
edit the server's file. In single-player, edit the file in your game instance.
Restart Minecraft or the server after editing.

This is the generated default config. Missing fields in existing config files
use these defaults.

```json
{
  "playerHeadDropChance": 0.5,
  "potionStackingEnabled": false,
  "home": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:compass",
    "disabledDimensions": [],
    "clericTradeEnabled": true
  },
  "returning": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:ender_pearl",
    "disabledDimensions": [],
    "clericTradeEnabled": true
  },
  "wanderlust": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:chorus_fruit",
    "disabledDimensions": [],
    "clericTradeEnabled": true
  },
  "friendship": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:ender_eye",
    "disabledDimensions": [],
    "clericTradeEnabled": true
  }
}
```

Wayfarer potions are unstackable by default. Set `potionStackingEnabled` to
`true` to allow stacks of up to 16 for the drinkable and supported splash
variants. Existing stacks keep their contents and can be split. In multiplayer,
match the server setting in each client's config so inventory previews agree.

Use a registered potion ID for `basePotion` and a registered item ID for
`reagent`. Changes apply to the drinkable recipe and any direct splash recipe.
Gunpowder still converts Home, Returning, and Wanderlust into their splash
variants. Invalid recipe IDs fall back to the default recipe and log a warning.

Set an entry's `enabled` to `false` to block brewing, cleric purchases,
Friendship linking where applicable, and teleportation for that potion. Existing
bottles remain in inventories and work again when the potion is re-enabled.

An Expert cleric can offer Home, Returning, or Wanderlust for 12 emeralds each.
Set `clericTradeEnabled` to `false` to stop clerics from selling that potion,
including in existing offers, while leaving brewing and use available. The
Friendship entry includes the same field and has no cleric offer.

`disabledDimensions` lists dimension IDs where the potion cannot be thrown,
drunk, or take effect. It checks the starting dimension and leaves travel into
that dimension available. Wanderlust retains its existing End restriction when
using its built-in random teleport.

## Build from Source

Install a JDK 25 and point `JAVA_HOME` at it. Run the Gradle wrapper from the repository root. The first build downloads Minecraft and the loader dependencies.

```sh
./gradlew build
```

On Windows, use `gradlew.bat build`. The release JARs appear under `fabric/build/libs/` and `neoforge/build/libs/`.

## Credits and License

Wayfarer Potions is by **Elli Reese** (ellireese@protonmail.me). Wayfarer Potions is licensed under the [MIT License](LICENSE). Reuse and redistribution require keeping the copyright and permission notices.

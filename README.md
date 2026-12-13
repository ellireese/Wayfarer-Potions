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

The group modes are off by default. Set `home.splashToThrowerBed` to `true`
to send players hit by a Home splash to the thrower's recorded bed. The splash
requires a player thrower with a recorded bed. Set
`wanderlust.splashSharedDestination` to `true` to send eligible players hit by
one splash to the same random destination. This uses Wayfarer's destination
search and cooldown, even with FTB Essentials installed. Returning stays
personal.

## Install

Install the JAR for your loader on the client and server. Fabric requires Fabric Loader 0.20.1 or later and Fabric API for Minecraft 26.3. The NeoForge build targets NeoForge 26.3.0.118 or later in the 26.3 series. Both builds use Java 25.

To use the alternate bottle art, enable **Custom Wayfarer Potion Sprite** under **Options > Resource Packs**. The bundled pack starts disabled and includes sprites for the drinkable and splash versions of all four potions.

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
reconnect or the world restarts. Linked Friendship bottles glint. Friendship
has no cleric variant.

Set `friendship.splashEnabled` to `true` to brew Friendship with gunpowder.
You can convert a linked bottle or bind an unlinked splash bottle with a head
after brewing. The bottle is spent on throw. If the linked player is online,
they receive one request listing the eligible players caught in the splash.
Accepting teleports those players near them. **Block** applies to the thrower,
and players the recipient already blocked are excluded from the request.

Player head drops are off by default. Set `playerHeadDropsEnabled` to `true`
to allow players killed by another player to drop their named head with their
skin. `playerHeadDropChance` accepts a number from `0` (never) to `1` (every
eligible kill) and defaults to `0.5` (50%). Keep Inventory prevents the drop.

## Configure Potions

The first launch creates `config/wayfarer-potions.json`. On a dedicated server,
edit the server's file. In single-player, edit the file in your game instance.
Restart Minecraft or the server after editing.

The generated config includes a `_notes` section that explains each setting.
Existing configs receive the notes and any missing head-drop and group splash
settings at startup.
The settings below show the defaults.

```json
{
  "playerHeadDropsEnabled": false,
  "playerHeadDropChance": 0.5,
  "potionStackingEnabled": false,
  "home": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:compass",
    "disabledDimensions": [],
    "clericTradeEnabled": true,
    "splashToThrowerBed": false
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
    "clericTradeEnabled": true,
    "splashSharedDestination": false
  },
  "friendship": {
    "enabled": true,
    "basePotion": "minecraft:awkward",
    "reagent": "minecraft:ender_eye",
    "disabledDimensions": [],
    "clericTradeEnabled": true,
    "splashEnabled": false
  }
}
```

Wayfarer potions are unstackable by default. Set `potionStackingEnabled` to
`true` to allow stacks of up to 16 for the drinkable and supported splash
variants. Existing stacks keep their contents and can be split. In multiplayer,
match the server setting in each client's config so inventory previews agree.

Use a registered potion ID for `basePotion` and a registered item ID for
`reagent`. Changes apply to the drinkable recipe and any direct splash recipe.
Gunpowder converts Home, Returning, Wanderlust, and (when enabled) Friendship
into their splash variants. Invalid recipe IDs fall back to the default recipe
and log a warning.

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

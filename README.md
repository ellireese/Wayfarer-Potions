# Wayfarer Potions

Wayfarer Potions adds three brewable travel potions to Minecraft 26.3.

| Potion | Brew an Awkward Potion with | Destination |
| --- | --- | --- |
| Home | Compass | Your last bed |
| Returning | Ender Pearl | Your last death |
| Wanderlust | Chorus Fruit | A random destination in the current dimension |

Drinkable travel potions stack up to 16. Brew with gunpowder for splash variants. Travel potions have a short countdown before teleportation.

## Install

Install the JAR for your loader on the client and server. Fabric requires Fabric Loader 0.20.1 or later and Fabric API for Minecraft 26.3. The NeoForge build targets NeoForge 26.3.0.118 or later in the 26.3 series. Both builds use Java 25.

To use the alternate bottle art, enable **Custom Wayfarer Potion Sprite** under **Options > Resource Packs**. The pack ships inside the mod and starts disabled.

When switching loaders on an existing world, player waypoint and cooldown data use the original loader's attachment storage. Record new bed and death waypoints after switching. Item, effect, and potion IDs are the same on both builds.

## Configure potions

The first launch creates `config/wayfarer-potions.json`. On a dedicated server,
edit the server's file. In single-player, edit the file in your game instance.
Restart Minecraft or the server after editing.

Each of `home`, `returning`, and `wanderlust` has its own settings. For example,
this changes Home to brew from a Mundane Potion and a recovery compass:

```json
{
  "home": {
    "enabled": true,
    "basePotion": "minecraft:mundane",
    "reagent": "minecraft:recovery_compass",
    "disabledDimensions": ["minecraft:the_nether"],
    "clericTradeEnabled": false
  }
}
```

Use a registered potion ID for `basePotion` and a registered item ID for
`reagent`. Changes apply to the drinkable and direct splash recipes. Gunpowder
still converts a drinkable version into its splash variant. Missing fields use
the defaults in the brewing table. Invalid recipe IDs fall back to the default
recipe and log a warning.

Set an entry's `enabled` to `false` to block brewing, cleric purchases, and
teleportation for that potion. Existing bottles remain in inventories and work
again when the potion is re-enabled.

An Expert cleric can offer Home, Returning, or Wanderlust for 12 emeralds each.
Set `clericTradeEnabled` to `false` to stop clerics from selling that potion,
including in existing offers, while leaving brewing and use available.
`disabledDimensions` lists dimension IDs where the potion cannot be thrown,
drunk, or take effect. It checks the starting dimension and leaves travel into
that dimension available. Wanderlust retains its existing End restriction when
using its built-in random teleport.

Existing config files continue to work. Add the new fields to any potion
section as needed. The defaults are `"clericTradeEnabled": true` and
`"disabledDimensions": []`.

## Build from source

Install a JDK 25 and point `JAVA_HOME` at it. Run the Gradle wrapper from the repository root. The first build downloads Minecraft and the loader dependencies.

```sh
./gradlew build
```

On Windows, use `gradlew.bat build`. The release JARs appear under `fabric/build/libs/` and `neoforge/build/libs/`.

## Credits and License

Wayfarer Potions is by **Elli Reese** (ellireese@protonmail.me). Wayfarer Potions is licensed under the [MIT License](LICENSE). Reuse and redistribution require keeping the copyright and permission notices.

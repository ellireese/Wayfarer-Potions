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

To use the alternate bottle art, enable **Custom Wayfarer Potion Sprite** in **Options → Resource Packs**. The pack ships inside the mod and starts disabled.

When switching loaders on an existing world, player waypoint and cooldown data use the original loader's attachment storage. Record new bed and death waypoints after switching. Item, effect, and potion IDs are the same on both builds.

## Build from source

Install a JDK 25 and point `JAVA_HOME` at it. Run the Gradle wrapper from the repository root. The first build downloads Minecraft and the loader dependencies.

```sh
./gradlew build
```

On Windows, use `gradlew.bat build`. The release JARs appear under `fabric/build/libs/` and `neoforge/build/libs/`.

## Credits and license

Wayfarer Potions is by **Elli Reese** (ellireese@protonmail.me). The [Wayfarer Potions Attribution License](LICENSE) permits use, review, modification, and redistribution with credit. Include the official GitHub and Modrinth links when available.

# Plushies 1.0.0

A deliberately small Paper plugin for Minecraft Java 26.3 / Java 25.

## Included
- One plushie: Warden Plushie.
- `/plushies` opens a 27-slot admin menu.
- Only `plushies.admin` (default: OP) can open the menu.
- Click the Warden Plushie icon to receive one. The menu stays open.
- Plushie identity is stored in persistent item data; its custom model is selected with the `plushies:warden_plushie` item model.

## Build
Use JDK 25 and Gradle 9.8.1 or newer:

```bash
gradle build
```

The plugin JAR is created at `build/libs/Plushies-1.0.0.jar`.

## Install
1. Copy the JAR into the server's `plugins` folder.
2. Restart the server.
3. Install `Plushies-Resource-Pack-26.3.zip` on every client, or host it and configure the server's resource-pack URL/hash in `server.properties`.
4. Give admins `plushies.admin` if they are not OP.
5. Run `/plushies` in-game.

The resource pack is a separate ZIP because Paper plugins cannot force a client to load a local ZIP by themselves. Use a publicly reachable HTTPS resource-pack URL if you want the server to prompt players automatically.

## Notes
- The resource pack targets Java 26.3 (resource pack format 97.1; pack metadata uses format 97).
- The plugin uses Paper's `ItemMeta#setItemModel` API. It is intended for Paper 26.3, not Spigot or older Paper releases.
- This first release intentionally has no crafting, placement, animation, collection, shop, or player-facing menu systems.

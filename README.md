# Plushies 2.0.0

Paper plugin for Java 25 / Paper 26.3. Includes one redesigned Warden Plushie.

## Features
- `/plushies` opens the admin-only GUI (`plushies.admin`, default OP).
- Right-click the top face of a solid block while holding a Warden Plushie to place it.
- The placed plushie is rendered as a 3D `ItemDisplay`; an invisible ArmorStand supplies the interaction hitbox.
- Right-click the plushie to pick it up. Anyone can pick it up.
- Hit it once to break it and drop the plushie item.
- If the inventory is full on pickup, the item drops at the player's feet.
- Placed plushies persist across restarts and chunk unloads using entity persistent data.

## Build
Use the included GitHub Actions workflow (`.github/workflows/build.yml`) or run `gradle build` with JDK 25.

## Install
1. Build and put the generated JAR in the server's `plugins` folder.
2. Upload `Plushies-Resource-Pack-26.3.zip` as the server resource pack.
3. The item model is addressed as `plushies:warden_plushie`.

## Important compatibility note
This pack uses the 26.3 item-model definition format and the plugin uses Paper's `ItemDisplay` entity. Java/Paper clients on the matching version are the target. Eaglercraft compatibility is not guaranteed; Eagler must support the server's item-model component, resource-pack format, and ItemDisplay entities.

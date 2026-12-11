# Screenshot Helper

Client-only Forge 1.8.9 mod for screenshot naming, copying, opening, and local chat actions. It does not send screenshot data or settings to a server or the internet. OneConfig is required.

## Commands

- `/shots` opens the mod settings.
- `/shots copy` copies the newest screenshot.
- `/shots copy <file name>` copies a named PNG from `.minecraft/screenshots`.
- `/shots open` opens the screenshots folder.
- `/shots delete <file name>` requests deletion of that PNG.

Deleting a screenshot asks for confirmation by default. Change the **Confirm before deleting** switch in the OneConfig settings to delete immediately instead.

Settings are available on the Screenshot Helper OneConfig page and are stored
as `tarotscreenshothelper.json`.
The **Copy last screenshot** and **Open screenshots folder** keybinds start
unbound and can be assigned on that page.

## Build

Use JDK 17 or newer to run `gradlew.bat :1.8.9-forge:build`. The distributable jar is written to `versions/1.8.9-forge/build/libs`.

# Donut Looks (Fabric, Minecraft 26.1.2)

Cosmetic only, runs on your computer. Press **Right Shift** in game to open the menu.

## Get the .jar (no installs, needs a free GitHub account)
1. On github.com make a new repository.
2. Unzip this folder. Upload **everything inside it** (Add file > Upload files).
3. The `.github` folder is hidden on Mac/Linux and sometimes skipped. If the **Actions** tab shows no "Build mod",
   choose Add file > Create new file, name it `.github/workflows/build.yml`, and paste in that file's contents.
4. Open **Actions**, wait for the green check, open the run and download `donutlooks-jar`. Unzip it.

If the run is red, copy the error text and send it to Claude.

(Or with Java 25 installed: run `gradlew build`, jar is in `build/libs/`.)

## Install
1. Install Fabric Loader for 26.1.2 (fabricmc.net).
2. Put the Donut Looks jar **and Fabric API for 26.1.2** in your `.minecraft/mods` folder.

## Options
- Sky: Vanilla, Sunset, Sakura, Galaxy, Blood red, Ocean, Toxic, Midnight, Custom (overworld)
- Sword: Vanilla, Katana, 4 Lightsabers, Greatsword, Dagger, Scythe, Custom (your art)
- Hand: Normal, Small, Tiny, Big, Low, Custom (sliders)
- Iron chestplate shows as an elytra (icon and name, on/off)
- FPS and coordinates text

Sword styles and hand settings change **your first-person view only** (not the hotbar, not other players).
Hand settings apply to whatever item you hold.

## Customize later
- **Colours:** in `.minecraft/config/donutlooks.json` set `customSky` / `customFog` (hex), then press "Reload config file".
- **Your own sword:** paint over `src/main/resources/assets/donutlooks/textures/item/custom_*.png`
  (32x32, handle bottom-left, tip top-right) and rebuild.
- **More presets:** add a line in `src/main/java/dev/donutlooks/Presets.java`.

## DonutSMP
The official rules (rules.donutsmp.net) say there is no approved mod list, staff will not pre-clear mods,
and you are responsible for what you run. This mod only changes looks, but that is not a guarantee.

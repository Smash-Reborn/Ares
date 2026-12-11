# Ares II

### Clientside quality-of-life mod for **Minecraft 26.4**, built for Super Smash Mobs gameplay servers (Mineplex, Smash Reborn, and other whitelisted hosts).<br>
![](https://img.shields.io/badge/environment-CLIENT-green) ![](https://img.shields.io/badge/client_version-26.4-green) ![](https://img.shields.io/badge/mod_loader-FABRIC-orange)<br><br>


> [!IMPORTANT]
> Mod is actively being contributed to and updated. See RELEASES tab for version changes.
<br>

## Supported Features

Features run only while you are connected to a whitelisted server. The player tab list shows `Ares: ENABLED` or `Ares: DISABLED` for that connection.

- **Extended entity render.** Keeps projectiles, dropped items, displays, and living mobs used as disguises visible from farther away.
- **Disable arrow bouncing.** A missed arrow keeps traveling instead of playing the clientside bounce and spin.
- **Track disguises.** Follows clientside disguises from the server, including state used by bounding boxes, self-disguise, and tab-list heads. While tracking is on, a disguise head is drawn beside that player's face in the tab list.
- **Render self disguise.** In third person, your player model is replaced by the mob you are disguised as.
- **Self disguise on crack.** Self-disguises use the broken flailing limb animation. Turn it off to pose and move the disguise normally. Other players' disguises are unchanged.
- **Native bounding boxes.** Forces the debug hitboxes on so disguise entities can be seen. Disguise hitboxes are tracked on their own.
- **Highlight on bounding box.** A disguise box within melee reach uses the chosen color. That means the client will send an attack packet. The server still decides whether the hit lands.
- **Dynamic melee bounding box.** A tool component that grows `hitbox_margin` by 0.1 is included in the highlight, matching the 1.8 clientside melee box.
- **Legacy damage tilt.** Restores the 1.8 hurt tilt, which always used a yaw of 0, instead of the modern tilt toward the damage direction.
- **Disable damage indicators.** Hides the text displays used as damage numbers.
- **Disable ambient disguise sounds.** Cancels a kit's registered step and idle sounds within 2 blocks of a player using that disguise. The same sound farther away still plays. Each kit can be turned on or off.
- **Fire overlay.** Shifts the first-person fire downward and scales its opacity. Height `0.00` and opacity `100%` match vanilla. Opacity can go down to 1%.
- **Particle opacity.** Scales rendered particle alpha. `100%` matches vanilla, and the floor is 1%.
- **Disguise glow.** Valid visible disguises glow in the fallback color. Stock colors use the sidebar count: 4 or more, 3, 2, and 1 each have a color, and a missing count uses the fallback.
- **Settings menu.** `/ssmprefs` opens the in-game menu. `/aresconfig`, `/aressettings`, `/ssmconfig`, and `/ssmsettings` open the same menu. Closing it writes `settings.json`.

`/aresdebug disguises` lists tracked disguises. `/commanddebugpackets` and `/commanddebugsounds` toggle spawn-packet and sound-packet logging.

## Compiling & Building

Shared logic lives in `:core`. Loader modules sit beside it. Fabric is the active module; a Forge module can be added later without folding it into core.

| Artifact | Build task | Output |
|----------|------------|--------|
| Fabric mod | `:fabric:build` | `fabric/build/libs/ares-II-<version>-fabric-26.4.jar` |
<br>
Build the Fabric mod:

```bash
gradlew :fabric:build
```
<br>
Version format: **X.Y.ZZZ**
<br>
&emsp;-> `X` - Major Release<br>
&emsp;-> `Y` - Minor Release<br>
&emsp;-> `ZZZ` - Hotfix Release<br>
<br>
Current version is set in `gradle.properties`.

## Requirements

- **JDK 25** to run Gradle and to compile for Minecraft 26.4. Fabric Loom will not configure on an older JVM, even if a Java 25 toolchain is available. Set `JAVA_HOME` to a JDK 25 install.
- IntelliJ IDEA recommended

After importing the Gradle project, sync and use the **Minecraft Client** run configuration from `:fabric`.

## Server whitelist

Features only activate when connected to a server listed in:

```
.minecraft/config/AresMod/servers.json
```

The file is created on first launch from `default_servers.json`. `allowSubdomains` lets a listed host match its subdomains. Set `enabled` to `false` to turn the mod off on every server.

```json
{
  "enabled": true,
  "servers": [
    "mineplex.com",
    "us.mineplex.com",
    "play.mineplex.com",
  ],
  "allowSubdomains": true
}
```

Check the log for `Ares active on <address>`, `Ares inactive - server not whitelisted (<address>)`, or `Ares inactive - disconnected from server.`

## Mod settings

Flags, weights, colors, and per-kit sound toggles live in:

```
.minecraft/config/AresMod/settings.json
```

The file is created on first launch and reloaded when you connect to a server. The settings menu saves it when you close the screen. Colors are chat color names such as `GOLD`, `GREEN`, `RED`, and `WHITE`. `renderDistanceWeight` is a number from 1 to 16. `disguiseGlowSettings.toggleKeyCode` is a keyboard key code, and `-1` means unbound. `glowToggleType` is `PERMANENTLY_ACTIVE`, `ACTIVE_ONLY_WHEN_HOLDING_COMPASS`, `TOGGLE_VIA_COMPASS_CLICK`, or `TOGGLE_VIA_BUTTON_BINDED_PRESS`.

`disableAmbientDisguiseSounds` is an object, not a boolean. `enabled` is the master switch. Each kit in the menu has its own flag: `skeletonEnabled`, `ironGolemEnabled`, `spiderEnabled`, `wolfEnabled`, `witherSkeletonEnabled`, `zombieEnabled`, `cowEnabled`, `pigEnabled`, `chickenEnabled`, `sheepEnabled`, `goatEnabled`, `mooshroomEnabled`, `polarBearEnabled`, `drownedEnabled`, and `dolphinEnabled`. The sample below leaves that object out.

```json
{
  "extendedRenderDistance": {
    "enabled": true,
    "renderDistanceWeight": 12.0
  },
  "disableArrowBouncingAnimation": true,
  "trackDisguises": true,
  "showSelfDisguiseEntity": false,
  "selfDisguiseOnCrack": false,
  "nativeBoundingBoxes": false,
  "highlightMeleeBoundingBox": false,
  "highlightMeleeBoundingBoxColor": "GOLD",
  "dynamicallyScaleDisguiseBoundingBoxes": true,
  "legacyDamageTilt": true,
  "disableDamageIndicators": false,
  "fireOverlaySettings": {
    "enabled": false,
    "overlayHeightOffset": 0.0,
    "overlayOpacity": 1.0
  },
  "particleOpacitySettings": {
    "enabled": false,
    "particleOpacity": 1.0
  },
  "disguiseGlowSettings": {
    "enabled": false,
    "glowToggleType": "PERMANENTLY_ACTIVE",
    "useCustomStockColors": false,
    "fourStocksAndAbove": "GREEN",
    "threeStocks": "YELLOW",
    "twoStocks": "GOLD",
    "oneStock": "RED",
    "defaultFallback": "WHITE",
    "toggleKeyCode": -1
  }
}
```

## Installing for players

### Fabric 26.4

1. Install Fabric Loader `0.20.1` or newer for Minecraft 26.4.
2. Install Fabric API `0.169.3+26.4` or a newer 26.4 build.
3. Copy `ares-II-<version>-fabric-26.4.jar` into `.minecraft/mods/`.
4. Launch the Fabric 26.4 profile.

## Issues

> [!CAUTION]
> Mod might not be compatible with other mods. This is on a case-by-case basis.
> Open up an ISSUE with the `bug` tag & provide stacktrace or details.

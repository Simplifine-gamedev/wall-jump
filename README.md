# Wall Jump

A Fabric mod for Minecraft 1.21.1 that adds parkour wall-jumping and wall-climbing mechanics. Reach new heights by bouncing off walls!

## Features

- **Wall Cling**: Hold sneak while against a wall to cling and slide slowly downward
- **Wall Jump**: Double-tap jump while near a wall to launch yourself in the opposite direction  
- **Stamina System**: A stamina bar depletes while wall-clinging and regenerates when on the ground
- **Visual HUD**: Color-coded stamina bar (green/yellow/red) shows your remaining wall energy

## Screenshots

![Wall Cling](screenshot-1.png)

![Wall Jump](screenshot-2.png)

![Parkour Challenge](screenshot-3.png)

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.16.0+
- Fabric API

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.1
2. Download [Fabric API](https://modrinth.com/mod/fabric-api)
3. Download the Wall Jump mod JAR from releases
4. Place both JAR files in your `mods` folder
5. Launch Minecraft with the Fabric profile

## How to Play

1. Find a wall and jump towards it
2. **Wall Slide**: Press and hold sneak (Shift) while against the wall to cling and slide slowly
3. **Wall Jump**: While in the air near a wall, double-tap jump (Space twice quickly) to leap away from the wall
4. Watch your stamina bar - when it runs out, you'll lose your grip!
5. Touch the ground to regenerate stamina

## Build from Source

```bash
git clone https://github.com/Simplifine-gamedev/wall-jump.git
cd wall-jump
./gradlew build
```

The compiled JAR will be in `build/libs/`.

## License

MIT License - Feel free to include in modpacks!

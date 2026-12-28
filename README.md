<img src="src/main/resources/assets/margin-notes/icon.png" width="96" align="right" alt="">

# Margin Notes

A notebook inside the game, with a separate set of notes for every world and server.

![Screenshot](docs/screenshot.png)

## What it does

- Write as many notes as you like. The first line is the title.
- Pin one to the edge of the screen and keep it in view while you play.
- Tick boxes: a line that starts with `[]` shows up as an empty box, `[x]` as a done one.
- Insert your coordinates and dimension with one button.
- Search all notes of a world.

## Keys

| Key | What it does |
|---|---|
| N | Open your notes |

Every key can be changed in Options > Controls.

## Good to know

- Client side only. Notes are saved on your computer in `config/margin-notes/notes.json` and are never sent anywhere.
- A note is saved while you type, so a crash does not lose it.
- English and Turkish.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the jar from [Releases](https://github.com/wKerem-tech/margin-notes/releases) in your `mods` folder.

## Build

`./gradlew build` needs Java 25 for Gradle and Java 21 for the mod, and puts the jar in `build/libs`. `./gradlew runClientGameTest` starts the real game and plays through the mod; the same test runs on every push.

## License

[MIT](LICENSE). The code was written with [Claude Code](https://claude.com/claude-code).

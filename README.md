# PluginGuard

Hide which plugins your Minecraft server runs, and find out who goes looking.

<img width="640" alt="A player typed /pl, /ver and /about. Each answers Unknown command, and staff get a PluginGuard warning" src="docs/.gitbook/assets/hero.png" />

- Hides `/plugins`, `/version`, `/essentials:home` and the like, also in TAB
- Hides the server software and plugin channels (Paper only)
- Makes blocked commands look exactly like a typo
- Warns staff in chat and on Discord when someone goes looking

**[Read the guide](docs/README.md)**, or run `/pluginguard setup` in game.

## Download

[Modrinth](https://modrinth.com/plugin/pluginguard) or
[GitHub Releases](https://github.com/ESMP-FUN/PluginGuard/releases)

One jar for Minecraft 1.21.x to 26.4.1, on Paper, Purpur, Folia and Spigot.

## Build

```
./gradlew build
```

Needs JDK 25 and JDK 21. The jar lands in `build/libs/`.
`./gradlew runServer -PrunMc=1.21.11` starts a test server on that version.

## Support

[Ko-fi](https://ko-fi.com/darkstarworks)

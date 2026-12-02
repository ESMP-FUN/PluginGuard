# PluginGuard

Hide which plugins your Minecraft server runs, and find out who goes looking.

<img width="640" alt="A player typed /pl, /ver and /about. Each answers Unknown command, and staff get a PluginGuard warning" src="docs/.gitbook/assets/hero.png" />

PluginGuard blocks `/plugins`, `/version`, namespaced commands like
`/essentials:home`, TAB probing, the server brand, plugin channels and the query
answer. Every blocked command gets the same reply a made-up command gets, so
players can't tell what was hidden. Staff are warned in chat or Discord when
someone probes.

**[Read the guide](docs/README.md)** to install and set it up. After
installing, `/pluginguard setup` walks you through the main settings in game:

<img width="440" alt="A question from the setup tour: What should /plugins answer?" src="docs/.gitbook/assets/tour-hide-mode.png" />

## Downloads

One jar, `PluginGuard-<version>.jar`, for Minecraft 1.21.x up to 26.3, ready
for 26.4. It runs on Java 21 or newer.

Works on Paper, Purpur, Folia and other Paper forks. Spigot works too, without
the brand, channel and query hiding.

Get it from [Modrinth](https://modrinth.com/plugin/pluginguard) or
[GitHub Releases](https://github.com/ESMP-FUN/PluginGuard/releases).

## Building

```
./gradlew build
```

Needs JDK 25 and JDK 21 installed (21 for ProGuard's view of the Java library).
The jar lands in `build/libs/`. `./gradlew runServer -PrunMc=1.21.11` boots it on
another Minecraft version in `../test-servers/`.

## Support

[Ko-fi](https://ko-fi.com/darkstarworks)

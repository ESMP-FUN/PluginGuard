# Changelog

All notable changes to PluginGuard are documented in this file.
The format follows [Common Changelog](https://common-changelog.org/) (with an Unreleased section) and [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Changed
- Replace the default honeypots `staffchat`, `adminchat` and `modchat` with `forceop`, `getop` and `plugindump`, and leave existing `config.yml` files as they are.
- Refresh every player's TAB list after `/pluginguard reload` or a setup tour answer, without a rejoin.
- Answer `/bukkit:plugins` and `/minecraft:help` with "Unknown command" unless `redirect-bukkit-commands` is on, whatever `hide-mode` says.
- Show your Minecraft version in the server list, behind `fake-server-brand` or on its own for `vanilla`.
- Count `/bukkit:help` and `/minecraft:help` as 3 points, and keep plain `/help` free.
- Let `/minecraft:trigger` through, so datapack menus work while `block-bukkit-commands` is on.
- Name Paper in the fake `/version` answer when `fake-server-brand` is `vanilla`, since plain Minecraft has no plugins.
- Start the setup tour with the `/plugins` answer and end it with aggressive mode.
- Remind whoever stops the setup tour early once, a week later.
- Let a command's `.use` permission also allow its other names in aggressive mode, so `msg.use` covers `/m`.

### Added
- Add `allowed-commands-only`, which lets players use only the commands you list and answers "Unknown command" to the rest.
- Add `/pluginguard test <command>` to see what a normal player gets for a command and how many points it adds.
- Add `/pluginguard test-discord` to send a test message to your Discord channel.
- Add `/pluginguard history` to see the latest snooping attempts and a player's current points.
- Count modified games that ask a Paper server for hidden commands through TAB, which `count-tab-requests` turns off.
- Warn in the console when a honeypot is a real command on your server.
- Show the four `block-` settings in `/pluginguard status`.

### Fixed
- Answer hidden commands on Spigot exactly like made-up ones, so players can no longer tell them apart.
- Hide plugin channels on Minecraft 1.21.1, where `hide-plugin-channels` did nothing.
- Stop modified games from asking a Paper server for hidden command names through TAB.
- Hide commands that plugins register without listing them in their `plugin.yml` in aggressive mode.
- Keep honeypot commands out of TAB when a plugin on the server has a command with the same name.
- Keep a player's points and warning wait time when they leave and rejoin.
- Keep edits to `config.yml` that were not reloaded yet when the setup tour saves an answer.
- Show players on a different Minecraft version that they can't join, and which version your server runs.
- Apply changed `update` settings on `/pluginguard reload` instead of after a restart.
- Give the matching answer to `/bukkit:version` and `/bukkit:help` with `redirect-bukkit-commands` on, not the plugin list.
- Use the same "Unknown command" text as the server when another plugin changes that text on Paper.
- Show in `/pluginguard status` when the server brand and plugin channels can't be hidden on your server.
- Send nothing, instead of an empty line, for a message set to `""`, and allow colours in `status-on` and `status-off`.
- Accept a slash or spaces around names in every command list, and follow `hide-mode: permission-denied` for commands you added to `protected-commands`.
- Skip an alert command with `%player%` when the name has unusual characters, so it can never hit another player.
- Keep other plugins that need Kotlin from picking up the trimmed copy inside PluginGuard.
- Stop setup menu buttons for somebody who lost the permission, and keep progress and reminders right when several staff members use the tour.
- Continue the setup tour where you left off after closing it with Escape, and say which answers need a rejoin.
- Warn about an incomplete `discord-webhook` when settings load, and say when Discord itself is the problem.

## [1.5.1] - 2026-12-23

### Changed
- Reuse the last update check after a restart or reload, and ask a site that doesn't answer less and less often.

### Added
- Support Minecraft 26.4.1.

### Fixed
- Show the fake version again on Spigot with `hide-mode: fake-list` instead of an error.
- Answer `/pluginguard` with "Unknown command" on Spigot for players without permission.
- List only the commands that counted towards a warning.
- Look for updates at the right GitHub page when Modrinth can't be reached.

## [1.5.0] - 2026-12-13

### Changed
- Ship one jar for Minecraft 1.21.x and every 26.x version, which servers on the old `-mc26` and `-mc263` jars are offered by the updater.

### Added
- Support Minecraft 26.4 for everything PluginGuard hides.
- Add `/pluginguard setup`, a short tour of the main settings, with a join reminder for staff that `setup.reminder` turns off.
- Say at startup which Minecraft version and kind of server was found, and whether the brand and plugin channels can be hidden.

### Fixed
- Follow the 26.4 setting for unknown command replies, so a blocked command still looks like a made-up one.
- Explain correctly what sets off a warning and where the fake server brand shows.
- Widen the setup window, and remind only staff who can run the tour.

## [1.4.0] - 2026-09-27

### Added
- Add a separate `-mc263` download for Minecraft 26.3.
- Hide the plugin channels that players' games receive on join (`hide-plugin-channels`).
- Hide your plugins from the query port, and show your fake brand there.
- Send warnings to Discord through `discord-webhook`.
- Run console commands, such as a kick, when someone probes (`alert-commands`).
- Change every message in `messages.yml`.
- Move `probes.log` to `probes.old.log` when it passes `log-max-size-mb`.
- Add a full guide in `docs/`.

### Fixed
- Answer hidden commands exactly like a made-up command, or with your server's real no-permission message.
- Stop TAB after a hidden command such as `/version ` from listing plugin names.
- Fix the error on Spigot at the first blocked command or warning.
- Stop the old copy from running on after an update without a restart.
- Keep `/pluginguard` visible to staff in aggressive mode.
- Warn about a mistyped `hide-mode` and use `unknown-command` instead of answering nothing.

## [1.3.0] - 2026-07-07

### Added
- Check Modrinth and GitHub for new versions and tell admins, without downloading anything unless you turn it on.
- Add `/pluginguard update` to check, download, restore, and ignore versions.

## [1.2.0] - 2026-07-02

### Changed
- Block padded commands such as `/  plugins` the same way as the normal ones.

### Added
- Support Minecraft 26.x with a separate `-mc26` download.
- Show your fake server brand on the F3 screen too, on Paper.
- Block every command with a plugin name in front, such as `/essentials:home` (`block-namespaced-commands`, on by default).
- Complete the `/pluginguard` subcommands with tab.

### Fixed
- Block `minecraft:` commands with `block-bukkit-commands`, as documented.
- Make `block-unknown-commands` work, so a player without permission can't tell a command exists.
- Show the right details in warnings when a player probes very quickly, and remove stray quotes from the fake version.

## [1.1.0] - 2026-06-01

### Added
- Record players who try to find out your plugins, and warn staff with `pluginguard.alerts` when someone tries too often.
- Add honeypot commands that no real player would type and that set off a warning at once.
- Keep an optional log in `plugins/PluginGuard/probes.log`.
- Show the detection state, honeypot count, and log state in `/pluginguard status`.

## [1.0.0] - 2026-06-01

### Changed
- Show the server's real Minecraft version in the fake `/version` answer instead of always 1.21.1.
- Do less work for every command a player types, and make reloading safe while players are active.

### Added
- Support Minecraft 1.21.x and 26.x, Folia, and Spigot, where hiding the server brand is not available.

## [0.0.1] - 2025-11-01

*First release.*

### Added
- Hide the server's plugin list from players.

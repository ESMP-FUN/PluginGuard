# Changelog

All notable changes to PluginGuard are documented in this file.
The format follows [Common Changelog](https://common-changelog.org/) (with an Unreleased section) and [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Changed
- Shorten the explanations in `config.yml` on new installs.
- Block the other names of listed commands too, such as `/perms` for `luckperms`. Names you removed from the list keep working.
- Keep your current settings when `/pluginguard reload` finds a mistake in `config.yml` or `messages.yml`, and say which file.
- Give TAB requests for hidden commands the same points as typing them.

### Fixed
- Hide command names from modified games that ask for them on Spigot 26 and newer.
- Shorten very long commands in warnings and logs, so they can't flood staff chat or stop Discord warnings.
- Show the right answers in `/pluginguard test` for newer Paper commands, and for TAB when `hide-tab-completion` is off.
- Stop a double click in the setup tour from skipping a question, and report wrong setup options.
- Show words in curly brackets the way a player typed them in warnings and history.

## [1.6.0] - 2026-12-26

*Closes a leak that gave hidden commands away on Spigot, and lets you allow only the commands you list.*

### Changed
- Use `opme`, `forceop`, `getop` and `plugindump` as the honeypots on new installs.
- Answer `/bukkit:plugins` with "Unknown command" unless `redirect-bukkit-commands` is on.
- Allow `/minecraft:trigger`, so datapack menus work.
- Show your Minecraft version in the server list, so players on another version see they can't join.
- Name Paper instead of vanilla in the fake `/version` answer.
- Start the setup tour with the `/plugins` answer, and remind whoever stops early once, a week later.
- Refresh TAB and the update settings on `/pluginguard reload`.
- Allow a command's other names with its `.use` permission in aggressive mode.

### Added
- Add `allowed-commands-only` to let players use only the commands you list.
- Add `/pluginguard test <command>` to see what players get for a command.
- Add `/pluginguard test-discord` to check your Discord warnings.
- Add `/pluginguard history` to see recent snooping attempts.
- Count modified games that look for hidden commands through TAB on Paper.
- Warn in the console when a honeypot is a real command.

### Fixed
- Make hidden commands on Spigot look exactly like made-up ones.
- Hide plugin channels on Minecraft 1.21.1.
- Keep hidden commands and honeypots out of TAB, also for modified games on Paper.
- Hide every plugin command in aggressive mode, also unlisted ones.
- Keep a player's points when they rejoin.
- Keep `config.yml` edits you haven't reloaded yet when the setup tour saves an answer.
- Skip alert commands for names that could hit another player.
- Accept slashes and spaces in command lists, and send nothing for a message set to `""`.
- Show in `/pluginguard status` when hiding the brand or channels doesn't work on your server.
- Say clearly what is wrong when a Discord warning fails.
- Stop clashes with other plugins that use Kotlin.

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

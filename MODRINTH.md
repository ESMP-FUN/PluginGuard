# PluginGuard

**Hide which plugins your server runs, and find out who goes looking.**

<img width="640" alt="A player typed /pl, /ver and /about. Each answers Unknown command, and staff get a PluginGuard warning" src="https://raw.githubusercontent.com/ESMP-FUN/PluginGuard/main/docs/.gitbook/assets/hero.png" />

Drop it in and you're protected. No database, no setup needed.

### Hides
- `/plugins`, `/version`, `/help` and their other names
- `/bukkit:plugins`, `/essentials:home` and other commands with a colon
- Popular plugin commands, like `/lp` and `/we`
- The same commands, and their suggestions, in TAB
- The "no permission" reply that proves a plugin is there
- Server software, plugin channels and the query plugin list (Paper only)

By default, every blocked command looks exactly like a typo.

### Catches
- Warns staff in chat and on Discord when a player goes looking
- Kicks or bans them for you, if you want
- Sets traps: fake commands only a snooper would try
- Shows recent attempts with `/pluginguard history`

### Your choice
- Answer `/plugins` with "Unknown command", an empty list, a fake list or "no permission"
- Allow only the commands you list
- Change every message PluginGuard writes

### Commands
| Command | What it does |
| --- | --- |
| `/pluginguard setup` | Asks about the main settings, in game |
| `/pluginguard status` | Shows what is hidden |
| `/pluginguard test <command>` | Shows what players get for a command |
| `/pluginguard test-discord` | Sends a test message to Discord |
| `/pluginguard history [player]` | Shows recent attempts |
| `/pluginguard reload` | Loads your changes |
| `/pluginguard update` | Checks for a new version |

### Permissions
Operators have all of them.

| Permission | What it gives |
| --- | --- |
| `pluginguard.bypass` | See the real server, never counted |
| `pluginguard.alerts` | Get warnings in chat |
| `pluginguard.reload` | Use `/pluginguard` |
| `pluginguard.setup` | Use the setup tour, together with `pluginguard.reload` |

### Works on
- Minecraft 1.21.x to 26.4.1, one jar for all
- Paper, Purpur, Folia and other Paper forks
- Spigot, without the Paper-only parts

---

[Guide](https://github.com/ESMP-FUN/PluginGuard/tree/main/docs) | [Source and issues](https://github.com/ESMP-FUN/PluginGuard) | [Donate](https://ko-fi.com/darkstarworks)

Fighting dupers too? Get **Better Anti-Dupe _Plus_**
[![Better Anti-Dupe Plus: everyone's items stack in shared chests, and items from before the install are covered too](https://raw.githubusercontent.com/ESMP-FUN/BetterAntiDupe/refs/heads/master/brand/bad-plus-strip-1280x180.png)](https://esmp.fun/plugins)

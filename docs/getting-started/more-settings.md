# Settings the tour doesn't ask about

The tour covers the switches most servers care about. A few more settings are
only in `plugins/PluginGuard/config.yml`. Change them there, then run
`/pluginguard reload`.

| Setting | What it is for |
| --- | --- |
| `fake-plugins` | The names `/plugins` shows with `hide-mode: "fake-list"` |
| `fake-server-brand` | The software name on F3 and for server list websites |
| `protected-commands` | The commands that answer with `hide-mode`, like `pl` and `version` |
| `common-plugin-commands` | Popular plugin commands that answer "Unknown command" |
| `honeypot-commands` | Made-up commands that warn staff on the first try |
| `allowed-plugin-channels` | Channels client mods need, like `worldedit:cui` |
| `bypass-permission` | The permission that sees the real server |
| `redirect-bukkit-commands` | `/bukkit:plugins` gives the `hide-mode` answer instead of "Unknown command" |
| `logging.log-individual-probes` | Also write every try to the console. Noisy on busy servers |
| `logging.detection.window-seconds` | How long points count |
| `logging.detection.alert-cooldown-seconds` | Quiet time after a warning for the same player |
| `logging.detection.notify-permission` | Who gets warnings in chat |
| `logging.detection.alert-commands` | Console commands to run on a warning |
| `logging.detection.discord-webhook` | Discord channel for warnings |
| `update.mode` | How updates are handled: `notify`, `check-only`, `download`, `auto-stage` or `off` |
| `setup.reminder` | `false` stops the tour hint on join |

Every setting has a plain explanation right above it in the file. The full
list is in [Settings](../reference/settings.md).

That's the whole guide. If something doesn't behave, see
[Troubleshooting](../troubleshooting.md).

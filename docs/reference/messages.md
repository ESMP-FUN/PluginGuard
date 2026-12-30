# Messages (messages.yml)

All in `plugins/PluginGuard/messages.yml`. Run `/pluginguard reload` after a
change.

* Colours are `&a` green, `&c` red, `&e` yellow, `&6` gold, `&7` gray, `&f` white
* Keep words in `{curly brackets}`, PluginGuard fills them in
* `""` stops a message from showing

"Unknown command" and "no permission" are copied from your server, so they are
not in the file.

| Key | Shown | Fills in |
| --- | --- | --- |
| `fake-plugin-list` | `/plugins` with `fake-list` | `{count}`, `{plugins}` |
| `empty-plugin-list` | `/plugins` with `empty` | |
| `fake-version` | `/version` with `fake-list` | `{brand}`, `{version}` |
| `version-disabled` | `/version` with `empty` | |
| `fake-help` | `/help` with `empty` or `fake-list` | |
| `fake-icanhasbukkit` | `/icanhasbukkit` with `empty` or `fake-list` | |
| `alert` | Staff warning | `{player}`, `{score}`, `{seconds}`, `{tried}` |
| `no-permission` | `/pluginguard` without permission | |
| `reloaded` | After `/pluginguard reload` | |
| `reload-failed` | `/pluginguard reload` with a mistake in a file | `{file}` |
| `unknown-subcommand` | `/pluginguard` with a wrong option | |
| `help` | `/pluginguard` on its own | |
| `status` | `/pluginguard status` | see the file |
| `status-on`, `status-off`, `status-real-brand`, `status-not-working` | Words used in `status` | |
| `test`, `test-works` to `test-usage` | `/pluginguard test` | `{command}`, `{answer}`, `{tab}`, `{points}`, `{threshold}` |
| `discord-sent`, `discord-failed` | `/pluginguard test-discord` | `{problem}` |
| `history-title` to `history-none-player` | `/pluginguard history` | see the file |
| `setup.intro`, `setup.complete` | Start (in chat) and end of the setup tour | |
| `setup.reminder`, `setup.reminder-resume` | Hints about the tour when staff join | |
| `setup.paused`, `setup.stopped`, `setup.not-saved` | After Pause, after Stop, and when an answer couldn't be saved | |
| `setup.usage`, `setup.missing-option`, `setup.invalid-step`, `setup.players-only` | A setup command typed the wrong way | |
| `setup.turn-on` to `setup.title` | Buttons and other words in the tour | |
| `setup.steps` | The title, explanation and choices of each question | |

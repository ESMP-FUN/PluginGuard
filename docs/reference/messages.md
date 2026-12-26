# Messages (messages.yml)

Change any text PluginGuard shows in `plugins/PluginGuard/messages.yml`, then
run `/pluginguard reload`.

* Colours use `&` codes: `&a` green, `&c` red, `&e` yellow, `&6` gold, `&7` gray, `&f` white
* Words in `{curly brackets}` are filled in for you. Keep them as they are
* A key missing from your file uses the built-in text
* `""` stops that message from showing

{% hint style="info" %}
Two replies are not in the file on purpose: "Unknown or incomplete command" and
the "no permission" message. PluginGuard copies them from your server so they
match exactly. On Paper, change the server's own text and PluginGuard follows.
{% endhint %}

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

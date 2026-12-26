# Commands & permissions

## Commands

All need `pluginguard.reload` (operators by default). `/pg` works as a short form.

| Command | What it does |
| --- | --- |
| `/pluginguard` | Lists the commands |
| `/pluginguard reload` | Loads your changes to `config.yml` and `messages.yml` |
| `/pluginguard status` | Shows what is being hidden right now |
| `/pluginguard setup` | A short tour of the main settings, in game. Each answer works straight away |
| `/pluginguard setup continue` | Carries on a paused tour |
| `/pluginguard test <command>` | Shows what a player without extra permissions gets for a command, and how many points it adds |
| `/pluginguard test-discord` | Sends a test message to your Discord channel |
| `/pluginguard history` | The latest attempts to find your plugins, since the server started |
| `/pluginguard history <player>` | The same for one player, with their points right now |
| `/pluginguard update`, `/pluginguard update check` | Checks for a new version |
| `/pluginguard update download` | Downloads it. It installs on the next restart |
| `/pluginguard update restore` | Goes back to the version before the last update |
| `/pluginguard update ignore <version>` | Stops reminding you about that version |
| `/pluginguard update unignore <version>` | Undoes the above |
| `/pluginguard update status` | Shows the last update check |

## Permissions

| Permission | Default | What it does |
| --- | --- | --- |
| `pluginguard.bypass` | op | Sees the real server, never counted as snooping |
| `pluginguard.reload` | op | Uses `/pluginguard`. Includes `pluginguard.setup` |
| `pluginguard.setup` | op | Uses `/pluginguard setup` and gets its reminder on join. Also needs `pluginguard.reload` |
| `pluginguard.alerts` | op | Gets snooping warnings in chat |

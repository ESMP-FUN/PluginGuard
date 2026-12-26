# Commands & permissions

## Commands

All need `pluginguard.reload`. `/pg` works too.

| Command | What it does |
| --- | --- |
| `/pluginguard` | Lists the commands |
| `/pluginguard setup` | Asks about the main settings, in game |
| `/pluginguard setup continue` | Carries on a paused tour |
| `/pluginguard status` | Shows what is hidden |
| `/pluginguard test <command>` | Shows what players get for a command |
| `/pluginguard test-discord` | Sends a test message to Discord |
| `/pluginguard history [player]` | Shows recent attempts |
| `/pluginguard reload` | Loads your changes |
| `/pluginguard update` | Checks for a new version |
| `/pluginguard update download` | Downloads it for the next restart |
| `/pluginguard update restore` | Goes back to the version before |
| `/pluginguard update ignore <version>` | Stops reminding you about a version |
| `/pluginguard update unignore <version>` | Reminds you again |
| `/pluginguard update status` | Shows the last update check |

## Permissions

Operators have all of them.

| Permission | What it gives |
| --- | --- |
| `pluginguard.bypass` | See the real server, never counted |
| `pluginguard.alerts` | Get warnings in chat |
| `pluginguard.reload` | Use `/pluginguard`. Includes `pluginguard.setup` |
| `pluginguard.setup` | Use the setup tour and get its reminder, together with `pluginguard.reload` |

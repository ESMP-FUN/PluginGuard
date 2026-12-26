# Catch players who go looking

PluginGuard counts it when a player tries a hidden command, and warns your
staff when someone clearly goes looking. It is on from the start.

## Step 1 - See a warning

Here a player typed `/pl`, `/ver` and `/about` within a few seconds:

<figure><img src=".gitbook/assets/alert-chat.png" alt="Three Unknown or incomplete command replies, then: [PluginGuard] BSTester looks like they are searching for your plugins (score 6 in 4 seconds): /pl, /ver, /about"><figcaption></figcaption></figure>

The player only ever saw "Unknown command". The gold line goes to staff:

* online players with `pluginguard.alerts` (operators by default);
* the console, always:

```
[PG »] BSTester looks like they are searching for your plugins (score 6 in 4 seconds): /pl, /ver, /about
```

It names the player, their points, how fast they got there, and what they typed.

## Step 2 - Understand the points

Each try adds points:

| Points | For |
| --- | --- |
| 5 | A honeypot command (next page) |
| 3 | `/bukkit:...`, `/minecraft:...`, `/essentials:home` style commands, `/icanhasbukkit` |
| 2 | `/pl`, `/plugins`, `/ver`, `/version`, `/about` |
| 1 | One of the `common-plugin-commands`, like `/lp` |
| 1 to 3 | Asking the server for hidden commands through TAB (Paper only) |

Once a player reaches `score-threshold` points within `window-seconds`, staff
are warned. With the defaults, 5 points within 60 seconds, `/pl` and `/ver`
alone (4 points) stay quiet; a third try like `/about`, or one honeypot
command, sets it off.

`/help` and `/?` never count, because ordinary players type them all the time.
Players with `pluginguard.bypass` are never counted.

The normal game never asks the server for command names through TAB, so those
points only go to modified games. Players joining with a Minecraft version older
than 1.13 can get them too: set `count-tab-requests: false` if that happens.

## Step 3 - Tune it

```yaml
logging:
  detection:
    score-threshold: 5
    window-seconds: 60
    alert-cooldown-seconds: 300
```

* **Too many warnings?** Raise `score-threshold`, or take commands your players
  use from `common-plugin-commands`.
* **Want them sooner?** Lower it. 3 warns on `/pl` plus any other try.
* `alert-cooldown-seconds` is how long the same player stays quiet after a
  warning. 300 is 5 minutes. Rejoining doesn't reset it.

Run `/pluginguard reload` after a change.

## Step 4 - Look back

`/pluginguard history` lists the latest attempts of everyone, and
`/pluginguard history <player>` those of one player with their points right now.
The list starts empty after a server restart. For a permanent record, see
[Keep a record](guides/act-on-warnings.md).

Next: [Honeypots, Discord and kicks](guides/act-on-warnings.md).

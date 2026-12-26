# Catch players who go looking

On from the start. When a player clearly goes looking for your plugins, the
console and online staff with `pluginguard.alerts` get a warning.

## Step 1 - See a warning

<figure><img src=".gitbook/assets/alert-chat.png" alt="Three Unknown or incomplete command replies, then: [PluginGuard] BSTester looks like they are searching for your plugins (score 6 in 4 seconds): /pl, /ver, /about"><figcaption></figcaption></figure>

The player only saw "Unknown command".

## Step 2 - Know the points

| Points | For |
| --- | --- |
| 5 | A honeypot command |
| 3 | `/bukkit:...`, `/minecraft:...`, `/essentials:home` and the like, `/icanhasbukkit` |
| 2 | `/pl`, `/plugins`, `/ver`, `/version`, `/about` |
| 1 | A popular plugin command, like `/lp` |
| 1 to 3 | Asking for hidden commands through TAB (Paper only) |

5 points within 60 seconds is a warning: `/pl`, `/ver` and `/about`, or one
honeypot. Plain `/help` never counts, and neither do players with
`pluginguard.bypass`.

## Step 3 - Tune it

```yaml
logging:
  detection:
    score-threshold: 5
    window-seconds: 60
    alert-cooldown-seconds: 300
```

* **Too many warnings?** Raise `score-threshold`.
* **Want them sooner?** Lower it.
* **Same player again?** They stay quiet for `alert-cooldown-seconds`, here 5
  minutes, even after rejoining.
* **Players on Minecraft older than 1.13?** Set `count-tab-requests: false`, or
  TAB gives them points.

## Step 4 - Look back

`/pluginguard history` lists the latest tries, and `/pluginguard history <player>`
one player's tries and points. It starts empty after a restart.

Next: [Honeypots, Discord and kicks](guides/act-on-warnings.md).

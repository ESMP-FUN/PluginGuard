# Run the setup tour

Eleven questions, about two minutes. Every answer is saved and works straight
away.

## Step 1 - Open it

```
/pluginguard setup
```

<figure><img src="../.gitbook/assets/tour-hide-mode.png" alt="PluginGuard setup: What should /plugins answer? with Unknown command, An empty list, A fake list and No permission"><figcaption></figcaption></figure>

* **Skip** keeps the setting as it is.
* **Pause**, or Escape, closes the window. `/pluginguard setup continue`
  carries on. After Escape that works until the server restarts.
* **Stop** ends the tour.

On Spigot, and on Paper 1.21.6 and older, the questions come in chat with
buttons to click.

## Step 2 - Answer the questions

| Question | What it does | Default |
| --- | --- | --- |
| 1. What should /plugins answer? | See [Choose what players see](what-players-see.md) | Unknown command |
| 2. How quickly should staff be warned? | Points needed within a minute, see [Catch players who go looking](../catching-probers.md) | Normal (5) |
| 3. Hide your server software? | F3 and server list websites show "vanilla" instead of Paper | On |
| 4. Hide plugin channels? | Games are not told which plugin channels exist | On |
| 5. Hide plugin commands from TAB? | Hidden commands and their suggestions leave TAB | On |
| 6. Block commands with a plugin name in front? | Blocks `/essentials:home`; `/home` still works | On |
| 7. Block popular plugin commands? | Blocks `/lp`, `/we`, `/co` and the like | On |
| 8. Hide the "no permission" reply? | Players get "Unknown command" instead | On |
| 9. Warn staff about snooping? | Staff and the console get a message | On |
| 10. Keep a log of snooping attempts? | Writes every try to `plugins/PluginGuard/probes.log` | Off |
| 11. Hide every plugin command? | Players need `<command>.use` for each one, like `home.use` | Off |

<figure><img src="../.gitbook/assets/tour-score.png" alt="PluginGuard setup: How quickly should staff be warned? with Very quickly (3), Normal (5) and Only clear cases (8)"><figcaption></figcaption></figure>

{% hint style="warning" %}
Question 11 also hides `/home` and `/spawn` until you hand out those
permissions. [A list of allowed commands](../guides/commands-and-tab.md) is less work.
{% endhint %}

<figure><img src="../.gitbook/assets/tour-aggressive.png" alt="PluginGuard setup: Hide every plugin command? with Turn on, Turn off, Skip, Pause and Stop"><figcaption></figcaption></figure>

## Step 3 - Finish

<figure><img src="../.gitbook/assets/tour-finish.png" alt="PluginGuard setup: That's everything. Run /pluginguard setup again any time"><figcaption></figcaption></figure>

No restart or reload needed. Questions 3 and 4 show for each player after they
rejoin.

Next: [See it working](check-it.md).

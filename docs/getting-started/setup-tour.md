# Run the setup tour

The tour asks about the main settings one at a time, in plain words, and every
answer is saved straight away. Eleven questions, about two minutes. Emerald SMP
keeps every default.

## Step 1 - Open the tour

In game, as an operator, run:

```
/pluginguard setup
```

`/pg setup` works too. The first question opens in a window:

<figure><img src="../.gitbook/assets/tour-hide-mode.png" alt="PluginGuard setup: What should /plugins answer? with Unknown command, An empty list, A fake list and No permission"><figcaption></figcaption></figure>

* **The top line** says where you are, like question 1 of 11.
* **The yellow line** is the question, with what it does underneath.
* **Currently** shows the setting as it is now.
* **Turn on** and **Turn off**, or the blue choices, save your answer and go to
  the next question.
* **Skip** goes on and leaves the setting as it is. **Back** goes to the
  question before.
* **Pause** closes the window; `/pluginguard setup continue` carries on from
  the same question later. **Stop** ends the tour, and
  PluginGuard reminds you about it once, a week later.
* Closed the window with Escape? `/pluginguard setup continue` works then too,
  until the server restarts.

{% hint style="info" %}
**On Spigot, or Paper 1.21.6 and older,** the tour shows in chat instead of a
window, with the same questions and clickable buttons.
{% endhint %}

## Step 2 - Pick what /plugins answers

Question 1 decides what players get when they type `/plugins`, `/version`,
`/help` or `/icanhasbukkit`. Emerald SMP clicks **Unknown command**, the
default. It is exactly the reply a made-up command gets, so nobody can tell a
plugin list was ever there. [Choose what players see](what-players-see.md)
shows all four answers.

## Step 3 - Pick how quickly staff are warned

Each snooping try adds points. Question 2 sets how many points a player needs
within a minute before staff are warned:

<figure><img src="../.gitbook/assets/tour-score.png" alt="PluginGuard setup: How quickly should staff be warned? with Very quickly (3), Normal (5) and Only clear cases (8)"><figcaption></figcaption></figure>

Emerald SMP clicks **Normal (5)**. [Catch players who go looking](../catching-probers.md)
explains the points.

## Step 4 - The switches that ship on

Questions 3 to 9 are all on by default. Emerald SMP clicks **Turn on** for
each:

| Question | On means |
| --- | --- |
| 3. Hide your server software? | The F3 screen and server list websites show "vanilla" instead of Paper |
| 4. Hide plugin channels? | Players' games are not told which plugin channels exist |
| 5. Hide plugin commands from TAB? | Hidden commands leave the TAB list and their TAB suggestions |
| 6. Block commands with a plugin name in front? | `/essentials:home` answers "Unknown command"; `/home` still works |
| 7. Block popular plugin commands? | `/lp`, `/we`, `/co` and the like answer "Unknown command" |
| 8. Hide the "no permission" reply? | A command a player may not use answers "Unknown command" |
| 9. Warn staff about snooping? | Staff and the console get a message when someone goes looking |

## Step 5 - The two that ship off

Questions 10 and 11 are off unless you turn them on:

| Question | On means | Emerald SMP |
| --- | --- | --- |
| 10. Keep a log of snooping attempts? | Every try is written to `plugins/PluginGuard/probes.log` | Off |
| 11. Hide every plugin command? | Players can't see or use any plugin command unless they have its `<command>.use` permission, like `home.use` for `/home`. This hides `/home` and `/spawn` too, until you hand out those permissions | Off |

<figure><img src="../.gitbook/assets/tour-aggressive.png" alt="PluginGuard setup: Hide every plugin command? with Turn on, Turn off, Skip, Pause and Stop"><figcaption></figcaption></figure>

Leave question 11 off unless you are ready to give out a permission for every
command your players use. A list of allowed commands is less work, see
[Plugin commands and TAB](../guides/commands-and-tab.md).

## Step 6 - Finish

After question 11 the tour says it is done:

<figure><img src="../.gitbook/assets/tour-finish.png" alt="PluginGuard setup: That's everything. Run /pluginguard setup again any time"><figcaption></figcaption></figure>

Every answer is already saved in `config.yml` and working. There is no need to
restart or reload. Questions 3 and 4 show for each player after they rejoin. Run `/pluginguard setup` again any time to change an answer.

Next: [See it working](check-it.md).

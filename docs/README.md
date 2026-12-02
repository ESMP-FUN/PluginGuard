# PluginGuard

Hide which plugins your server runs.

<figure><img src=".gitbook/assets/hero.png" alt="A player typed /pl, /ver and /about. Each answers Unknown or incomplete command, and staff get a PluginGuard warning naming the player"><figcaption></figcaption></figure>

A plugin list tells anyone looking for trouble exactly where to start: a plugin
with a known bug, an old version, a command to abuse. PluginGuard closes the
ways players find that list, and warns your staff when someone tries.

## What it hides

* `/plugins`, `/pl`, `/version`, `/ver`, `/about`, `/help`, `/icanhasbukkit`
* `/bukkit:...` and `/minecraft:...` commands
* Commands with a plugin name in front, like `/essentials:home`
* Plugin commands in the TAB list, and TAB suggestions after a hidden command
* The "You don't have permission" reply that proves a plugin is installed
* The server software on the F3 screen, and in the answer server list websites
  and scanners get
* The list of plugin channels every player's game gets when they join

Every blocked command gets the same reply a made-up command gets, so a player
can't tell what was hidden.

## Will it work on my server?

| | |
| --- | --- |
| Server software | **Paper**, **Purpur**, **Folia** or another Paper fork. **Spigot** works too, see below |
| Minecraft version | **1.21.x** up to **26.3**, ready for **26.4**. One download for all of them |
| Java | **21** for 1.21.x, **25** for 26.x |

{% hint style="info" %}
On Spigot, commands, TAB and warnings all work. The server software and plugin
channels can't be hidden there, because that needs Paper.
{% endhint %}

## How this guide works

Each page is one step and builds on the one before. The pictures come from a
test server called Emerald SMP, with PluginGuard and four small example plugins
(HomesPlus, ShopKeeper, LandClaims and a helper). Your own plugin names will
show where theirs do.

* **New here:** start with [Install it](getting-started/install.md). It takes
  two minutes, and PluginGuard works as soon as it is in.
* **Want a fake plugin list instead:** [Choose what players see](getting-started/what-players-see.md).
* **Want to know who is snooping:** [Catch players who go looking](catching-probers.md).

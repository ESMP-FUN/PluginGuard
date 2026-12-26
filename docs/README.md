# PluginGuard

Hide which plugins your server runs, and find out who goes looking.

<figure><img src=".gitbook/assets/hero.png" alt="A player typed /pl, /ver and /about. Each answers Unknown or incomplete command, and staff get a PluginGuard warning naming the player"><figcaption></figcaption></figure>

## What it hides

* `/plugins`, `/version`, `/help` and their other names
* `/bukkit:plugins`, `/essentials:home` and other commands with a colon
* Popular plugin commands, like `/lp` and `/we`
* The same commands, and their suggestions, in TAB
* The "no permission" reply that proves a plugin is there
* Server software and plugin channels (Paper only)

By default, every blocked command looks exactly like a typo.

## What you need

| | |
| --- | --- |
| Server | **Paper**, **Purpur**, **Folia** or another Paper fork. **Spigot** works without the Paper-only parts |
| Minecraft | **1.21.x** to **26.4.1**, one jar for all |
| Java | **21** for 1.21.x, **25** for 26.x |

## Where to start

* [Install it](getting-started/install.md), it takes two minutes
* [Choose what players see](getting-started/what-players-see.md)
* [Catch players who go looking](catching-probers.md)

The pictures show a test server with a few small example plugins.

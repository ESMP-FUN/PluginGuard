# Plugin commands and TAB

A plugin list is not the only giveaway. Players also try the commands of
popular plugins, or type a command with the plugin's name in front. This page
shows what PluginGuard does with each.

## Step 1 - See what gets blocked

Here a player tried some commands, one after another:

<figure><img src="../.gitbook/assets/commands-blocked.png" alt="[HomesPlus] /home works. Then Unknown or incomplete command for homesplus:home, bukkit:plugins, lp and claimadmin"><figcaption></figcaption></figure>

| Typed | Why it is blocked | Setting |
| --- | --- | --- |
| `/home` | Not blocked: it is a normal player command | |
| `/homesplus:home` | The part before the colon is the plugin's name | `block-namespaced-commands` |
| `/bukkit:plugins` | `/bukkit:` and `/minecraft:` commands reach the hidden ones another way | `block-bukkit-commands` |
| `/minecraft:trigger` | Not blocked: datapack menus need it | |
| `/lp` | One of the popular plugin commands players try | `block-common-plugin-commands` |
| `/claimadmin` | The player may not use it, and a "no permission" reply would prove LandClaims is there | `block-unknown-commands` |

Every one gets the exact same reply as a made-up command.

## Step 2 - Keep the popular commands your players use

`common-plugin-commands` lists commands of well-known plugins, like `lp`, `we`,
`co` and `dynmap`. If your players are meant to use one, take it off the list:

```yaml
common-plugin-commands:
  - "essentials"
  - "ess"
  # "dynmap" removed, so players can use /dynmap
```

Run `/pluginguard reload` afterwards.

## Step 3 - Leave TAB to PluginGuard

With `hide-tab-completion: true` the hidden commands leave the TAB list, as
[See it working](../getting-started/check-it.md) showed. It also stops the
suggestions after a hidden command, so `/version ` followed by TAB can't list
your plugins.

{% hint style="info" %}
**About the "no permission" reply.** Recent Paper versions already answer
"Unknown command" for most commands a player may not use. On Spigot, and for
older servers, `block-unknown-commands` does it. It only works for commands
that name their permission in the plugin; a plugin that checks the permission
itself and sends its own text can't be caught.
{% endhint %}

## Step 4 - Or allow only the commands you list

Want players to use a handful of commands and nothing else? List them, without
the slash:

```yaml
allowed-commands-only: true
allowed-commands:
  - "msg"
  - "home"
  - "spawn"
```

Every other command answers "Unknown command", also normal ones like `/me`.
Listing a command allows its other names too, so `msg` covers `/tell`. Commands
in `protected-commands` or `honeypot-commands` stay hidden even when you list
them here: to give players `/help`, take it out of `protected-commands`.

## Step 5 - Only if you want everything hidden: aggressive mode

`aggressive-mode: true` hides every plugin command from a player unless they
have `<command>.use`, for example `home.use` for `/home`. It is the tightest
setting, and also the most work: every command your players use needs that
permission handed out. The permission covers a command's other names too, so
`msg.use` also allows `/m`. Leave it off unless you want exactly that.

Next: [Server software and plugin channels](server-software.md).

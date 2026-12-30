# Plugin commands and TAB

## Step 1 - See what gets blocked

<figure><img src="../.gitbook/assets/commands-blocked.png" alt="[HomesPlus] /home works. Then Unknown or incomplete command for homesplus:home, bukkit:plugins, lp and claimadmin"><figcaption></figcaption></figure>

| Typed | Result | Setting |
| --- | --- | --- |
| `/home` | Works | |
| `/homesplus:home` | Blocked, it names the plugin | `block-namespaced-commands` |
| `/bukkit:plugins` | Blocked, another way to reach `/plugins` | `block-bukkit-commands` |
| `/minecraft:trigger` | Works, datapack menus need it | |
| `/lp` | Blocked, players try it to see if you run LuckPerms | `block-common-plugin-commands` |
| `/claimadmin` | Blocked, the player may not use it | `block-unknown-commands` |

`hide-tab-completion` takes the blocked commands out of TAB too.

{% hint style="info" %}
`block-unknown-commands` can't catch a plugin that checks the permission itself
and sends its own text.
{% endhint %}

## Step 2 - Keep the commands your players use

Remove them from `common-plugin-commands` in `config.yml`, then run
`/pluginguard reload`.

A command's other names are blocked with it: `luckperms` in the list also blocks
`/perms`. To allow `/perms`, remove `luckperms`.

## Step 3 - Want it stricter?

**Allow only the commands you list.** Everything else answers "Unknown command",
also `/me`:

```yaml
allowed-commands-only: true
allowed-commands:
  - "msg"
  - "home"
  - "spawn"
```

* `msg` also allows its other names, like `/tell`.
* Commands in `protected-commands` or `honeypot-commands` stay hidden. To allow
  `/help`, take it out of `protected-commands`.

**Or use a permission per command.** With `aggressive-mode: true`, players need
`<command>.use` for every plugin command, like `home.use` for `/home`. This is
the most work.

Next: [Server software and plugin channels](server-software.md).

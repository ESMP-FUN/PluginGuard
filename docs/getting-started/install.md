# Install PluginGuard

PluginGuard works as soon as it is installed. Everything it hides is on by
default.

## 1. Download it

There is one download, `PluginGuard-<version>.jar`, for Minecraft 1.21.x and
every 26.x version.

## 2. Install it

1. Stop the server.
2. Put the jar in your `plugins/` folder.
3. Start the server.

That is the whole job.

## 3. Give your staff the bypass

Players with `pluginguard.bypass` see the real server and are never counted as
snooping. Operators have it already. With LuckPerms:

```
/lp group staff permission set pluginguard.bypass true
```

## 4. Check it

Join as a normal player (not an operator) and type `/pl`. You should get
`Unknown or incomplete command`, the same as for a made-up command.

Run `/pluginguard status` as an operator to see everything that is on.

## 5. Take the tour (optional)

Type `/pluginguard setup` in game. It asks about the main settings one at a
time, and each answer works straight away. On Paper 1.21.6 and newer it opens
as a menu; elsewhere the questions appear in chat with buttons to click.

{% hint style="info" %}
Updates are checked for you. Staff are told when one is out, and
`/pluginguard update download` installs it on the next restart.
{% endhint %}

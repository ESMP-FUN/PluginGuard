# Install it

Put PluginGuard on your server. Everything it hides is on from the first start,
so this one step already protects you.

## Step 1 - Download it

There is one download, `PluginGuard-<version>.jar`, for Minecraft 1.21.x up to
26.4.1. The same file keeps working when you update Minecraft.

## Step 2 - Install it

1. Stop the server.
2. Put the jar in your `plugins/` folder.
3. Start the server.

The console says what PluginGuard found:

```
[PG »] Hooked into 1 network listener(s) to hide the in-game server brand and plugin channels.
[PG »] Running on Minecraft 26.4 (Paper). /pluginguard setup opens as a menu.
[PG »] Hiding 5 plugins from players.
```

{% hint style="info" %}
**On Spigot** the first line is a warning instead: "This server is not Paper,
so the server brand, plugin channels and query answer can't be hidden."
Everything else works.
{% endhint %}

## Step 3 - Give your staff the bypass

Players with `pluginguard.bypass` see the real server and are never counted as
snooping. Operators have it already. For a staff group in LuckPerms:

```
/lp group staff permission set pluginguard.bypass true
```

## Step 4 - Join as an operator

The first time an operator joins, PluginGuard offers its setup tour in chat:

<figure><img src="../.gitbook/assets/setup-reminder.png" alt="[PluginGuard] Want a quick tour of the main settings? Type /pluginguard setup."><figcaption></figcaption></figure>

The hint comes back at most once a week, three times in all, and stops for good
once you open the tour. If you stop the tour early, you get one more hint a week
later.

{% hint style="success" %}
**In a hurry?** You can skip the tour. Every answer it asks for already has a
safe default, and the next page only shows you what the defaults do.
{% endhint %}

Updates are checked for you. Staff are told when one is out, and
`/pluginguard update download` installs it on the next restart.

Next: [Run the setup tour](setup-tour.md).

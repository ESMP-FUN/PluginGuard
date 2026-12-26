# Install it

Everything it hides is on from the first start.

## Step 1 - Add the jar

1. Download `PluginGuard-<version>.jar`.
2. Stop the server and put the jar in `plugins/`.
3. Start the server.

The console says what it found:

```
[PG »] Hooked into 1 network listener(s) to hide the in-game server brand and plugin channels.
[PG »] Running on Minecraft 26.4 (Paper). /pluginguard setup opens as a menu.
[PG »] Hiding 5 plugins from players.
```

On Spigot the first line is a warning that the server brand, plugin channels
and query answer can't be hidden.

## Step 2 - Give your staff the bypass

Players with `pluginguard.bypass` see the real server and are never counted.
Operators have it already. For a LuckPerms group:

```
/lp group staff permission set pluginguard.bypass true
```

## Step 3 - Join as an operator

PluginGuard offers its setup tour in chat:

<figure><img src="../.gitbook/assets/setup-reminder.png" alt="[PluginGuard] Want a quick tour of the main settings? Type /pluginguard setup."><figcaption></figcaption></figure>

You can skip it: every setting has a safe default. The hint comes back at most
three times, a week apart, and once more a week after you stop a tour early.

Next: [Run the setup tour](setup-tour.md).

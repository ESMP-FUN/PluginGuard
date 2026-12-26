# See it working

Check with your own eyes what a snooping player gets. You need one account that
is not an operator, because operators have the bypass and see everything.

## Step 1 - Look as staff

As an operator, type `/pl`. You get the real list, the same as without
PluginGuard:

<figure><img src="../.gitbook/assets/plugins-real.png" alt="Server Plugins (5): DocsHelper, HomesPlus, LandClaims, PluginGuard, ShopKeeper"><figcaption></figcaption></figure>

That is what anyone could see before.

## Step 2 - Look as a player

Join with an account that is not an operator and type `/pl`:

<figure><img src="../.gitbook/assets/plugins-unknown-command.png" alt="Unknown or incomplete command. See below for error, pl<--[HERE]"><figcaption></figcaption></figure>

The same reply a made-up command gets. Nothing says a plugin list exists.

## Step 3 - Press TAB

Open chat and type `/`. The game lists every command the player may use. With
the bypass it names the plugin and server commands:

<figure><img src="../.gitbook/assets/tab-real.png" alt="The TAB list with the bypass: ?, about, bukkit:?, bukkit:about, bukkit:help, bukkit:pl, bukkit:plugins, bukkit:ver, bukkit:version, claim"><figcaption></figcaption></figure>

Without it, those are gone and only the everyday commands are left:

<figure><img src="../.gitbook/assets/tab-hidden.png" alt="The TAB list without the bypass: claim, home, homes, me, msg, sell, sethome, shop, teammsg, tell"><figcaption></figcaption></figure>

`/home`, `/shop` and `/claim` still work for players. Only the commands that
would give your plugins away are hidden.

## Step 4 - Check the status

As an operator, run `/pluginguard status` for everything that is on right now:

<figure><img src="../.gitbook/assets/command-status.png" alt="PluginGuard status: plugins being hidden 5, reply to /plugins unknown-command, TAB On, server brand vanilla, channels On, aggressive mode Off, probe detection On, honeypot commands 4"><figcaption></figcaption></figure>

{% hint style="info" %}
**Testing alone?** Take the bypass away from your own account for a moment.
With LuckPerms, `/lp user <name> permission set pluginguard.bypass false` makes
even an operator see what players see. Set it back to `true` afterwards.
{% endhint %}

To check one command without leaving the bypass, run `/pluginguard test` with it:

```
/pluginguard test essentials:home
```

It shows what a player without extra permissions gets, whether TAB shows the
command, and how many points it adds.

Next: [Choose what players see](what-players-see.md).

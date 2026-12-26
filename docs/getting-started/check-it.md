# See it working

Use an account that is not an operator. Operators see everything.

## Step 1 - Type /pl

As an operator you get the real list:

<figure><img src="../.gitbook/assets/plugins-real.png" alt="Server Plugins (5): DocsHelper, HomesPlus, LandClaims, PluginGuard, ShopKeeper"><figcaption></figcaption></figure>

As a player you get what a made-up command gets:

<figure><img src="../.gitbook/assets/plugins-unknown-command.png" alt="Unknown or incomplete command. See below for error, pl<--[HERE]"><figcaption></figcaption></figure>

## Step 2 - Press TAB

Type `/` in chat. With the bypass:

<figure><img src="../.gitbook/assets/tab-real.png" alt="The TAB list with the bypass: ?, about, bukkit:?, bukkit:about, bukkit:help, bukkit:pl, bukkit:plugins, bukkit:ver, bukkit:version, claim"><figcaption></figcaption></figure>

Without it:

<figure><img src="../.gitbook/assets/tab-hidden.png" alt="The TAB list without the bypass: claim, home, homes, me, msg, sell, sethome, shop, teammsg, tell"><figcaption></figcaption></figure>

`/home`, `/shop` and `/claim` still work for players.

## Step 3 - Check from your own account

`/pluginguard status` shows what is on:

<figure><img src="../.gitbook/assets/command-status.png" alt="PluginGuard status: plugins being hidden 5, reply to /plugins unknown-command, TAB On, server brand vanilla, channels On, aggressive mode Off, probe detection On, honeypot commands 4"><figcaption></figcaption></figure>

`/pluginguard test <command>` shows what a player without extra permissions
gets, and how many points it adds:

```
/pluginguard test essentials:home
```

{% hint style="info" %}
**Testing alone?** With LuckPerms,
`/lp user <name> permission set pluginguard.bypass false` shows you what players
see. Set it back to `true` afterwards.
{% endhint %}

Next: [Choose what players see](what-players-see.md).

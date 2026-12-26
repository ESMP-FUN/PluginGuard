# Server software and plugin channels

Needs Paper, Purpur, Folia or another Paper fork.

## Step 1 - Hide the server software

F3 without PluginGuard, top right:

<figure><img src="../.gitbook/assets/f3-brand-before.png" alt="The F3 screen, top right: Paper server"><figcaption></figcaption></figure>

And with it:

<figure><img src="../.gitbook/assets/f3-brand-after.png" alt="The F3 screen, top right: vanilla server"><figcaption></figcaption></figure>

Server list websites, scanners and the query answer get the same name. Pick your
own:

```yaml
hide-server-brand: true
fake-server-brand: "vanilla"
```

Rejoin to see a change on F3.

## Step 2 - Hide plugin channels

Plugins talk to client mods through channels like `worldedit:cui`. Every game
gets the full list on join, which names your plugins. `hide-plugin-channels`
empties it.

If a client mod stops working, allow its channel and rejoin:

```yaml
allowed-plugin-channels:
  - "worldedit:cui"
```

Staff with the bypass get the empty list too, so add the channels their mods
need.

Next: [Catch players who go looking](../catching-probers.md).

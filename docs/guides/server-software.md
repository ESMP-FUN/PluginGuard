# Server software and plugin channels

Two more giveaways have nothing to do with commands: the name of your server
software, and the plugin channels a player's game is told about when they join.
Both need Paper, Purpur or Folia.

## Step 1 - See the server software on F3

Press F3 in game. The top right names the server software. Without PluginGuard,
or with `hide-server-brand: false`:

<figure><img src="../.gitbook/assets/f3-brand-before.png" alt="The F3 screen, top right: Paper server"><figcaption></figcaption></figure>

With PluginGuard:

<figure><img src="../.gitbook/assets/f3-brand-after.png" alt="The F3 screen, top right: vanilla server"><figcaption></figcaption></figure>

The same fake name goes to server list websites and scanning tools that ask
your server what it runs, and to the query answer (`enable-query` in
`server.properties`), which also stops listing your plugins.

{% hint style="info" %}
The name is sent when a player joins. After changing it, rejoin to see the new
one on F3.
{% endhint %}

## Step 2 - Pick the name

```yaml
hide-server-brand: true
fake-server-brand: "vanilla"
```

`vanilla` makes your server look like it runs no plugins at all. Any other word
works too. Players on the wrong Minecraft version still see your version in
their server list, so they know which one to use.

## Step 3 - Plugin channels

Plugins that talk to client mods (WorldEdit's selection outlines, minimaps,
voice chat) use named channels, like `worldedit:cui`. Every player's game is
told the full list on join, and the names give the plugins away.
`hide-plugin-channels: true` empties that list. Players never see it, so there
is no picture; you notice it only if a client mod stops working.

If one does, let its channel through and have the player rejoin:

```yaml
allowed-plugin-channels:
  - "worldedit:cui"
```

{% hint style="info" %}
The channel list goes out before PluginGuard knows who the player is, so staff
with the bypass get the empty list too. Add the channels your staff's mods need.
{% endhint %}

Next: [Catch players who go looking](../catching-probers.md).

# Choose what players see

Pick the answer `/plugins`, `/version`, `/help` and `/icanhasbukkit` give. The
tour asked this as question 1; here is what each answer looks like.

## Step 1 - Compare the four answers

**`unknown-command`**, the default and the hardest to see through:

<figure><img src="../.gitbook/assets/plugins-unknown-command.png" alt="Unknown or incomplete command. See below for error, pl<--[HERE]"><figcaption></figcaption></figure>

**`empty`**, a plugin list with nothing in it:

<figure><img src="../.gitbook/assets/plugins-empty.png" alt="Plugins (0):"><figcaption></figcaption></figure>

**`fake-list`**, made-up names, and `/version` shows a made-up server:

<figure><img src="../.gitbook/assets/plugins-fake-list.png" alt="Plugins (4): ServerCore, WorldManager, CoreProtect, EveryoneChat. This server is running vanilla version 26.3"><figcaption></figcaption></figure>

**`permission-denied`**, your server's own "no permission" reply:

<figure><img src="../.gitbook/assets/plugins-permission-denied.png" alt="I'm sorry, but you do not have permission to perform this command. Please contact the server administrators if you believe that this is in error."><figcaption></figcaption></figure>

## Step 2 - Change it

Run the tour again (`/pluginguard setup`, question 1), or set it in
`plugins/PluginGuard/config.yml`:

```yaml
hide-mode: "fake-list"
```

Then run `/pluginguard reload`.

## Step 3 - Pick your fake plugin names

With `fake-list`, `/plugins` shows the names under `fake-plugins`. Pick names
that sound like a plain server:

```yaml
fake-plugins:
  - "ServerCore"
  - "WorldManager"
```

`/version` shows `fake-server-brand` (see [Server software and plugin channels](../guides/server-software.md))
and your real Minecraft version.
If that is `vanilla`, it shows Paper instead: plain Minecraft has no plugins, so
"vanilla" next to a plugin list would look fake.

{% hint style="info" %}
**Want different wording?** Every line except "Unknown command" and the "no
permission" reply is in `messages.yml`. See [Messages](../reference/messages.md).
Those two are copied from your server, so they always match it exactly.
{% endhint %}

Next: [Plugin commands and TAB](../guides/commands-and-tab.md).

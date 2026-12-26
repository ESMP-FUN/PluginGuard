# Choose what players see

Pick what `/plugins`, `/version`, `/help` and `/icanhasbukkit` answer.

## Step 1 - Compare the answers

**`unknown-command`**, the default and the most convincing:

<figure><img src="../.gitbook/assets/plugins-unknown-command.png" alt="Unknown or incomplete command. See below for error, pl<--[HERE]"><figcaption></figcaption></figure>

**`empty`**:

<figure><img src="../.gitbook/assets/plugins-empty.png" alt="Plugins (0):"><figcaption></figcaption></figure>

**`fake-list`**, which also fakes `/version`:

<figure><img src="../.gitbook/assets/plugins-fake-list.png" alt="Plugins (4): ServerCore, WorldManager, CoreProtect, EveryoneChat. This server is running vanilla version 26.3"><figcaption></figcaption></figure>

**`permission-denied`**, your server's own reply:

<figure><img src="../.gitbook/assets/plugins-permission-denied.png" alt="I'm sorry, but you do not have permission to perform this command. Please contact the server administrators if you believe that this is in error."><figcaption></figcaption></figure>

## Step 2 - Set it

Answer question 1 of `/pluginguard setup`, or edit `config.yml` and run
`/pluginguard reload`:

```yaml
hide-mode: "fake-list"
fake-plugins:
  - "ServerCore"
  - "WorldManager"
```

With `fake-list`, `/version` shows your `fake-server-brand` and real Minecraft
version. If the brand is `vanilla` it says Paper, because plain Minecraft has no
plugins.

To change the wording, see [Messages](../reference/messages.md).

Next: [Plugin commands and TAB](../guides/commands-and-tab.md).

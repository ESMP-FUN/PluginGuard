# Honeypots, Discord and kicks

All of this is in `config.yml`. Run `/pluginguard reload` after a change.

## Step 1 - Set a honeypot

A made-up command only a snooper would try. One try is a warning:

<figure><img src="../.gitbook/assets/alert-honeypot.png" alt="Unknown or incomplete command for opme, then the PluginGuard warning listing honeypot:opme"><figcaption></figcaption></figure>

```yaml
honeypot-commands:
  - "opme"
  - "forceop"
```

Pick names that don't exist on your server.

## Step 2 - Send warnings to Discord

1. In Discord, open the channel's settings, then **Integrations**, then
   **Webhooks**.
2. Create a webhook and copy its URL.
3. Paste it into `config.yml` and reload:

```yaml
logging:
  detection:
    discord-webhook: "https://discord.com/api/webhooks/..."
```

4. Run `/pluginguard test-discord` to check it.

<!-- picture: discord-warning, a PluginGuard warning as it arrives in a Discord channel -->

## Step 3 - Kick automatically

`alert-commands` runs console commands on a warning. You can use `%player%`,
`%uuid%` and `%score%`:

```yaml
logging:
  detection:
    alert-commands:
      - "kick %player% Please don't probe the server."
```

<figure><img src="../.gitbook/assets/alert-kick.png" alt="Connection Lost: Please don't probe the server. Back to Server List"><figcaption></figcaption></figure>

## Step 4 - Keep a record

`log-to-file` writes every try to `plugins/PluginGuard/probes.log`:

```yaml
logging:
  log-to-file: true
```

```
2026-12-02 12:50:31 BSTester bcacfff0-a8fc-31f4-99f8-ba6c2a26b78a [medium] /pl
```

Every other setting is in [Settings](../reference/settings.md).

# Honeypots, Discord and kicks

A warning in chat only helps while staff are online. This page adds a trap
for snoopers, sends warnings to Discord, and can kick a snooper on the spot.

## Step 1 - Set a honeypot

A honeypot is a made-up command that only someone searching your server would
try, like `/opme` or `/forceop`. One try is 5 points, so it sets off a
warning straight away:

<figure><img src="../.gitbook/assets/alert-honeypot.png" alt="Unknown or incomplete command for opme, then the PluginGuard warning listing honeypot:opme"><figcaption></figcaption></figure>

The player gets "Unknown command" like for anything else. Four honeypots ship
with PluginGuard; add your own:

```yaml
honeypot-commands:
  - "opme"
  - "forceop"
  - "getop"
  - "plugindump"
```

Pick names that really don't exist on your server, or your own staff will set
them off.

## Step 2 - Send warnings to Discord

1. In Discord, open the channel's settings, then **Integrations**, then
   **Webhooks**.
2. Create a webhook and copy its URL.
3. Paste it into `config.yml`:

```yaml
logging:
  detection:
    discord-webhook: "https://discord.com/api/webhooks/..."
```

4. Run `/pluginguard reload`.
5. Run `/pluginguard test-discord`. A test message shows up in the channel, or
   PluginGuard tells you what is wrong.

Each warning then also appears in that channel, with the player's name and ID,
their points and what they typed.

<!-- picture: discord-warning, a PluginGuard warning as it arrives in a Discord channel -->

## Step 3 - Kick automatically

`alert-commands` runs console commands when a player sets off a warning.
`%player%` is their name, `%uuid%` their ID, `%score%` their points:

```yaml
logging:
  detection:
    alert-commands:
      - "kick %player% Please don't probe the server."
```

The player is disconnected with your message:

<figure><img src="../.gitbook/assets/alert-kick.png" alt="Connection Lost: Please don't probe the server. Back to Server List"><figcaption></figcaption></figure>

Any console command works, for example a temporary ban from your ban plugin.

## Step 4 - Keep a record

To keep every try, not only the warnings, turn on the log file (question 10 of
the tour):

```yaml
logging:
  log-to-file: true
```

Each try becomes one line in `plugins/PluginGuard/probes.log`, with the time,
the player, their ID, how serious it was and what they typed:

```
2026-12-02 12:50:31 BSTester bcacfff0-a8fc-31f4-99f8-ba6c2a26b78a [medium] /pl
2026-12-02 12:50:37 BSTester bcacfff0-a8fc-31f4-99f8-ba6c2a26b78a [honeypot] honeypot:opme
```

Past `log-max-size-mb` (5 MB) the file moves to `probes.old.log` and a new one
starts.

Next: [Settings the tour doesn't ask about](../getting-started/more-settings.md).

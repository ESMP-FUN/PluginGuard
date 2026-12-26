# Troubleshooting

<details>

<summary>A player can't use a command they should have</summary>

It is probably in `common-plugin-commands`, or `aggressive-mode` or
`allowed-commands-only` is on. `/pluginguard test <command>` shows what they get.

* Remove the command from `common-plugin-commands`, or
* With `aggressive-mode`, give the player `<command>.use`, like `home.use`, or
* With `allowed-commands-only`, add it to `allowed-commands`

Then run `/pluginguard reload`.

</details>

<details>

<summary>A client mod stopped working (WorldEdit CUI and similar)</summary>

`hide-plugin-channels` hides the channel the mod needs. Add it to
`allowed-plugin-channels`, then have the player rejoin:

```yaml
allowed-plugin-channels:
  - "worldedit:cui"
```

</details>

<details>

<summary>I still see the real plugin list</summary>

You have `pluginguard.bypass`, which operators get by default. Test with an
account that is not an operator.

</details>

<details>

<summary>The F3 screen still shows Paper</summary>

* Check `hide-server-brand: true`
* Rejoin. The name is sent when you join, so a change shows only after that
* Look in the console at startup for "Can't hide the in-game server brand". Your
  server version may not support it yet. Please report it with the version.
* On Spigot this can't be hidden

</details>

<details>

<summary>A player typed /pl and /ver but no warning came</summary>

That is 4 points, and the default `score-threshold` is 5. A third try, like
`/about`, or one honeypot command sets it off. Lower `score-threshold` to 4 or
3 if you want warnings sooner. Also check the player has no
`pluginguard.bypass`: operators have it, and are never counted.

</details>

<details>

<summary>Staff get too many warnings</summary>

Raise `score-threshold` or `alert-cooldown-seconds`, or remove commands your
players use legitimately from `common-plugin-commands`.

</details>

<details>

<summary>Discord warnings don't arrive</summary>

Run `/pluginguard test-discord` to see why. The console says it too. "must start with https://" means the URL was pasted
wrong. "Discord refused the warning (HTTP 404)" means the webhook was deleted in Discord; make a new
one.

</details>

<details>

<summary>The setup tour shows in chat, not in a window</summary>

The window needs Paper 1.21.7 or newer. On Spigot and older Paper versions the
same questions come in chat, with buttons to click. The console says which one
your server gets at startup.

</details>

# Troubleshooting

<details>

<summary>A player can't use a command they should have</summary>

Run `/pluginguard test <command>` to see what they get. Then, in `config.yml`:

* Remove it from `common-plugin-commands`
* With `allowed-commands-only`, add it to `allowed-commands`
* With `aggressive-mode`, give the player `<command>.use`, like `home.use`

Run `/pluginguard reload` afterwards.

</details>

<details>

<summary>/pluginguard reload says there is a mistake in a file</summary>

Your old settings stay on until it is fixed. The console names the line. Often it
is a missing quote or a wrong number of spaces.

</details>

<details>

<summary>A client mod stopped working</summary>

Add its channel to `allowed-plugin-channels`, like `worldedit:cui`, reload, then
have the player rejoin.

</details>

<details>

<summary>I still see the real plugin list</summary>

Operators have the bypass. Test with an account that is not an operator.

</details>

<details>

<summary>The F3 screen still shows Paper</summary>

* Check `hide-server-brand: true`, then rejoin
* Look in the console for "Can't hide the in-game server brand". If it is there,
  please report it with your server version
* On Spigot this can't be hidden

</details>

<details>

<summary>A player typed /pl and /ver but no warning came</summary>

That is 4 points, and a warning needs 5. Lower `score-threshold` to get it
sooner. Operators are never counted.

</details>

<details>

<summary>Staff get too many warnings</summary>

Raise `score-threshold` or `alert-cooldown-seconds`, or remove commands your
players use from `common-plugin-commands`.

</details>

<details>

<summary>Discord warnings don't arrive</summary>

Run `/pluginguard test-discord`. It says what is wrong.

</details>

<details>

<summary>The setup tour shows in chat, not in a window</summary>

The window needs Paper 1.21.7 or newer.

</details>

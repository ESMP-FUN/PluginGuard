# Docs pictures

Taken on Paper 26.3 with the hidden test client (../test-servers/test-client):
1280x800, GUI scale 2, render distance 2, max FPS 15, English, survival mode.
Server: `tools/docs-guide/install.sh`, then from `../test-servers`:
`./start.sh profiles/pluginguard-docs-26.3 ../PluginGuard/build/libs/PluginGuard-<version>.jar profiles/pluginguard-docs-26.3/testplugins/*.jar`.
Raw grabs are kept in that profile's `grabs/` folder; `crops.py` cuts them.

## The stage

install.sh also builds four made-up plugins from `stand-ins/`, so there is
something to hide: HomesPlus (`/home`, `/sethome`, `/homes`), ShopKeeper
(`/shop`, `/sell`), LandClaims (`/claim`, and `/claimadmin` with a permission)
and DocsHelper. DocsHelper's console command `docsperm BSTester <permission>
true|false|clear` gives the test player single permissions, so it can be a
plain player with `pluginguard.alerts` (staff warnings) but without
`pluginguard.bypass`.

After the first start, from the console: `gamerule advance_time false`,
`gamerule advance_weather false`, `gamerule log_admin_commands false`,
`gamerule spawn_mobs false`, `time set 6000`, `weather clear`, `op BSTester`.
The view: `tp BSTester 202.5 67 201.5 0 0` (sunflowers on a grassy slope).

Settings are changed by editing `plugins/PluginGuard/config.yml` and
`pg reload` from the console. Wait about 3 seconds after the reload before
typing in game, or the old setting answers. For the warning pictures:
`logging.detection.enabled: true`, `alert-cooldown-seconds: 0`, and the bypass
taken away. Between the other pictures detection was off so no warning got
into them.

Order matters for two of them. F3 before: join with `hide-server-brand: false`
(the name is sent on join). F3 after: rejoin with it on. The setup reminder
shows once per week per player: delete `plugins/PluginGuard/setup-state.yml`
to see it again. A messages.yml already on the server keeps its old text:
delete it after a text change.

Chat tips: F3+D clears chat. Typing `/` in chat opens the command list; with
that list open, Escape has to be pressed twice to close chat.

## Shots

To retake: the three tour questions (their order changed, so the numbers in the
pictures are old), command-status.png and plugins-fake-list.png.

| Raw grab | Picture | What it shows |
| --- | --- | --- |
| 01-join | setup-reminder.png | The tour hint on an operator's first join |
| 03-tour1 | tour-aggressive.png | Tour question 11, an on and off question |
| 05-tour3 | tour-hide-mode.png | Tour question 1, the four /plugins answers |
| 06-tour4 | tour-score.png | Tour question 2, the warning points (`/pg setup pause 1`, then `/pg setup continue`) |
| 08-finish | tour-finish.png | The tour's last window |
| 09-status | command-status.png | `/pg status` with chat open |
| 10-pl-real | plugins-real.png | `/pl` as an operator: the real list |
| 11-tab-real | tab-real.png | `/` in chat as a plain player with `pluginguard.bypass` |
| 12-tab-hidden | tab-hidden.png | The same without the bypass |
| 02-f3-before | f3-brand-before.png | F3, top right: "Paper" server |
| 13-f3-after | f3-brand-after.png | F3, top right: "vanilla" server |
| 14-pl-unknown-command | plugins-unknown-command.png | `/pl` as a plain player, default answer |
| 14-pl-empty | plugins-empty.png | `/pl` with `hide-mode: empty` |
| 14-pl-fake-list | plugins-fake-list.png | `/pl` and `/version` with `hide-mode: fake-list` |
| 14-pl-permission-denied | plugins-permission-denied.png | `/pl` with `hide-mode: permission-denied` |
| 15-blocked | commands-blocked.png | `/home`, `/homesplus:home`, `/bukkit:plugins`, `/lp`, `/claimadmin` |
| 17-alert | hero.png, alert-chat.png | `/pl`, `/ver`, `/about` and the staff warning (score 6) |
| 18-honeypot | alert-honeypot.png | `/opme` and the warning |
| 19-kick | alert-kick.png | Kicked by `alert-commands` (`kick %player% Please don't probe the server.`) |

Afterwards: `oxipng -o 4 --strip safe docs/.gitbook/assets/*.png`.

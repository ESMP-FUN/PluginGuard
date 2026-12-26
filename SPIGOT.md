[CENTER]
[SIZE=7][B]PluginGuard[/B][/SIZE]
[SIZE=4][COLOR=#888888]Stop players from seeing which plugins your server runs.[/COLOR][/SIZE]

[SIZE=3][B]Minecraft 1.21.x - 26.4.1  |  Paper  |  Purpur  |  Folia  |  Spigot[/B][/SIZE]

[IMG]https://raw.githubusercontent.com/ESMP-FUN/PluginGuard/main/docs/.gitbook/assets/hero.png[/IMG]
[/CENTER]


Type [COLOR=#cc6633][ICODE]/pl[/ICODE][/COLOR] on most servers and you get the full plugin list.
That list is a gift to anyone looking for a way in: a plugin with a known bug, an old version, a command to abuse.
PluginGuard closes every way players find it out, and warns your staff when someone tries.

Lightweight, no database. Drop it in and you're protected.


[SPOILER=What it hides]
[LIST]
[*][ICODE]/plugins[/ICODE], [ICODE]/pl[/ICODE], [ICODE]/ver[/ICODE], [ICODE]/version[/ICODE], [ICODE]/about[/ICODE], [ICODE]/help[/ICODE], [ICODE]/icanhasbukkit[/ICODE]
[*][ICODE]/bukkit:...[/ICODE] and [ICODE]/minecraft:...[/ICODE] commands, like [ICODE]/bukkit:plugins[/ICODE]
[*]Commands with a plugin name in front, like [ICODE]/essentials:home[/ICODE]. The part before the colon [B]is[/B] the plugin's name
[*]Plugin commands in the TAB list, and TAB suggestions after a hidden command
[*]The "You don't have permission" reply, which quietly proves a plugin is installed
[*]The server software, on the F3 screen in game [B]and[/B] for server list websites and scanners
[*]The list of plugin channels every player's game gets on join, which names plugins like WorldEdit outright
[*]The query port, which normally hands your full plugin list to anyone who asks
[/LIST]
Every blocked command gets exactly the reply a made-up command gets, so players can't tell anything was hidden.
[/SPOILER]
[SPOILER=Features]
[LIST]
[*][B]Choose what players see.[/B] "Unknown command", an empty list, a fake plugin list, or your server's "no permission" message.
[*][B]Fake plugin list.[/B] Make a heavily modded server look like plain Paper with a couple of harmless extras.
[*][B]Blocks popular plugin commands.[/B] [ICODE]/essentials[/ICODE], [ICODE]/lp[/ICODE], [ICODE]/we[/ICODE], [ICODE]/co[/ICODE], [ICODE]/mv[/ICODE], [ICODE]/dynmap[/ICODE] and more all answer "Unknown command".
[*][B]Fake server brand.[/B] Show [COLOR=#33aa33]vanilla[/COLOR], or anything you like, on the F3 screen and to server list websites.
[*][B]Allowed commands only.[/B] List what players may use. Everything else answers "Unknown command".
[*][B]Aggressive mode.[/B] Hide every plugin command unless a player has permission for it.
[*][B]Warns your staff.[/B] Notices when someone goes looking and tells staff in game. Normal [ICODE]/help[/ICODE] use is ignored.
[*][B]Discord warnings and automatic kicks.[/B] Get every warning in a Discord channel, and kick or ban probers automatically.
[*][B]Honeypot commands.[/B] Made-up commands no normal player would type. One use and you know who is snooping.
[*][B]Test and look back.[/B] [ICODE]/pluginguard test[/ICODE] shows what players get for a command, [ICODE]/pluginguard history[/ICODE] who has been snooping.
[*][B]Staff bypass.[/B] Staff see the real server and are never counted.
[*][B]Every message editable[/B] in [ICODE]messages.yml[/ICODE].
[*][B]Instant reload.[/B] Run [ICODE]/pluginguard reload[/ICODE], no restart.
[*][B]Setup tour.[/B] [ICODE]/pluginguard setup[/ICODE] asks about the main settings one at a time, in game, and every answer works straight away.
[/LIST]
[IMG]https://raw.githubusercontent.com/ESMP-FUN/PluginGuard/main/docs/.gitbook/assets/tour-hide-mode.png[/IMG]
[IMG]https://raw.githubusercontent.com/ESMP-FUN/PluginGuard/main/docs/.gitbook/assets/alert-chat.png[/IMG]
[/SPOILER]
[SPOILER=Compatibility]
[LIST]
[*][B]Minecraft:[/B] 1.21.x up to 26.4.1
[*][B]Java:[/B] 21 for 1.21.x, 25 for 26.x
[*][B]Best on:[/B] Paper, Purpur, Pufferfish, Folia, Leaf and other Paper forks
[*][B]Spigot / CraftBukkit:[/B] works. The server brand, plugin channels and query answer can't be hidden there
[*][B]Folia:[/B] fully supported
[/LIST]
One download, [B]PluginGuard-<version>.jar[/B], for every version above.
[/SPOILER]
[SPOILER=Installation]
[LIST=1]
[*]Put the jar in your [ICODE]plugins/[/ICODE] folder.
[*]Start the server.
[/LIST]
That's it, everything is on by default. Join as an operator and run [ICODE]/pluginguard setup[/ICODE] for a short tour of the main settings.
To change anything, edit [ICODE]plugins/PluginGuard/config.yml[/ICODE] and run [ICODE]/pluginguard reload[/ICODE]. 
Every setting is explained in the config and in the [URL=https://github.com/ESMP-FUN/PluginGuard/tree/main/docs]guide[/URL].
[/SPOILER]
[SPOILER=Commands & permissions]
[LIST]
[*][ICODE]/pluginguard reload[/ICODE]: loads your changes to the config and messages
[*][ICODE]/pluginguard status[/ICODE]: shows what is being hidden right now
[*][ICODE]/pluginguard setup[/ICODE]: a short tour of the main settings, in game
[*][ICODE]/pluginguard test <command>[/ICODE]: shows what a normal player gets for a command
[*][ICODE]/pluginguard test-discord[/ICODE]: sends a test message to your Discord channel
[*][ICODE]/pluginguard history [player][/ICODE]: shows the latest snooping attempts
[*][ICODE]/pluginguard update[/ICODE]: checks for a new version and installs it
[*]Short form [ICODE]/pg[/ICODE]. All need [ICODE]pluginguard.reload[/ICODE]
[/LIST]
[LIST]
[*][ICODE]pluginguard.bypass[/ICODE]: see the real server, never counted (default: [ICODE]OP[/ICODE])
[*][ICODE]pluginguard.reload[/ICODE]: use [ICODE]/pluginguard[/ICODE] (default: [ICODE]OP[/ICODE])
[*][ICODE]pluginguard.setup[/ICODE]: use [ICODE]/pluginguard setup[/ICODE] and get its reminder on join, together with [ICODE]pluginguard.reload[/ICODE] (default: [ICODE]OP[/ICODE])
[*][ICODE]pluginguard.alerts[/ICODE]: get snooping warnings in chat (default: [ICODE]OP[/ICODE])
[/LIST]
[/SPOILER]


[SIZE=5][B]Pairs well with Better Anti Dupe[/B][/SIZE]

Running PluginGuard? Take a look at [URL=https://www.spigotmc.org/resources/better-anti-dupe.135719/][B]Better Anti-Dupe[/B][/URL] too.
It follows every item from where it came from and catches duplication.
Hiding your plugin list makes it harder for dupers to know what they're up against, so the two work well together.


[CENTER]
[SIZE=4][B]Source & support[/B][/SIZE]

[URL=https://github.com/ESMP-FUN/PluginGuard/tree/main/docs]Guide[/URL]  |  [URL=https://github.com/ESMP-FUN/PluginGuard]GitHub: source & issues[/URL]  |  [URL=https://ko-fi.com/darkstarworks]Donate on Ko-fi[/URL]
[/CENTER]

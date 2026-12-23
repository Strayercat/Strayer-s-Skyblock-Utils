# Changelog (since 5.1.0)

**SSU now needs [YACL](https://modrinth.com/mod/yacl) instead of Cloth Config.** Install YACL before updating.

## New
- **Warp Bar**: a column of warp buttons on the left of the screen, clickable whenever a menu is open
    - Pick the warps with **Edit Warp Buttons** in the HUD editor, adjustable scale
- **SkyCofl lookup**: hover or hold a SkyBlock item and press `I` to open its SkyCofl page in the in-game browser
    - `/ssu cofl [item]`, and an optional tooltip hint showing the key
- **Recipe HUD**: press `R` on a recipe's result or Supercraft button to pin it and see which ingredients you still need
    - Pin several recipes: hold `R` + `←` / `→` to switch, `R` + `Delete` to unpin
    - `/ssu recipes remove [item]` and `/ssu recipes clear`
- **Custom waypoints**: `/ssu waypoint add <pos> <name> [banner|text]`, `remove` and `clear`. They last until you change worlds
- **Full controller support** with [Controlify](https://modrinth.com/mod/controlify) 4.0.0 or newer (optional)
    - Works in SSU's menus, HUD editor and in-game browser, with button hints and vibration
    - A notification suggests Controlify if you use a controller without it (can be turned off)
- **Inventory Buttons** upgrades
    - Multiple pages
    - Right click, Shift + right click and Ctrl + right click actions
    - Many more SSU actions: SkyCofl, NPC finder, waypoints, glowing players, carries, recipes, auto-rejoin, manual downtime, party invites and more
    - New tooltip showing what each click does
    - Buttons can be turned off per location
    - `/ssu buttons reset`
- **Tooltip scrolling**: scroll to move an item's tooltip up or down, hold `Shift` to move it sideways
- **Tooltip scale** setting
- **Notification scale** setting, also in the HUD editor with a live preview
- **Notifications keybind** (unbound by default): opens a screen to click your notifications without opening chat
- **Update notification**: tells you when a new SSU version is out, click it to open that version on Modrinth
- **NPC finder**: right click [Display] to warp there and show the waypoint
- **Keep Screens Open**: the server no longer closes your inventory, chat or SSU screens, like when a loot chest opens (can be turned off)
- `/ssu wiki <item>` to search the wiki for any item
- `/ssu carry adjust <player> amount|price <value>` to change a carry you already started
- **Glacite waypoints**: option to only show Umber and Tungsten when a commission needs them
- **System Messages HUD**: adjustable history length in its HUD editor menu
- 102 new chat filters, including rare drops, boss down, fire sales, quiver, salvaging and Dragon's Nest messages

## Changes
- **Better performance**: HUDs, glowing players, nameplates and chat do much less work, and the mod file is smaller
- New config screen, with clearer categories
- Chat filters now have their own screen with a tab per category, also opened with `/ssu chatfilters`
- Reworked Glowing Players screen with a rotating player preview and a new color palette
- Carries now start with `/ssu carry start <player> <amount> <price>`
- Removed the option to preload the in-game browser, it now only loads when you open it
- Mobs already on the Bestiary HUD keep their place instead of jumping to the top
- Location lists in the HUD editor, button editor and warp buttons editor now show each location's head
- HUDs are darkened behind open menus
- Party invite notifications flash red if you're already in a party
- In voice activation mode, the push to talk key now mutes you while held
- Mic test no longer sends your voice to others
- Obvious gemstones now show Crystal Hollows gems in the Glacite Tunnels too
- The Great Glacite Lake now counts as the Glacite Tunnels
- Nameplates are slightly transparent
- 50 more NPCs in the NPC finder, and updated locations for the mining update

## Fixes
- Minecraft hanging and writing a crash report when closing the game
- Right and middle clicks not working in the System Messages HUD
- [Display] on an NPC only working once
- SSU emojis replacing other mods' custom icons
- Emoji button icons and emoji picker alignment
- Breaking Power Warning chat filter not hiding the message
- Auto-rejoin still going off when you turned it off during its delay

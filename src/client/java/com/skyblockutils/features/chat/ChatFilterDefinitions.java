package com.skyblockutils.features.chat;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class ChatFilterDefinitions {

    public static class FilterCategory {
        public final String name;
        public final String tooltip;
        public final String requiredLocation;
        public final List<FilterEntry> entries = new ArrayList<>();
        public final List<FilterCategory> subCategories = new ArrayList<>();

        public FilterCategory(String name, String tooltip) {
            this(name, tooltip, null);
        }

        public FilterCategory(String name, String tooltip, String requiredLocation) {
            this.name = name;
            this.tooltip = tooltip;
            this.requiredLocation = requiredLocation;
        }

        public void addEntry(FilterEntry entry) {
            entries.add(entry);
        }

        public void addSubCategory(FilterCategory category) {
            subCategories.add(category);
        }
    }

    public static class FilterEntry {
        public final String configKey;
        public final String displayName;
        public final String tooltip;
        public final String regex;
        public final boolean defaultValue;
        public final Pattern pattern;
        public final String requiredLocation;

        public FilterEntry(String configKey, String displayName, String tooltip, String regex, boolean defaultValue, String requiredLocation) {
            this.configKey = configKey;
            this.displayName = displayName;
            this.tooltip = tooltip;
            this.regex = regex;
            this.defaultValue = defaultValue;
            this.pattern = Pattern.compile(regex);
            this.requiredLocation = requiredLocation;
        }

        public FilterEntry(String configKey, String displayName, String tooltip, String regex) {
            this(configKey, displayName, tooltip, regex, false, null);
        }
    }

    private static final List<FilterCategory> ROOT_CATEGORIES = new ArrayList<>();

    static {
        ROOT_CATEGORIES.add(buildGeneral());
        ROOT_CATEGORIES.add(buildEconomy());
        ROOT_CATEGORIES.add(buildIsland());
        ROOT_CATEGORIES.add(buildCombat());
        ROOT_CATEGORIES.add(buildDungeons());
        ROOT_CATEGORIES.add(buildCrimsonIsle());
        ROOT_CATEGORIES.add(buildFishing());
        ROOT_CATEGORIES.add(buildHunting());
        ROOT_CATEGORIES.add(buildMining());
        ROOT_CATEGORIES.add(buildEvents());
    }

    private static FilterCategory buildGeneral() {
        FilterCategory root = new FilterCategory("General", "General game messages");

        FilterCategory skyblockJoin = new FilterCategory("SkyBlock Join", "Messages shown when joining SkyBlock");
        skyblockJoin.addEntry(new FilterEntry("welcomeToSkyblock", "Welcome to SkyBlock", "Filter 'Welcome to Hypixel SkyBlock!' messages", "^Welcome to Hypixel SkyBlock!$"));
        skyblockJoin.addEntry(new FilterEntry("lastUpdate", "Last Update", "Filter 'Latest update: SkyBlock...' messages", "^Latest update: SkyBlock .+ CLICK$"));
        skyblockJoin.addEntry(new FilterEntry("playingOnProfile", "Playing on Profile", "Filter 'You are playing on profile:' messages", "^You are playing on profile: .+$"));
        skyblockJoin.addEntry(new FilterEntry("profileId", "Profile ID", "Filter 'Profile ID:' messages", "^Profile ID: .+$"));
        skyblockJoin.addEntry(new FilterEntry("unclaimedEventRewards", "Unclaimed Event Rewards", "Filter unclaimed event rewards messages", "^(You have \\d+ unclaimed event rewards?!|>>> CLICK HERE to claim! <<<|Event rewards are deleted after \\d+ SkyBlock years!)$"));
        skyblockJoin.addEntry(new FilterEntry("gexpEarned", "GEXP & Event EXP Earned", "Filter 'You earned X GEXP from playing SkyBlock!' and Event EXP messages", "^You earned [\\d,]+ (?:GEXP(?: \\+ [\\d,]+ Event EXP)?|Event EXP) from playing SkyBlock!$"));
        root.addSubCategory(skyblockJoin);

        FilterCategory travel = new FilterCategory("Travel", "Warping, visiting and server switching messages");
        travel.addEntry(new FilterEntry("sendingToServer", "Sending to Server", "Filter 'Sending to server...' messages", "^(?:Sending to server .+|Sending to Mineshaft|Transferring to Dark Auction)\\.{3}$"));
        travel.addEntry(new FilterEntry("warpingMessage", "Warping Message", "Filter 'Warping...' messages", "^(Warping\\.{3}|Warping you to your SkyBlock island\\.{3}|Warping using transfer token\\.{3})$"));
        travel.addEntry(new FilterEntry("requestJoin", "Request Join", "Filter 'Request join for [server]...' messages", "^Request join for .+\\.{3}$"));
        travel.addEntry(new FilterEntry("serverAlreadyRequested", "Server Already Requested", "Filter 'You have already requested a server!' messages", "^You have already requested a server! Please wait a bit\\.$"));
        travel.addEntry(new FilterEntry("visitRequest", "Visit Request", "Filter 'Finding player...' and 'Sending a visit request...' messages", "^(?:Finding player|Sending a visit request)\\.{3}$"));
        travel.addEntry(new FilterEntry("islandNotVisited", "Island Not Visited", "Filter 'You need to have visited this island at least once' messages", "^You need to have visited this island at least once before fast traveling to it!$"));
        travel.addEntry(new FilterEntry("unknownDestination", "Unknown Destination", "Filter 'Unknown destination!' messages", "^Unknown destination! Check the Fast Travel menu to view options!$"));
        travel.addEntry(new FilterEntry("warpFailed", "Warp Failed", "Filter 'Couldn't warp you! Try again later.' messages", "^Couldn't warp you!(?: Try again later\\. \\(\\w+\\))?$"));
        travel.addEntry(new FilterEntry("warpedTo", "Warped To", "Filter 'Warped to [place]!' messages", "^Warped to .+!$"));
        root.addSubCategory(travel);

        FilterCategory itemsStash = new FilterCategory("Items & Stash", "Item, stash and accessory messages");
        itemsStash.addEntry(new FilterEntry("stashPickup", "Stash Pickup", "Filter 'From stash: [item]' messages", "^From stash: .+$"));
        itemsStash.addEntry(new FilterEntry("stashPickedUpAll", "Stash Emptied", "Filter 'You picked up all items from your item stash!' messages", "^You picked up all (?:items|materials) from your (?:item|material) stash!$"));
        itemsStash.addEntry(new FilterEntry("cannotSalvage", "Can't Be Salvaged", "Filter 'This item cannot be salvaged!' messages", "^This item cannot be salvaged!$"));
        itemsStash.addEntry(new FilterEntry("salvageFull", "Salvage Full", "Filter 'You already have the maximum amount of items ready for salvage!' messages", "^You already have the maximum amount of items ready for salvage!$"));
        itemsStash.addEntry(new FilterEntry("autoRecombobulator", "Auto Recombobulator", "Filter 'Your Auto Recombobulator recombobulated [item]!' messages", "^Your Auto Recombobulator(?: \\d+)? recombobulated .+!$"));
        itemsStash.addEntry(new FilterEntry("quiverFilled", "Quiver Filled", "Filter 'You filled your quiver with X extra arrows!' messages", "^You filled your quiver with [\\d,]+ extra arrows!$"));
        itemsStash.addEntry(new FilterEntry("powerOrbRemoved", "Power Orb Removed", "Filter 'Your previous [orb] was removed!' messages", "^Your previous .+ (?:Power Orb|Lantern) was removed!$"));
        itemsStash.addEntry(new FilterEntry("accessoryPower", "Accessory Power", "Filter 'You selected the [power] power for your Accessory Bag!' messages", "^You selected the .+ power for your Accessory Bag!$"));
        itemsStash.addEntry(new FilterEntry("powerOrbDespawned", "Power Orb Despawned", "Filter 'Your [orb] despawned.' messages", "^Your .+ Power Orb despawned\\.$"));
        itemsStash.addEntry(new FilterEntry("loadoutEquipped", "Loadout Equipped", "Filter 'You equipped [loadout]!' messages", "^You equipped .+!$"));
        itemsStash.addEntry(new FilterEntry("quiverLow", "Quiver Low", "Filter 'QUIVER! You only have X [arrows] left!' and 'You have run out of [arrows]!' messages", "^QUIVER! You (?:only have [\\d,]+ .+ left|have run out of .+)!$"));
        itemsStash.addEntry(new FilterEntry("quiverSwitched", "Quiver Switched", "Filter 'Your quiver has switched to shooting [arrow]!' messages", "^Your quiver has switched to shooting .+!$"));
        itemsStash.addEntry(new FilterEntry("alreadyEquipped", "Already Equipped", "Filter 'You already have something equipped!' messages", "^You already have something equipped! To change your equipment, go to the Stats & Equipment menu found in your SkyBlock Menu!$"));
        itemsStash.addEntry(new FilterEntry("salvageResult", "Salvage Results", "Filter 'You salvaged X items for:' messages and the essence listed under them", "^(?:You salvaged [\\d,]+ items? for:|[\\d,]+x (?:\\w+ )+Essence!)$"));
        root.addSubCategory(itemsStash);

        FilterCategory pets = new FilterCategory("Pets", "Pet related messages");
        pets.addEntry(new FilterEntry("petLevelUp", "Pet Level Up", "Filter 'Your [pet] leveled up to level X!' messages", "^Your .+ leveled up to level \\d+!$"));
        pets.addEntry(new FilterEntry("petSummoned", "Pet Summoned", "Filter 'You summoned your [pet]!' messages", "^You summoned your .+!$"));
        pets.addEntry(new FilterEntry("petDespawned", "Pet Despawned", "Filter 'You despawned your [pet]!' messages", "^You despawned your .+!$"));
        pets.addEntry(new FilterEntry("petAutopet", "Autopet", "Filter 'Autopet equipped your [pet]!' messages", "^Autopet equipped your .+! VIEW RULE$"));
        root.addSubCategory(pets);

        FilterCategory abilities = new FilterCategory("Abilities", "Item ability messages");
        abilities.addEntry(new FilterEntry("abilityCooldown", "On Cooldown", "Filter 'This ability is on cooldown for Xs.' messages", "^This ability is on cooldown for [\\d.]+s\\.$"));
        abilities.addEntry(new FilterEntry("abilityNoMana", "Not Enough Mana", "Filter 'Not enough mana!' messages", "^Not enough mana! \\(Costs [\\d,]+ mana\\)$"));
        abilities.addEntry(new FilterEntry("abilitySelfHeal", "Self Heal", "Filter 'You healed yourself for X health!' messages", "^You healed yourself for [\\d,.]+ health!$"));
        abilities.addEntry(new FilterEntry("abilityGuesting", "Disabled While Guesting", "Filter 'This ability is disabled while guesting!' messages", "^This ability is disabled while guesting!$"));
        abilities.addEntry(new FilterEntry("abilityCreeperVeil", "Creeper Veil", "Filter Creeper Veil activated and de-activated messages", "^(?:Not enough vitality! )?Creeper Veil (?:Activated|De-activated)!(?: \\(Expired\\))?$"));
        abilities.addEntry(new FilterEntry("disabledHere", "Can't Use Here", "Filter messages about items, abilities, commands and menus that don't work where you are", "^(?:(?:You cannot|Cannot) use this item here!|Abilities are disabled in this area!|This (?:command|menu) is disabled here!|Profile Management is disabled in Dungeons!)$"));
        root.addSubCategory(abilities);

        FilterCategory potionsBuffs = new FilterCategory("Potions & Buffs", "Potion and buff messages");
        potionsBuffs.addEntry(new FilterEntry("potionBuff", "Potion Buff", "Filter 'BUFF! You splashed yourself with/have gained [effect]!' messages", "^BUFF! You (?:splashed yourself with|have gained|were splashed by) .+!(?: Press TAB or type /effects to view your active effects!)?$"));
        potionsBuffs.addEntry(new FilterEntry("godPotion", "God Potion", "Filter 'God Potion expires in Xs' and 'God Potion has expired!' messages", "^God Potion (?:expires in .+|has expired!)$"));
        root.addSubCategory(potionsBuffs);

        FilterCategory deathsLoot = new FilterCategory("Deaths & Loot", "Death and loot messages");
        deathsLoot.addEntry(new FilterEntry("deathMessages", "Death Messages", "Filter death messages", "^☠ .+$"));
        deathsLoot.addEntry(new FilterEntry("coinsLostOnDeath", "Coins Lost on Death", "Filter 'You died and lost X coins!' messages", "^You died and lost [\\d.,]+ coins!$"));
        deathsLoot.addEntry(new FilterEntry("lootShare", "Loot Share", "Filter 'LOOT SHARE You received loot for assisting' messages", "^LOOT SHARE!? You received loot for assisting .+!$"));
        deathsLoot.addEntry(new FilterEntry("rareDrop", "Rare Drop", "Filter every 'RARE DROP!' message, valuable drops included", "^RARE DROP! .+$"));
        deathsLoot.addEntry(new FilterEntry("veryRareDrop", "Very Rare Drop", "Filter every 'VERY RARE DROP!' message, valuable drops included", "^VERY RARE DROP! .+$"));
        deathsLoot.addEntry(new FilterEntry("crazyRareDrop", "Crazy Rare Drop", "Filter every 'CRAZY RARE DROP!' message, valuable drops included", "^CRAZY RARE DROP! .+$"));
        deathsLoot.addEntry(new FilterEntry("rareReward", "Other Players' Rare Rewards", "Filter 'RARE REWARD! [player] found a [item] in their [type] Chest!' messages", "^RARE REWARD! \\w{3,16} found an? .+ in their .+ Chest!$"));
        root.addSubCategory(deathsLoot);

        FilterCategory experiments = new FilterCategory("Experiments", "Experimentation Table messages");
        experiments.addEntry(new FilterEntry("experimentClaimed", "Rewards Claimed", "Filter 'You claimed the [experiment] rewards!' messages", "^You claimed the (?:Ultrasequencer|Chronomatron|Superpairs) rewards!$"));
        experiments.addEntry(new FilterEntry("experimentRewards", "Reward List", "Filter '+X Enchanting Exp' and '+X Superpairs clicks' messages", "^\\+[\\d,.]+k? (?:Enchanting Exp|Superpairs clicks?)$"));
        experiments.addEntry(new FilterEntry("experimentCooldown", "On Cooldown", "Filter 'This experiment is on cooldown!' and 'You may only play practice mode!' messages", "^(?:This experiment is on cooldown!|You may only play practice mode!)$"));
        experiments.addEntry(new FilterEntry("experimentAddonsFirst", "Play Add-ons First", "Filter 'Play the add-on experiments before playing Superpairs!' messages", "^Play the add-on experiments before playing Superpairs!$"));
        experiments.addEntry(new FilterEntry("experimentCannotReset", "Can't Afford Reset", "Filter 'You cannot afford to reset your experiments!' messages", "^You cannot afford to reset your experiments!$"));
        root.addSubCategory(experiments);

        FilterCategory rngMeter = new FilterCategory("RNG Meter", "RNG Meter selection messages");
        rngMeter.addEntry(new FilterEntry("rngMeterSet", "Drop Selected", "Filter 'You set your [type] RNG Meter to drop [item]!' messages", "^You set your .+ RNG Meter to drop .+!$"));
        rngMeter.addEntry(new FilterEntry("rngMeterAlreadySelected", "Already Selected", "Filter 'You have already selected this drop!' messages", "^You have already selected this drop!$"));
        rngMeter.addEntry(new FilterEntry("rngMeterReset", "Drop Reset", "Filter 'You reset your selected drop for your [type] RNG Meter!' messages", "^You reset your selected drop for your .+ RNG Meter!$"));
        root.addSubCategory(rngMeter);

        FilterCategory watchdog = new FilterCategory("Watchdog", "Watchdog announcements");
        watchdog.addEntry(new FilterEntry("watchdogAnnouncement", "Watchdog Announcement", "Filter every line of the Watchdog announcement", "^(?:\\[WATCHDOG ANNOUNCEMENT]|Watchdog has banned [\\d,]+ players in the last 7 days\\.|Staff have banned an additional [\\d,]+ in the last 7 days\\.|Blacklisted modifications are a bannable offense!)$"));
        root.addSubCategory(watchdog);

        FilterCategory abiphone = new FilterCategory("Abiphone", "Abiphone messages");
        abiphone.addEntry(new FilterEntry("abiphoneCall", "Incoming Call", "Filter '✆ RING...' messages and the caller's name. You won't be able to pick up from chat", "^✆ (?:(?:RING\\.{3}\\s*)+(?:\\[PICK UP])?|.+ ✆)$"));
        root.addSubCategory(abiphone);

        FilterCategory miscellaneous = new FilterCategory("Miscellaneous", "Other general messages");
        miscellaneous.addEntry(new FilterEntry("emptyMessages", "Empty Messages", "Filter empty messages", "^\\s*$"));
        miscellaneous.addEntry(new FilterEntry("npcMessages", "NPC Messages", "Filter all NPC dialogue ('[NPC] ...')", "^\\[NPC] .+$"));
        miscellaneous.addEntry(new FilterEntry("slowDown", "Slow Down", "Filter 'Whoa! Slow down there!' messages", "^Whoa! Slow down there!$"));
        miscellaneous.addEntry(new FilterEntry("commandCooldown", "Command Cooldown", "Filter 'You may only use this command after Xs on the server!' messages", "^You may only use this command after \\d+s on the server!$"));
        root.addSubCategory(miscellaneous);

        return root;
    }

    private static FilterCategory buildEconomy() {
        FilterCategory root = new FilterCategory("Economy", "Bank, Auction House, Bazaar and NPC shop messages");

        FilterCategory bank = new FilterCategory("Bank", "Bank related messages");
        bank.addEntry(new FilterEntry("depositingCoins", "Depositing Coins", "Filter 'Depositing coins...' messages", "^Depositing coins\\.{3}$"));
        bank.addEntry(new FilterEntry("withdrawingCoins", "Withdrawing Coins", "Filter 'Withdrawing coins...' messages", "^Withdrawing coins\\.{3}$"));
        bank.addEntry(new FilterEntry("depositedCoins", "Deposited Coins", "Filter 'Deposited X coins! There's now Y coins in the account!' messages", "^Deposited .+ coins! There's now .+ coins in the account!$"));
        bank.addEntry(new FilterEntry("withdrewCoins", "Withdrew Coins", "Filter 'Withdrew X coins! There's now Y coins left in the account!' messages", "^Withdrew .+ coins! There's now .+ coins left in the account!$"));
        bank.addEntry(new FilterEntry("bankInterest", "Interest", "Filter bank interest messages", "^(?:You have just received|Since you've been away you earned) [\\d,.]+ coins as interest in your (?:co-op|personal) bank account!$"));
        root.addSubCategory(bank);

        FilterCategory auctionHouse = new FilterCategory("Auction House", "Auction House related messages");
        auctionHouse.addEntry(new FilterEntry("puttingCoinsInEscrow", "Putting Coins In Escrow", "Filter 'Putting coins in escrow...' messages", "^Putting coins in escrow...$"));
        auctionHouse.addEntry(new FilterEntry("puttingItemInEscrow", "Putting Item In Escrow", "Filter 'Putting item in escrow...' messages", "^Putting item in escrow...$"));
        auctionHouse.addEntry(new FilterEntry("processingPurchase", "Processing Purchase", "Filter 'Processing purchase...' messages", "^Processing purchase...$"));
        auctionHouse.addEntry(new FilterEntry("settingUpAuction", "Setting Up Auction", "Filter 'Setting up the auction...' messages", "^Setting up the auction...$"));
        auctionHouse.addEntry(new FilterEntry("claimingBinAuction", "Claiming BIN Auction", "Filter 'Claiming BIN auction...' messages", "^Claiming BIN auction...$"));
        auctionHouse.addEntry(new FilterEntry("ahEscrowRefunded", "Escrow Refunded", "Filter 'Escrow refunded [x] coins for BIN Auction Buy!'", "^Escrow refunded .+ coins for BIN Auction Buy!$"));
        auctionHouse.addEntry(new FilterEntry("auctionStarted", "Auction Started", "Filter 'Auction started for [item]!' messages", "^(BIN )?Auction started for .*!$"));
        auctionHouse.addEntry(new FilterEntry("auctionPurchased", "Item Purchased", "Filter 'You purchased [item] for [x] coins!' messages", "^You purchased .+ for .+ coins!$"));
        auctionHouse.addEntry(new FilterEntry("auctionClaimed", "Auction Claimed", "Filter 'You claimed [item] from [player]'s auction!'", "^You claimed .+ from .+'s auction!$"));
        auctionHouse.addEntry(new FilterEntry("auctionError", "Auction Error", "Filter 'There was an error with the auction house!' messages", "^There was an error with the auction house! \\(\\w+\\)$"));
        auctionHouse.addEntry(new FilterEntry("auctionCollected", "Auction Collected", "Filter messages shown when you collect a sold or expired auction", "^(?:You collected [\\d,]+ coins from selling .+ in an auction!|(?:\\[[^]]+] )?\\w{3,16} collected an (?:auction for [\\d,]+ coins|expired auction)!|You claimed .+ back from your expired auction!)$"));
        root.addSubCategory(auctionHouse);

        FilterCategory bazaar = new FilterCategory("Bazaar", "Bazaar related messages");
        bazaar.addEntry(new FilterEntry("bazaarBought", "Bought", "Filter '[Bazaar] Bought x[x] [item] for [amount] coins!' messages", "^\\[Bazaar] Bought .+x .+ for .+ coins!$"));
        bazaar.addEntry(new FilterEntry("bazaarSold", "Sold", "Filter '[Bazaar] Sold [x]x [item] for [amount] coins!' messages", "^\\[Bazaar] Sold .+x .+ for .+ coins!$"));
        bazaar.addEntry(new FilterEntry("bazaarNoBuyer", "No Buyer", "Filter '[Bazaar] Couldn't find any buyers for [item]!' messages", "^\\[Bazaar] Couldn't find any buyers for .+!$"));
        bazaar.addEntry(new FilterEntry("executingInstantSell", "Executing Instant Sell", "Filter '[Bazaar] Executing instant sell...' messages", "^\\[Bazaar] Executing instant (?:sell|buy)\\.{3}$"));
        bazaar.addEntry(new FilterEntry("bazaarEscrowRefunded", "Escrow Refunded", "Filter 'Escrow refunded [amount]x [item]!' messages", "^Escrow refunded .+x .+!$"));
        bazaar.addEntry(new FilterEntry("checkingEscrow", "Checking Escrow", "Filter 'Checking escrow for recent transaction...' messages", "^Checking escrow for recent transaction\\.{3}$"));
        bazaar.addEntry(new FilterEntry("bazaarOrdersChanged", "Orders Changed", "Filter '[Bazaar] The Buy Orders for this item changed too much!' messages", "^\\[Bazaar] The Buy Orders for this item changed too much!$"));
        bazaar.addEntry(new FilterEntry("bazaarVolatile", "Volatile Market", "Filter '[Bazaar] Seems like a volatile market!' messages", "^\\[Bazaar] Seems like a volatile market!$"));
        bazaar.addEntry(new FilterEntry("bazaarNothingToSell", "Nothing To Sell", "Filter '[Bazaar] You don't have anything to sell!' messages", "^\\[Bazaar] You don't have anything to sell!$"));
        bazaar.addEntry(new FilterEntry("bazaarNoMatch", "No Items Matched", "Filter '[Bazaar] No items could be matched to buyers!' messages", "^\\[Bazaar] No items could be matched to buyers!$"));
        root.addSubCategory(bazaar);

        FilterCategory npcShop = new FilterCategory("NPC Shop", "NPC sell related messages");
        npcShop.addEntry(new FilterEntry("itemSold", "Item Sold", "Filter 'You sold [item] [x]x for [amount] Coins!' messages", "^You sold .+ x.+ for .+ Coins?!$"));
        npcShop.addEntry(new FilterEntry("itemCantBeSold", "Can't Be Sold", "Filter 'That item cannot be sold!' messages", "^That item cannot be sold!$"));
        npcShop.addEntry(new FilterEntry("itemBoughtBack", "Item Bought Back", "Filter 'You bought back [item] for X Coins!' messages", "^You bought back .+ x[\\d,]+ for [\\d,.]+ Coins?!$"));
        npcShop.addEntry(new FilterEntry("itemPurchased", "Item Bought", "Filter 'You bought [item]!' messages", "^You bought (?!back )(?!a bonus charge ).+!$"));
        npcShop.addEntry(new FilterEntry("cannotAfford", "Can't Afford", "Filter 'You cannot afford this!' and 'You don't have enough Coins/Bits/Gems!' messages", "^(?:(?:\\[Bazaar] )?You cannot afford this!|You don't have enough (?:Coins|Bits|Gems)!)$"));
        root.addSubCategory(npcShop);

        return root;
    }

    private static FilterCategory buildIsland() {
        FilterCategory root = new FilterCategory("Island", "Private island messages");

        FilterCategory parkour = new FilterCategory("Parkour", "Island parkour messages");
        parkour.addEntry(new FilterEntry("placedParkourStartOrEnd", "Placed Start / End", "Filter 'You placed a Parkour Start/End.' messages", "^You placed a Parkour Start/End.$"));
        parkour.addEntry(new FilterEntry("removedParkourStartOrEnd", "Removed Start / End", "Filter 'You removed a Parkour Start/End.' messages", "^You removed a Parkour Start/End.$"));
        parkour.addEntry(new FilterEntry("startedParkour", "Started Parkour", "Filter 'Started parkour [name]!' messages", "^Started parkour .+!$"));
        parkour.addEntry(new FilterEntry("finishedParkour", "Finished Parkour", "Filter 'Finished parkour [name] in [time]!' messages", "^Finished parkour .+ in .+!$"));
        parkour.addEntry(new FilterEntry("canceledParkour", "Canceled Parkour", "Filter 'Cancelled parkour!' messages", "^Cancelled parkour!.*$"));
        parkour.addEntry(new FilterEntry("resetParkourTime", "Reset Time", "Filter 'Reset time for parkour [name]!' messages", "^Reset time for parkour .+!$"));
        parkour.addEntry(new FilterEntry("reachedCheckpoint", "Reached Checkpoint", "Filter 'Reached checkpoint #[x] for parkour [name]!' messages", "^Reached checkpoint #\\d for parkour .+!$"));
        parkour.addEntry(new FilterEntry("wrongChackpoint", "Wrong Checkpoint", "Filter 'Wrong checkpoint for parkour [name]!' messages", "^Wrong checkpoint for parkour .+!$"));
        root.addSubCategory(parkour);

        FilterCategory teleportPads = new FilterCategory("Teleport Pads", "Teleport pad messages");
        teleportPads.addEntry(new FilterEntry("placedTeleportPad", "Placed Pad", "Filter 'You placed down a [name]!' messages", "^You placed down a .+! RIGHT CLICK the Teleport Pad to change its settings!$"));
        teleportPads.addEntry(new FilterEntry("pickedUpTeleportPad", "Picked Up Pad", "Filter 'You have picked up the Teleport Pad!' messages", "^You have picked up the Teleport Pad!$"));
        teleportPads.addEntry(new FilterEntry("teleportPad", "Warped", "Filter 'Warped from X Teleport Pad to Y Teleport Pad!' messages", "^Warped from the .+ Teleport Pad to the .+ Teleport Pad!$"));
        teleportPads.addEntry(new FilterEntry("setTeleportDirection", "Set Direction", "Filter 'Set teleport direction to: [direction]' messages", "^Set teleport direction to: .+$"));
        teleportPads.addEntry(new FilterEntry("setTeleportDestination", "Set Destination", "Filter 'Set Teleport Pad destination to the [destination]!'", "^Set Teleport Pad destination to the .+!$"));
        teleportPads.addEntry(new FilterEntry("teleportPadNameChanged", "Name Changed", "Filter 'Teleport pad name changed!' messages", "^Teleport pad name changed!$"));
        teleportPads.addEntry(new FilterEntry("setTeleportPadIcon", "Set Icon", "Filter 'Set Teleport Pad icon to [icon]!' messages", "^Set Teleport Pad icon to .+!$"));
        teleportPads.addEntry(new FilterEntry("teleportPadNoDestination", "No Destination Set", "Filter 'This Teleport Pad does not have a destination set!'", "^This Teleport Pad does not have a destination set!$"));
        teleportPads.addEntry(new FilterEntry("invalidName", "Invalid Name", "Filter 'Invalid name' messages", "^Invalid name$"));
        root.addSubCategory(teleportPads);

        FilterCategory islandEggs = new FilterCategory("Island Eggs", "Island egg messages");
        islandEggs.addEntry(new FilterEntry("foundEgg", "Found Egg", "Filter 'You found an egg!' messages", "^You found an egg!$"));
        islandEggs.addEntry(new FilterEntry("eggsRemain", "Eggs Remain", "Filter '[x] eggs remain...' messages", "^\\d+ eggs remain\\.\\.\\.$"));
        islandEggs.addEntry(new FilterEntry("alreadyFoundEgg", "Already Found", "Filter 'You already found this egg!' messages", "^You already found this egg!$"));
        islandEggs.addEntry(new FilterEntry("foundAllEggs", "Found All Eggs", "Filter 'Wow, you found them all!' messages", "^Wow, you found them all!$"));
        root.addSubCategory(islandEggs);

        FilterCategory enchantedHoppers = new FilterCategory("Enchanted Hoppers", "Enchanted Hopper messages (only active on your island)", "Your Island");
        enchantedHoppers.addEntry(new FilterEntry("hopperCoins", "Coins Received", "Filter 'You received X coins!' messages from Enchanted Hoppers", "^You received [\\d,.]+ coins!$"));
        root.addSubCategory(enchantedHoppers);

        return root;
    }

    private static FilterCategory buildCombat() {
        FilterCategory root = new FilterCategory("Combat", "Combat related messages");

        FilterCategory killCombo = new FilterCategory("Kill Combo", "Kill combo messages");
        killCombo.addEntry(new FilterEntry("killCombo", "Kill Combo", "Filter '+X Kill Combo' messages", "^\\+\\d+ Kill Combo.*$"));
        killCombo.addEntry(new FilterEntry("killComboExpired", "Kill Combo Expired", "Filter 'Your Kill Combo has expired!' messages", "^Your Kill Combo has expired! You reached a \\d+ Kill Combo!$"));
        root.addSubCategory(killCombo);

        FilterCategory slayers = new FilterCategory("Slayers", "Slayer related messages");
        slayers.addEntry(new FilterEntry("slayerQuestStarted", "Quest Started", "Filter quest started messages", "^SLAYER QUEST STARTED!$"));
        slayers.addEntry(new FilterEntry("slayerQuestComplete", "Quest Complete", "Filter quest complete messages", "^SLAYER QUEST COMPLETE!$"));
        slayers.addEntry(new FilterEntry("slayerQuestCancelled", "Quest Cancelled", "Filter quest cancelled messages", "^Your Slayer Quest has been cancelled!$"));
        slayers.addEntry(new FilterEntry("slayerLevelUpdate", "Level Update", "Filter Slayer 'Next LVL in' and 'LVL MAXED OUT!' messages", "^.+ Slayer LVL \\d+ - (?:Next LVL in [\\d.,]+ XP|LVL MAXED OUT)!$"));
        slayers.addEntry(new FilterEntry("slayCombatXP", "Slay Combat XP", "Filter combat XP requirements for slayers", "^» Slay [\\d.,]+ Combat XP worth of .*\\.$"));
        slayers.addEntry(new FilterEntry("slayerMiniBossSpawned", "Mini-Boss Spawned", "Filter mini-boss spawn messages", "^(?:SLAYER MINI-BOSS .+ has spawned|MINIBOSS! An? .+ spawned)!$"));
        slayers.addEntry(new FilterEntry("autoSlayerCoinsTaken", "Auto-Slayer Coins", "Filter coins taken for auto-slayer", "^Took [\\w,.]+ coins from your bank for auto-slayer\\.{3}$"));
        slayers.addEntry(new FilterEntry("rngMeterUpdate", "RNG Meter Update", "Filter RNG meter XP messages", "^RNG Meter - [\\d.,]+ Stored XP$"));
        slayers.addEntry(new FilterEntry("cannotDamageEnemy", "Cannot Damage Enemy", "Filter messages when enemy can't be damaged", "^You need to kill .* to damage this!$"));
        slayers.addEntry(new FilterEntry("visitMaddox", "Visit Maddox", "Filter instructions to visit Maddox", "^Visit Maddox in the Hub's tavern to complete Slayer quests!$"));
        slayers.addEntry(new FilterEntry("slayerBossSpawned", "Boss Spawned", "Filter 'SLAYER BOSS! The [boss] spawned!' messages", "^SLAYER BOSS! The .+ spawned!$"));
        slayers.addEntry(new FilterEntry("slayerKillHealing", "Kill Healing", "Filter 'Your Slayer Kill gave you X HP healing' messages", "^Your Slayer Kill gave you [\\d,.]+ HP healing for \\d+ seconds!$"));
        slayers.addEntry(new FilterEntry("slayerQuestFailed", "Quest Failed", "Filter quest failed messages, including 'You died! Maddox will be disappointed!'", "^(?:SLAYER QUEST FAILED!|» You died! Maddox will be disappointed!)$"));
        root.addSubCategory(slayers);

        FilterCategory arachne = new FilterCategory("Arachne", "Arachne messages");
        arachne.addEntry(new FilterEntry("arachneDialogue", "Arachne", "Filter '[BOSS] Arachne:' dialogue", "^\\[BOSS] Arachne: .*$"));
        arachne.addEntry(new FilterEntry("arachneVenomShot", "Venom Shot", "Filter 'Arachne's Brood used Venom Shot on you' messages", "^Arachne's Brood used Venom Shot on you hitting you for [\\d,.]+ damage and infecting you with venom\\.$"));
        arachne.addEntry(new FilterEntry("arachneSummon", "Arachne Summoned", "Filter '[player] placed an Arachne's Calling/Crystal!' messages", "^☄ \\w{3,16} placed an Arachne(?:'s Calling| Crystal)!(?: Something is awakening!)?(?: \\(\\d/4\\))?$"));
        root.addSubCategory(arachne);

        FilterCategory theEnd = new FilterCategory("The End", "Dragon and End Island messages");
        theEnd.addEntry(new FilterEntry("summoningEyePlaced", "Summoning Eye Placed", "Filter '[player] placed a Summoning Eye!' messages", "^☬ \\w{3,16} placed a Summoning Eye! (?:Brace yourselves! )?\\(\\d/8\\)$"));
        theEnd.addEntry(new FilterEntry("dragonSpawned", "Dragon Spawned", "Filter 'The [type] Dragon has spawned!' messages", "^☬ The \\w+ Dragon has spawned!$"));
        theEnd.addEntry(new FilterEntry("enderCrystalDestroyed", "Ender Crystal Destroyed", "Filter '[player] destroyed an Ender Crystal!' messages", "^☬ \\w{3,16} destroyed an Ender Crystal!$"));
        theEnd.addEntry(new FilterEntry("dragonEggSpawned", "Dragon Egg Spawned", "Filter 'The Dragon Egg has spawned!' messages", "^☬ The Dragon Egg has spawned!$"));
        theEnd.addEntry(new FilterEntry("dragonGate", "Dragon's Gate", "Filter every 'The Dragon's Gate...' message", "^☬ The Dragon's Gate (?:is weakening|is starting to budge|is nearly open|has opened)!$"));
        theEnd.addEntry(new FilterEntry("enderNode", "Ender Node", "Filter 'ENDER NODE! You found [item]!' messages, valuable finds included", "^ENDER NODE! You found .+!$"));
        theEnd.addEntry(new FilterEntry("endTremor", "Tremor", "Filter 'You feel a tremor from beneath the earth!' messages", "^You feel a tremor from beneath the earth!$"));
        theEnd.addEntry(new FilterEntry("yourSacrifice", "Your Sacrifices", "Filter 'SACRIFICE! You turned [item] into X Dragon Essence!' messages and their bonus loot", "^(?:SACRIFICE! You turned .+ into [\\d,]+ Dragon Essence!|BONUS LOOT! You also received .+ from your sacrifice!)$"));
        theEnd.addEntry(new FilterEntry("otherSacrifices", "Other Players' Sacrifices", "Filter 'SACRIFICE! [player] turned [item] into X Dragon Essence!' messages and their bonus loot", "^(?:SACRIFICE! (?!You turned)(?:\\[[^\\]]+] )?\\w{3,16} turned .+ into [\\d,]+ Dragon Essence!|BONUS LOOT! They also received .+ from their sacrifice!)$"));
        theEnd.addEntry(new FilterEntry("altarItem", "Altar Item Needed", "Filter 'Use the Altar with a sacrificeable item in hand!' messages", "^Use the Altar with a sacrificeable item in hand!$"));
        root.addSubCategory(theEnd);

        FilterCategory bossResults = new FilterCategory("Boss Results", "Damage and rewards shown after a boss fight");
        bossResults.addEntry(new FilterEntry("bossResults", "Boss Down", "Filter the whole '[boss] DOWN!' message: final blow, damage ranking and rewards (dragons, End Stone Protector, Arachne, Crimson Isle minibosses)", "^(?:(?:\\w+ DRAGON|END STONE PROTECTOR|ARACHNE|BLADESOUL|MAGE OUTLAW|BARBARIAN DUKE X|MAGMA BOSS|ASHFANG) DOWN!|(?:\\[[^]]+] )?\\w{3,16} dealt the final blow\\.|\\d(?:st|nd|rd) Damager - .+ - [\\d,.]+|Your Damage: [\\d,.]+ .*\\(Position #\\d+\\)|Zealots Contributed: [\\d,]+/[\\d,]+|Runecrafting: \\+[\\d,.]+ XP(?: Bits: \\+[\\d,]+)?|You gained [\\d,]+ Reputation for killing the miniboss!|\\+[\\d,]+ Dragon Essence)$"));
        root.addSubCategory(bossResults);

        return root;
    }

    private static FilterCategory buildDungeons() {
        FilterCategory root = new FilterCategory("Dungeons", "Dungeon messages, most are only filtered in The Catacombs");

        FilterCategory partyFinderJoining = new FilterCategory("Party Finder & Joining", "Party finder and queue messages (active everywhere)");
        partyFinderJoining.addEntry(new FilterEntry("partyFinderQueue", "Party Finder Queue", "Filter 'Queueing your party...' and 'De-listing your group...' messages", "^(?:Queueing your party|De-listing your group)\\.{3}$"));
        partyFinderJoining.addEntry(new FilterEntry("dungeonQueue", "Queuing Message", "Filter 'Queuing... (Attempt X/Y)' messages", "^Queuing\\.{3} \\(Attempt \\d+/\\d+\\)$"));
        partyFinderJoining.addEntry(new FilterEntry("dungeonNoEffects", "No Potion Effects", "Filter 'You are not allowed to use Potion Effects while in Dungeon' messages", "^You are not allowed to use Potion Effects while in Dungeon.*$"));
        root.addSubCategory(partyFinderJoining);

        FilterCategory classSpecific = new FilterCategory("Class Specific", "Class-related messages", "The Catacombs");
        classSpecific.addEntry(new FilterEntry("dungeonStatsDoubled", "Stats Doubled", "Filter 'Your stats are doubled because you are the only player using this class'", "^Your .+ stats are doubled because you are the only player using this class!$"));
        classSpecific.addEntry(new FilterEntry("dungeonClassStats", "Class Stats", "Filter class stat messages (e.g., [Berserk], [Archer], etc.)", "^\\[(Berserk|Archer|Tank|Mage|Healer)] .*$"));
        classSpecific.addEntry(new FilterEntry("dungeonClassMilestones", "Class Milestones", "Filter class milestone damage messages", "^(Berserk|Archer|Tank|Mage|Healer) Milestone .:.*$"));
        classSpecific.addEntry(new FilterEntry("dungeonBonePlating", "Bone Plating", "Filter 'Your bone plating reduced the damage' messages", "^Your bone plating reduced the damage you took by [\\d,]+(?:\\.\\d+)?!$"));
        classSpecific.addEntry(new FilterEntry("dungeonClassSelection", "Class Selection", "Filter class selection messages", "^(?:.+ (?:have )?selected the .+ (?:Dungeon )?Class!|You already have this class selected!)$"));
        classSpecific.addEntry(new FilterEntry("healerWish", "Healer Wish", "Filter healer Wish heal messages", "^.*'s Wish healed you for .+ health and granted you an absorption shield with .+ health!$"));
        classSpecific.addEntry(new FilterEntry("dungeonExplosiveShot", "Explosive Shot", "Filter 'Your Explosive Shot hit X enemies for X damage.' messages", "^Your Explosive Shot hit \\d+ (?:enemy|enemies) for [\\d,.]+ damage\\.$"));
        root.addSubCategory(classSpecific);

        FilterCategory abilities = new FilterCategory("Abilities", "Ability related messages", "The Catacombs");
        abilities.addEntry(new FilterEntry("dungeonAbilityReady", "Ability Ready", "Filter 'ability is ready to use' messages", "^(?:.+ is ready to use! Press DROP to activate it!|.+ is now available!)$"));
        abilities.addEntry(new FilterEntry("dungeonAbilityUsed", "Ability Used", "Filter 'Used [ability]' messages", "^Used .+!$"));
        abilities.addEntry(new FilterEntry("dungeonAbilityCooldown", "Ability Cooldown", "Filter 'Your ability is currently on cooldown' messages", "^Your (Ultimate|Regular)(?: Ability)? is currently on cooldown for \\d+ more seconds\\.$"));
        root.addSubCategory(abilities);

        FilterCategory loot = new FilterCategory("Loot", "Loot related messages", "The Catacombs");
        loot.addEntry(new FilterEntry("dungeonLoot", "Loot Drops", "Filter '[player] has obtained [item]' messages", "^.+ has obtained .+!$"));
        loot.addEntry(new FilterEntry("dungeonRareDrop", "Rare Drop", "Filter rare drop messages in dungeons", "^RARE DROP! .*$"));
        loot.addEntry(new FilterEntry("dungeonJournalFound", "Journal Found", "Filter 'You found a journal named' messages", "^You found a journal named .*!$"));
        loot.addEntry(new FilterEntry("dungeonFairyKilled", "Fairy Killed", "Filter fairy dialogue and Revive Stone messages", "^.+ the Fairy: You killed me! Take this Revive Stone so that my death is not in vain!$"));
        loot.addEntry(new FilterEntry("dungeonInventoryFull", "Inventory Full", "Filter 'not enough space in your inventory' messages", "^You don't have enough space in your inventory to pick up this item!$"));
        loot.addEntry(new FilterEntry("dungeonChestLocked", "Chest Locked Or Searched", "Filter 'That chest is locked!' and 'This chest has already been searched!' messages", "^(?:That chest is locked!|This chest has already been searched!)$"));
        root.addSubCategory(loot);

        FilterCategory buffsOrbs = new FilterCategory("Buffs & Orbs", "Blessing, buff and orb messages", "The Catacombs");
        buffsOrbs.addEntry(new FilterEntry("dungeonBuffPickUp", "Buff Pick Up", "Filter 'A Blessing of [type] was picked up' messages", "^A Blessing of .* was picked up!$"));
        buffsOrbs.addEntry(new FilterEntry("dungeonBuff", "Buff Announcement", "Filter 'DUNGEON BUFF!' messages", "^DUNGEON BUFF! .*$"));
        buffsOrbs.addEntry(new FilterEntry("dungeonBuffPerks", "Buff Perks", "Filter buff perk descriptions (e.g., 'Granted you', 'Also granted you')", "^(Granted you|Also granted you) .*$"));
        buffsOrbs.addEntry(new FilterEntry("dungeonClaimOrb", "Claim Orb", "Filter 'You claimed Dungeon Orb!' messages", "^You claimed Dungeon Orb!$"));
        buffsOrbs.addEntry(new FilterEntry("dungeonPickedUpOrb", "Orb Pickup", "Filter orb pickup messages", "^(.* picked up your .* Orb!|(?:◕ )?You picked up a .* Orb .*)$"));
        root.addSubCategory(buffsOrbs);

        FilterCategory doors = new FilterCategory("Doors", "Door related messages", "The Catacombs");
        doors.addEntry(new FilterEntry("dungeonDoorRightClick", "Right Click Door", "Filter 'RIGHT CLICK on door to open it' messages", "^RIGHT CLICK on (the|a) (BLOOD|WITHER) (DOOR|door) to open it\\. This key can only be used to open 1 door!$"));
        doors.addEntry(new FilterEntry("dungeonDoorNoKey", "No Key", "Filter 'You do not have the key for this door' messages", "^You do not have the key for this door!$"));
        doors.addEntry(new FilterEntry("dungeonDoorShiver", "Shiver", "Filter 'A shiver runs down your spine...' messages", "^A shiver runs down your spine\\.{3}$"));
        doors.addEntry(new FilterEntry("dungeonDoorWitherOpened", "Wither Door Opened", "Filter '[player] opened a WITHER door' messages", "^.* opened a WITHER door!$"));
        doors.addEntry(new FilterEntry("dungeonDoorBloodOpened", "Blood Door Opened", "Filter 'The BLOOD DOOR has been opened' messages", "^The BLOOD DOOR has been opened!$"));
        doors.addEntry(new FilterEntry("dungeonWitherKeyPickedUp", "Wither Key Picked Up", "Filter 'A Wither Key was picked up!' messages", "^A Wither Key was picked up!$"));
        doors.addEntry(new FilterEntry("dungeonBloodKeyPickedUp", "Blood Key Picked Up", "Filter 'A Blood Key was picked up!' messages", "^A Blood Key was picked up!$"));
        root.addSubCategory(doors);

        FilterCategory npcs = new FilterCategory("NPCs", "NPC dialogue", "The Catacombs");
        npcs.addEntry(new FilterEntry("dungeonMort", "Mort", "Filter '[NPC] Mort:' dialogue", "^\\[NPC] Mort: .*$"));
        npcs.addEntry(new FilterEntry("dungeonOruo", "Oruo", "Filter '[STATUE] Oruo the Omniscient:' dialogue", "^\\[STATUE] Oruo the Omniscient: .*$"));
        npcs.addEntry(new FilterEntry("dungeonSkull", "Wither Skull", "Filter '[SKULL] Wither Skull:' messages", "^\\[SKULL] Wither Skull: .*$"));
        npcs.addEntry(new FilterEntry("dungeonThreeWeirdos", "Three Weirdos", "Filter the 3 weirdos' messages", "^\\[NPC] (Ardis|Baxter|Benson|Carver|Elmo|Eveleth|Hope|Hugo|Lino|Luverne|Madelia|Marshall|Melrose|Montgomery|Morris|Ramsey|Rose|Victoria|Virginia|Willmar|Winona): .*$"));
        root.addSubCategory(npcs);

        FilterCategory bosses = new FilterCategory("Bosses", "Boss dialogue", "The Catacombs");
        bosses.addEntry(new FilterEntry("dungeonBossWatcher", "The Watcher", "Filter '[BOSS] The Watcher:' dialogue", "^\\[BOSS] The Watcher: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossBonzo", "Bonzo", "Filter '[BOSS] Bonzo:' dialogue", "^\\[BOSS] Bonzo: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossScarf", "Scarf", "Filter '[BOSS] Scarf:' dialogue", "^\\[BOSS] Scarf: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossProfessor", "The Professor", "Filter '[BOSS] The Professor:' dialogue", "^\\[BOSS] The Professor: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossThorn", "Thorn", "Filter '[BOSS] Thorn:' dialogue", "^\\[BOSS] Thorn: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossThornCrowd", "Thorn Crowd", "Filter 'Crowd:' dialogue in Thorn's arena", "^CROWD: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossLivid", "Livid", "Filter '[BOSS] Livid:' dialogue", "^\\[BOSS] .*Livid: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossLividEndermen", "Livid Endermen", "Filter Livid Enderman messages", "^\\[BOSS] .* Enderman: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossSadan", "Sadan", "Filter '[BOSS] Sadan:' dialogue", "^\\[BOSS] Sadan: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossMaxor", "Maxor", "Filter '[BOSS] Maxor:' dialogue", "^\\[BOSS] Maxor: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossStorm", "Storm", "Filter '[BOSS] Storm:' dialogue", "^\\[BOSS] Storm: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossGoldor", "Goldor", "Filter '[BOSS] Goldor:' dialogue", "^\\[BOSS] Goldor: .*$"));
        bosses.addEntry(new FilterEntry("dungeonBossNecron", "Necron", "Filter '[BOSS] Necron:' dialogue", "^\\[BOSS] Necron: .*$"));
        root.addSubCategory(bosses);

        FilterCategory mobAttacks = new FilterCategory("Mob Attacks", "Mob attack messages", "The Catacombs");
        mobAttacks.addEntry(new FilterEntry("dungeonLaserGuardian", "Laser Guardian", "Filter 'The Laser Guardian is charging up their Focus Beam!' messages", "^⚠ The Laser Guardian is charging up their Focus Beam! ⚠$"));
        mobAttacks.addEntry(new FilterEntry("dungeonChaosGuardian", "Chaos Guardian", "Filter 'The Chaos Guardian is preparing to use Discharge!' messages", "^⚡ WARNING! The Chaos Guardian is preparing to use Discharge! Move away! ⚡$"));
        mobAttacks.addEntry(new FilterEntry("dungeonDamage", "Damage Taken", "Filter every message indicating you took damage", ".* (hit|hitting|struck) you for .* damage.*"));
        mobAttacks.addEntry(new FilterEntry("dungeonMuteSilenced", "Mute Silenced", "Filter 'Mute silenced you!' messages", "^Mute silenced you!$"));
        mobAttacks.addEntry(new FilterEntry("dungeonFrozenAdventurer", "Frozen Adventurer", "Filter 'The Frozen Adventurer used Ice Spray on you!' messages", "^The Frozen Adventurer used Ice Spray on you!$"));
        root.addSubCategory(mobAttacks);

        FilterCategory essence = new FilterCategory("Essence", "Essence related messages", "The Catacombs");
        essence.addEntry(new FilterEntry("dungeonWitherEssence", "Wither Essence", "Filter '[player] found a Wither Essence' messages", "^.* found a Wither Essence! Everyone gains an extra essence!$"));
        essence.addEntry(new FilterEntry("dungeonChestEssence", "Chest Essence", "Filter 'ESSENCE! [player] found x[x] [type] Essence' messages", "^ESSENCE! .* found x\\d+ .* Essence!$"));
        essence.addEntry(new FilterEntry("dungeonUnlockEssence", "Unlock Essence", "Filter '[player] unlocked [type] essence x[x]' messages", "^.* unlocked .* Essence x\\d!$"));
        root.addSubCategory(essence);

        FilterCategory revives = new FilterCategory("Revives", "Revive related messages", "The Catacombs");
        revives.addEntry(new FilterEntry("playerWasRevived", "Player Revived", "Filter '[player] was revived!' messages", "^.* was revived(?: by \\w{3,16})?!$"));
        revives.addEntry(new FilterEntry("playerRevivingPlayer", "Player Reviving Player", "Filter '[player] is reviving [player]!' messages", ".* is reviving .*!"));
        revives.addEntry(new FilterEntry("revivedByWatcher", "Revived By Watcher", "Filter '[player] was revived by The Watcher!' messages", ".* was revived by The Watcher!"));
        revives.addEntry(new FilterEntry("dungeonReviveSelf", "Revive Stone", "Filter 'Your Revive Stone revived you and broke!' messages", "^Your Revive Stone revived you and broke!$"));
        revives.addEntry(new FilterEntry("dungeonNoPlayerRevive", "No Revivable Player", "Filter 'There are no players available to revive' messages", "^There are no players available to revive right now!$"));
        root.addSubCategory(revives);

        FilterCategory readyTimers = new FilterCategory("Ready & Timers", "Ready up and instance timer messages", "The Catacombs");
        readyTimers.addEntry(new FilterEntry("dungeonReadyUp", "Ready Up", "Filter '[player] is now/no longer ready' messages", "^.+ is (now|no longer) ready!$"));
        readyTimers.addEntry(new FilterEntry("dungeonAutoReadyToggle", "Auto Ready Toggle", "Filter 'You will now/no longer auto ready up' messages", "^You will (now|no longer) auto ready up when joining The Catacombs!$"));
        readyTimers.addEntry(new FilterEntry("dungeonAutoReadyNotice", "Auto Ready Notice", "Filter '/togglereadyup' instruction messages", "^Use '/togglereadyup' when the instance has started or the toggle in the queue menu to change this option whenever\\.$"));
        readyTimers.addEntry(new FilterEntry("dungeonStarTimer", "Start Timer", "Filter 'Starting in X seconds' messages", "^Starting in \\d+ seconds?\\.$"));
        readyTimers.addEntry(new FilterEntry("dungeonInstanceClose", "Instance Close Warning", "Filter 'Warning! This instance will close in x seconds' messages", "^Warning! (?:The|This) instance will close in (\\d+)\\s*(?:s|seconds).*$"));
        root.addSubCategory(readyTimers);

        FilterCategory restrictions = new FilterCategory("Restrictions", "Room restriction messages", "The Catacombs");
        restrictions.addEntry(new FilterEntry("dungeonCantDig", "Can't Dig", "Filter 'A mystical force prevents you digging' messages", "^A mystical force prevents you (?:from )?digging (there|in this room|that block)!$"));
        restrictions.addEntry(new FilterEntry("dungeonCantUseAbility", "Can't Use Ability", "Filter 'You cannot use abilities in this room' messages", "^You cannot use abilities in this room!$"));
        restrictions.addEntry(new FilterEntry("dungeonCantDo", "Can't Do", "Filter 'You cannot do that in this room' messages", "^You cannot do that in this room!$"));
        restrictions.addEntry(new FilterEntry("dungeonNotEnoughCharges", "Not Enough Charges", "Filter dungeon breaker out of charges messages", "^You don't have enough charges to break this block right now!$"));
        root.addSubCategory(restrictions);

        FilterCategory puzzlesLevers = new FilterCategory("Puzzles & Levers", "Puzzle and lever messages", "The Catacombs");
        puzzlesLevers.addEntry(new FilterEntry("dungeonPuzzleSolved", "Puzzle Solved", "Filter 'PUZZLE SOLVED!' messages", "^PUZZLE SOLVED! .+$"));
        puzzlesLevers.addEntry(new FilterEntry("dungeonPuzzleFailed", "Puzzle Failed", "Filter 'PUZZLE FAIL!' messages", "^PUZZLE FAIL! .+$"));
        puzzlesLevers.addEntry(new FilterEntry("dungeonLeverTrigger", "Lever Trigger", "Filter 'You hear the sound of something opening...' messages", "^You hear the sound of something opening\\.{3}$"));
        puzzlesLevers.addEntry(new FilterEntry("dungeonLeverUsed", "Lever Used", "Filter 'This lever has already been used' messages", "^This lever has already been used\\.$"));
        puzzlesLevers.addEntry(new FilterEntry("dungeonRedstoneKey", "Redstone Key", "Filter 'You found a Secret Redstone Key!' and 'You hear something open...' messages", "^(?:You found a Secret Redstone Key!|You hear something open\\.{3})$"));
        root.addSubCategory(puzzlesLevers);

        FilterCategory dungeonItems = new FilterCategory("Dungeon Items", "Leap, Jerry, Decoy and trap messages", "The Catacombs");
        dungeonItems.addEntry(new FilterEntry("dungeonLeaped", "Leap", "Filter 'You have teleported to [player]!' messages", "^You have teleported to .*!$"));
        dungeonItems.addEntry(new FilterEntry("dungeonCantLeap", "Can't Leap Yet", "Filter 'The dungeon hasn't started yet!' messages when leaping", "^The dungeon hasn't started yet!$"));
        dungeonItems.addEntry(new FilterEntry("dungeonUseJerry", "Jerry Deployed", "Filter 'Jerry deployed!' messages", "^Jerry deployed!$"));
        dungeonItems.addEntry(new FilterEntry("dungeonUseDecoy", "Decoy Deployed", "Filter 'Decoy deployed!' messages", "^Decoy deployed!$"));
        dungeonItems.addEntry(new FilterEntry("dungeonUseTrap", "Trap Placed", "Filter 'You placed a trap!' messages", "^You placed a trap!$"));
        root.addSubCategory(dungeonItems);

        return root;
    }

    private static FilterCategory buildCrimsonIsle() {
        FilterCategory root = new FilterCategory("Crimson Isle", "Crimson Isle messages");

        FilterCategory general = new FilterCategory("General", "General Crimson Isle messages");
        general.addEntry(new FilterEntry("townBoard", "New Town Board Quests", "Filter 'The Town Board has new quests available!' messages", "^The Town Board has new quests available!$"));
        general.addEntry(new FilterEntry("vanquisherSpawning", "Vanquisher Spawn", "Filter 'A Vanquisher is spawning nearby!' messages", "^A Vanquisher is spawning nearby!$"));
        general.addEntry(new FilterEntry("minibossSpawn", "Miniboss Spawn", "Filter 'BEWARE - [boss] is spawning' messages", "^BEWARE - .* [Ii]s [Ss]pawning\\.?$"));
        general.addEntry(new FilterEntry("blazeFire", "Blaze Fire", "Filter 'The nearby blaze died and set you on fire for X damage!' messages", "^The nearby blaze died and set you on fire for [\\d,.]+ damage!$"));
        root.addSubCategory(general);

        FilterCategory bladesoul = new FilterCategory("Bladesoul", "Bladesoul messages");
        bladesoul.addEntry(new FilterEntry("bladesoulSkull", "Bladesoul Wither Skull", "Filter 'The Wither Skull hit you for x damage.' messages", "^The Wither Skull hit you for .* damage.$"));
        bladesoul.addEntry(new FilterEntry("bladesoulPlume", "Bladesoul Plume", "Filter 'The Plume damaged you for 10,000 damage.' messages", "^The Plume damaged you for [\\d,.]+ damage\\.$"));
        root.addSubCategory(bladesoul);

        FilterCategory mageOutlaw = new FilterCategory("Mage Outlaw", "Mage Outlaw messages");
        mageOutlaw.addEntry(new FilterEntry("mageShield", "Mage Shield", "Filter 'The Mage's shield reflected x damage back to you!' messages", "^The Mage's shield reflected .* damage back to you!$"));
        mageOutlaw.addEntry(new FilterEntry("mageTeleport", "Mage Teleport", "Filter 'You were teleported back by the boss!' messages", "^You were teleported back by the boss!$"));
        root.addSubCategory(mageOutlaw);

        FilterCategory barbarianDukeX = new FilterCategory("Barbarian Duke X", "Barbarian Duke X messages");
        barbarianDukeX.addEntry(new FilterEntry("dukeFist", "Duke Fist", "Filter 'The Duke's Flaming Fist hit you for x damage!' messages", "^The Duke's Flaming Fist hit you for .* damage!$"));
        barbarianDukeX.addEntry(new FilterEntry("dukeLeap", "Duke Leap", "Filter 'Barbarian Duke's Leap damaged and stunned you for x damage.' messages", "^Barbarian Duke's Leap damaged and stunned you for .* damage.$"));
        root.addSubCategory(barbarianDukeX);

        FilterCategory magmaBoss = new FilterCategory("Magma Boss", "Magma Boss messages");
        magmaBoss.addEntry(new FilterEntry("magmaBossAnger", "Magma Boss Angers", "Filter 'The Magma Boss angers! (+x% Damage)' messages", "^The Magma Boss angers! \\(\\+\\d+% Damage\\)$"));
        magmaBoss.addEntry(new FilterEntry("additionalGlares", "Addition Glares", "Filter 'WARNING: 5 additional Magma Glares have spawned targeting you!' messages", "^WARNING: \\d+ additional Magma Glares have spawned targeting you!$"));
        root.addSubCategory(magmaBoss);

        FilterCategory ashfang = new FilterCategory("Ashfang", "Ashfang messages");
        ashfang.addEntry(new FilterEntry("scorchedBarrierNullified", "Scorched Barrier Nullified", "Filter 'Your attack was nullified by the Scorched Barrier!' messages", "^Your attack was nullified by the Scorched Barrier!$"));
        ashfang.addEntry(new FilterEntry("scorchedBarrierDmg", "Scorched Barrier Damage", "Filter 'Ashfang's Scorched Barrier hit you for x damage!' messages", "^Ashfang's Scorched Barrier hit you for .+ damage!$"));
        ashfang.addEntry(new FilterEntry("followerWrongDamageType", "Follower Wrong Damage Type", "Filter 'Ashfang Follower can only be damaged by x.' messages", "^Ashfang (?:Follower|Underling) can only be damaged by .*.$"));
        ashfang.addEntry(new FilterEntry("cryogenicBlast", "Cryogenic Blast", "Filter 'Ashfang Follower's Cryogenic Blast hit you for x damage!' messages", "^Ashfang Follower's Cryogenic Blast hit you for .* damage!$"));
        ashfang.addEntry(new FilterEntry("noxiousAshCloud", "Noxious Ash Cloud", "Filter 'Noxious Ash Cloud hit you for x damage!' messages", "^Noxious Ash Cloud hit you for .* damage!$"));
        ashfang.addEntry(new FilterEntry("tooCold", "Too Cold", "Filter 'You are too cold to use abilities!' messages", "^You are too cold to use abilities!$"));
        ashfang.addEntry(new FilterEntry("blazingSoul", "Blazing Soul", "Filter 'CRITICAL HIT The Blazing Soul dealt 2,000,000 damage to Ashfang!' messages", "^CRITICAL HIT The Blazing Soul dealt 2,000,000 damage to Ashfang!$"));
        ashfang.addEntry(new FilterEntry("attackNulliFied", "Attack From Outside The Flame Domain", "Filter 'You attacked from outside the Flame Domain! Your attack was nullified!' messages", "^You attacked from outside the Flame Domain! Your attack was nullified!$"));
        root.addSubCategory(ashfang);

        FilterCategory kuudra = new FilterCategory("Kuudra", "Kuudra messages");
        kuudra.addEntry(new FilterEntry("kuudraMounted", "Mounted", "Filter '[player] mounted a Cannon/the Ballista!' messages", "^(?:\\w{3,16} mounted (?:a Cannon|the Ballista)!|RIGHT-CLICK to shoot\\. Move cursor to aim\\.)$"));
        kuudra.addEntry(new FilterEntry("kuudraSupplies", "Supplies", "Filter messages about picking up and recovering Elle's supplies", "^(?:(?:\\[[^]]+] )?\\w{3,16} recovered one of Elle's supplies! \\(\\d/6\\)|(?:\\[[^]]+] )?\\w{3,16} dropped Elle's supplies back into the lava! Oops!|You retrieved some of Elle's supplies from the Lava!|You are already currently picking up some supplies!|The supplies can't move any further in your direction!|The Supply Chest is too heavy to use abilities while carrying it!|You moved and the Chest slipped out of your hands!)$"));
        kuudra.addEntry(new FilterEntry("kuudraFuelCells", "Fuel Cells", "Filter messages about picking up Fuel Cells and charging the Ballista", "^(?:(?:\\[[^]]+] )?\\w{3,16} recovered a Fuel Cell and charged the Ballista! \\(\\d+%\\)|You retrieved a Ballista Fuel Cell from the Lava!|You are already currently picking up a Fuel Cell!|The Fuel Cell is too heavy to use abilities while carrying it!|The Ballista is not yet fully charged! .+)$"));
        kuudra.addEntry(new FilterEntry("kuudraPerks", "Perks Purchased", "Filter 'You purchased [perk]!' and other perk shop messages", "^(?:You purchased (?:Ballista Mechanic|Steady Hands) [IVX]+!|You do not have enough tokens to upgrade this perk!|You have no use for this perk yet!|Cannot open the shop after the fight has ended!)$"));
        kuudra.addEntry(new FilterEntry("kuudraFight", "Fight Messages", "Filter messages about blazes, the Energized Chunk and the Fresh Tools perk", "^(?:The blaze is unaffected by your attacks\\.|The Wandering Blazes hit you \\d+ times?, its strength increases!|The Energized Chunk releases a disorientating blow to Kuudra as it is destroyed! .+|Your Fresh Tools Perk bonus doubles your building speed for the next \\d+ seconds!)$"));
        root.addSubCategory(kuudra);

        return root;
    }

    private static FilterCategory buildFishing() {
        FilterCategory root = new FilterCategory("Fishing", "Fishing related messages");

        FilterCategory catchRarity = new FilterCategory("Catch Rarity", "Catch rarity messages");
        catchRarity.addEntry(new FilterEntry("fishingGoodCatch", "Good Catch", "Filter 'GOOD CATCH!' messages", "^. GOOD CATCH! .*$"));
        catchRarity.addEntry(new FilterEntry("fishingGreatCatch", "Great Catch", "Filter 'GREAT CATCH!' messages", "^. GREAT CATCH! .*$"));
        catchRarity.addEntry(new FilterEntry("fishingOutstandingCatch", "Outstanding Catch", "Filter 'OUTSTANDING CATCH!' messages", "^. OUTSTANDING CATCH! .*$"));
        root.addSubCategory(catchRarity);

        FilterCategory chumBucket = new FilterCategory("Chum Bucket", "Chum Bucket messages");
        chumBucket.addEntry(new FilterEntry("chumBucket", "Chum Bucket", "Filter the messages shown when clicking a Chum Bucket", "^(?:Deposit Chums in this bucket!|Get your own bucket in the .*Glowing Mushroom Cave, in The Farming Islands\\.)$"));
        root.addSubCategory(chumBucket);

        FilterCategory seaCreatures = new FilterCategory("Sea Creatures", "Normal sea creature messages");
        seaCreatures.addEntry(new FilterEntry("fishingSeaArcher", "Sea Archer", "Filter 'You reeled in a Sea Archer' messages", "^You reeled in a Sea Archer\\.$"));
        seaCreatures.addEntry(new FilterEntry("fishingSquid", "Squid", "Filter 'A Squid appeared' messages", "^A Squid appeared\\.$"));
        seaCreatures.addEntry(new FilterEntry("fishingSeaWitchDisrupted", "Sea Witch", "Filter Sea Witch messages", "^It looks like you've disrupted the Sea Witch's brewing session\\. Watch out, she's furious!$"));
        seaCreatures.addEntry(new FilterEntry("fishingRiderOfTheDeep", "Rider of the Deep", "Filter 'The Rider of the Deep has emerged' messages", "^The Rider of the Deep has emerged\\.$"));
        seaCreatures.addEntry(new FilterEntry("fishingSeaGuardian", "Sea Guardian", "Filter 'You stumbled upon a Sea Guardian' messages", "^You stumbled upon a Sea Guardian\\.$"));
        seaCreatures.addEntry(new FilterEntry("fishingDeepSeaProtector", "Deep Sea Protector", "Filter Deep Sea Protector messages", "^You have awoken the Deep Sea Protector, prepare for a battle!$"));
        seaCreatures.addEntry(new FilterEntry("fishingSeaWalker", "Sea Walker", "Filter 'You caught a Sea Walker' messages", "^You caught a Sea Walker\\.$"));
        seaCreatures.addEntry(new FilterEntry("fishingCatfish", "Catfish", "Filter 'Huh? A Catfish!' messages", "^Huh\\? A Catfish!$"));
        seaCreatures.addEntry(new FilterEntry("fishingNightSquid", "Night Squid", "Filter Night Squid messages", "^Pitch Darkness reveals a Night Squid\\.$"));
        seaCreatures.addEntry(new FilterEntry("fishingCarrotKing", "Carrot King", "Filter Carrot King messages", "^Is this even a fish\\? It's the Carrot King!$"));
        seaCreatures.addEntry(new FilterEntry("fishingAgarimoo", "Agarimoo", "Filter Agarimoo messages", "^Your Chumcap Bucket trembles, it's an Agarimoo$"));
        seaCreatures.addEntry(new FilterEntry("fishingSeaLeech", "Sea Leech", "Filter 'Gross! A Sea Leech!' messages", "^Gross! A Sea Leech!$"));
        seaCreatures.addEntry(new FilterEntry("fishingGuardianDefender", "Guardian Defender", "Filter Guardian Defender messages", "^You've discovered a Guardian Defender of the sea$"));
        seaCreatures.addEntry(new FilterEntry("fishingWaterHydra", "Water Hydra", "Filter Water Hydra messages", "^The Water Hydra has come to test your Strength\\.$"));
        root.addSubCategory(seaCreatures);

        FilterCategory oasis = new FilterCategory("Oasis", "Oasis sea creature messages");
        oasis.addEntry(new FilterEntry("fishingOasisRabbit", "Oasis Rabbit", "Filter Oasis Rabbit messages", "^An Oasis Rabbit appears from the water$"));
        oasis.addEntry(new FilterEntry("fishingOasisSheep", "Oasis Sheep", "Filter Oasis Sheep messages", "^An Oasis Sheep appears from the water$"));
        root.addSubCategory(oasis);

        FilterCategory crystalHollows = new FilterCategory("Crystal Hollows", "Crystal Hollows sea creature messages");
        crystalHollows.addEntry(new FilterEntry("fishingWaterWorm", "Water Worm", "Filter Water Worm messages", "^A Water Worm surfaces!$"));
        crystalHollows.addEntry(new FilterEntry("fishingPoisonedWaterWorm", "Poisoned Water Worm", "Filter Poisoned Water Worm messages", "^A Poisoned Water Worm surfaces!$"));
        crystalHollows.addEntry(new FilterEntry("fishingAbyssalMiner", "Abyssal Miner", "Filter Abyssal Miner messages", "^An Abyssal Miner breaks out of the water!$"));
        root.addSubCategory(crystalHollows);

        FilterCategory spooky = new FilterCategory("Spooky", "Spooky sea creature messages");
        spooky.addEntry(new FilterEntry("fishingScarecrow", "Scarecrow", "Filter Scarecrow messages", "^Phew! It's only a scarecrow\\.$"));
        spooky.addEntry(new FilterEntry("fishingNightmare", "Nightmare", "Filter Nightmare messages", "^You hear trotting from beneath the waves, you caught a Nightmare$"));
        spooky.addEntry(new FilterEntry("fishingWerewolf", "Werewolf", "Filter Werewolf messages", "^It must be a full moon, it's a Werewolf!$"));
        spooky.addEntry(new FilterEntry("fishingPhantomFisher", "Phantom Fisher", "Filter Phantom Fisher messages", "^The spirit of a long lost Phantom Fisher has come to haunt you\\.$"));
        spooky.addEntry(new FilterEntry("fishingManifestationOfDeath", "Manifestation of Death", "Filter Manifestation of Death messages", "^This can't be! The manifestation of death himself!$"));
        root.addSubCategory(spooky);

        FilterCategory winter = new FilterCategory("Winter", "Winter sea creature messages");
        winter.addEntry(new FilterEntry("fishingFrozenSteve", "Frozen Steve", "Filter Frozen Steve messages", "^Frozen Steve fell into the pond long ago, never to resurface\\.\\.\\.until now!$"));
        winter.addEntry(new FilterEntry("fishingSnowman", "Snowman", "Filter Snowman messages", "^It's a snowman! He looks harmless\\.$"));
        winter.addEntry(new FilterEntry("fishingGrinch", "Grinch", "Filter Grinch messages", "^The Grinch stole Jerry's Gifts\\.\\.\\.get them back!$"));
        winter.addEntry(new FilterEntry("fishingNutcracker", "Nutcracker", "Filter Nutcracker messages", "^You found a forgotten Nutcracker laying beneath the ice\\.$"));
        winter.addEntry(new FilterEntry("fishingUnknownCreature", "Unknown Creature", "Filter Unknown Creature messages", "^What is this creature!\\?$"));
        winter.addEntry(new FilterEntry("fishingReindrake", "Reindrake", "Filter Reindrake messages", "^A Reindrake forms from the depths$"));
        winter.addEntry(new FilterEntry("fishingReindrakeSummoned", "Reindrake Summoned", "Filter 'WOAH! [player] summoned a Reindrake from the depths!' messages", "^WOAH! (?:\\[[^]]+] )?\\w+ summoned (?:a Reindrake|\\w+ Reindrakes) from the depths!$"));
        winter.addEntry(new FilterEntry("fishingReindrakeSlain", "Reindrake Slain", "Filter 'DEFEATED! A Reindrake was slain' messages", "^DEFEATED! A Reindrake was slain and dropped all its loot!$"));
        root.addSubCategory(winter);

        FilterCategory fishingFestivalSharks = new FilterCategory("Fishing Festival Sharks", "Fishing Festival shark messages");
        fishingFestivalSharks.addEntry(new FilterEntry("fishingNurseShark", "Nurse Shark", "Filter Nurse Shark messages", "^A tiny fin emerges from the water, you've caught a Nurse Shark\\.\\.\\.$"));
        fishingFestivalSharks.addEntry(new FilterEntry("fishingBlueShark", "Blue Shark", "Filter Blue Shark messages", "^You spot a fin as blue as the water it came from, it's a Blue Shark\\.$"));
        fishingFestivalSharks.addEntry(new FilterEntry("fishingTigerShark", "Tiger Shark", "Filter Tiger Shark messages", "^A striped beast bounds from the depths, the wild Tiger Shark!$"));
        fishingFestivalSharks.addEntry(new FilterEntry("fishingGreatWhiteShark", "Great White Shark", "Filter Great White Shark messages", "^Hide no longer, a Great White Shark has tracked your scent and thirsts for your blood!$"));
        root.addSubCategory(fishingFestivalSharks);

        FilterCategory backwaterBayou = new FilterCategory("Backwater Bayou", "Backwater Bayou sea creature messages");
        backwaterBayou.addEntry(new FilterEntry("fishingTrashGobbler", "Trash Gobbler", "Filter Trash Gobbler messages", "^The Trash Gobbler is hungry for you!$"));
        backwaterBayou.addEntry(new FilterEntry("fishingDumpsterDiver", "Dumpster Diver", "Filter Dumpster Diver messages", "^A Dumpster Diver has emerged from the swamp!$"));
        backwaterBayou.addEntry(new FilterEntry("fishingBanshee", "Banshee", "Filter Banshee messages", "^The desolate wail of a Banshee breaks the silence\\.$"));
        backwaterBayou.addEntry(new FilterEntry("fishingBayouSludge", "Bayou Sludge", "Filter Bayou Sludge messages", "^A swampy mass of slime emerges, the Bayou Sludge!$"));
        backwaterBayou.addEntry(new FilterEntry("fishingAlligator", "Alligator", "Filter Alligator messages", "^A long snout breaks the surface of the water\\. It's an Alligator!$"));
        backwaterBayou.addEntry(new FilterEntry("fishingTitanoboa", "Titanoboa", "Filter Titanoboa messages", "^A massive Titanoboa surfaces\\. It's body stretches as far as the eye can see\\.$"));
        root.addSubCategory(backwaterBayou);

        FilterCategory galatea = new FilterCategory("Galatea", "Galatea sea creature messages");
        galatea.addEntry(new FilterEntry("fishingBogged", "Bogged", "Filter Bogged messages", "^You've hooked a Bogged!$"));
        galatea.addEntry(new FilterEntry("fishingWetwing", "Wetwing", "Filter Wetwing messages", "^Look! A Wetwing emerges!$"));
        galatea.addEntry(new FilterEntry("fishingTadgang", "Tadgang", "Filter Tadgang messages", "^A gang of Liltads! \\(Tadgang\\)$"));
        galatea.addEntry(new FilterEntry("fishingEnt", "Ent", "Filter Ent messages", "^You've hooked an Ent, as ancient as the forest itself\\.$"));
        galatea.addEntry(new FilterEntry("fishingLochEmperor", "Loch Emperor", "Filter Loch Emperor messages", "^The Loch Emperor arises from the depths\\.$"));
        root.addSubCategory(galatea);

        return root;
    }

    private static FilterCategory buildHunting() {
        FilterCategory root = new FilterCategory("Hunting", "Hunting related messages");

        FilterCategory general = new FilterCategory("General", "General hunting messages");
        general.addEntry(new FilterEntry("huntingCharm", "Charm", "Filter 'CHARM! You charmed the [mob] and received X Shards!' messages", "^CHARM!? You charmed .+ and (?:captured its Shard\\.|received \\d+ .*Shards?!)$"));
        general.addEntry(new FilterEntry("huntingSyphon", "Syphon", "Filter 'You used Syphon on [X] Shards!' messages", "^You used Syphon on (?:\\d+ Shards|.+ Shard)!$"));
        general.addEntry(new FilterEntry("huntingNoShardToSyphon", "No Shard To Syphon", "Filter 'You don't have any Shards to Syphon!' messages", "^You don't have any Shards to Syphon!$"));
        general.addEntry(new FilterEntry("huntingSyphonMaxed", "Syphon Max Level", "Filter 'You cannot use Syphon on a MAX LEVEL Attribute!' messages", "^You cannot use Syphon on a MAX LEVEL Attribute!$"));
        general.addEntry(new FilterEntry("huntingAttributeLevel", "Attribute Level", "Filter attribute level up messages", "^\\+\\d+ .* Attribute \\(Level \\d+\\) (?:- \\d+ more to upgrade!|MAXED)$"));
        root.addSubCategory(general);

        FilterCategory salts = new FilterCategory("Salts", "Salt messages");
        salts.addEntry(new FilterEntry("huntingSalt", "Salt", "Filter 'SALT:' messages", "^SALT: .+$"));
        salts.addEntry(new FilterEntry("huntingDavid", "David", "Filter 'DAVID:' messages", "^DAVID: .+$"));
        root.addSubCategory(salts);

        return root;
    }

    private static FilterCategory buildMining() {
        FilterCategory root = new FilterCategory("Mining", "Mining related messages");

        FilterCategory general = new FilterCategory("General", "General mining messages");
        general.addEntry(new FilterEntry("breakingPowerWarning", "Breaking Power Warning", "Filter 'You need a tool with a Breaking Power of [x] to mine [block]!' messages", "^You need a tool with a .*Breaking Power of \\d+ to mine .*! Speak to Fragilis by the entrance to the Crystal Hollows to learn more!$"));
        general.addEntry(new FilterEntry("drillFuel", "Drill Fuel", "Filter 'Your [drill] has X% fuel remaining!' messages", "^Your .+ has \\d+% fuel remaining!$"));
        general.addEntry(new FilterEntry("magicalForce", "Protected Area", "Filter 'A magical force surrounding this area prevents you from breaking blocks!' messages", "^A magical force surrounding this area prevents you from breaking blocks!$"));
        general.addEntry(new FilterEntry("mineshaftMayhem", "Mineshaft Mayhem", "Filter 'MAYHEM!' messages from the Mineshaft Mayhem perk", "^MAYHEM! .+ from your Mineshaft Mayhem perk!$"));
        root.addSubCategory(general);

        FilterCategory pickaxeAbilities = new FilterCategory("Pickaxe Abilities", "Pickaxe ability messages");
        pickaxeAbilities.addEntry(new FilterEntry("pickaxeAbilityUsed", "Ability Used", "Filter 'You used your [ability] Pickaxe Ability!' messages", "^You used your .+ Pickaxe Ability!$"));
        pickaxeAbilities.addEntry(new FilterEntry("pickaxeAbilityExpired", "Ability Expired", "Filter 'Your [ability] has expired!' messages", "^Your (?:Mining Speed Boost|Pickob[ou]lus|Tunnel Vision|Maniac Miner|Gemstone Infusion|Sheer Force) has expired!$"));
        pickaxeAbilities.addEntry(new FilterEntry("pickaxeAbilityAvailable", "Ability Available", "Filter '[ability] is now available!' messages", "^(?:Mining Speed Boost|Pickob[ou]lus|Tunnel Vision|Maniac Miner|Gemstone Infusion|Sheer Force) is now available!$"));
        pickaxeAbilities.addEntry(new FilterEntry("pickaxeAbilityCooldown", "Ability Cooldown", "Filter 'Your Pickaxe ability is on cooldown for Xs.' messages", "^Your Pickaxe ability is on cooldown for \\d+s\\.$"));
        pickaxeAbilities.addEntry(new FilterEntry("pickobulusBlocks", "Pickobulus Blocks", "Filter 'Your Pickobulus destroyed X blocks!' messages", "^Your Pickob[ou]lus (?:destroyed [\\d,]+ blocks?|didn't destroy any blocks)!$"));
        root.addSubCategory(pickaxeAbilities);

        FilterCategory dwarvenMines = new FilterCategory("Dwarven Mines", "Dwarven Mines related messages");
        dwarvenMines.addEntry(new FilterEntry("goblinSpawn", "Goblin Spawn", "Filter 'A Golden/Diamond Goblin has spawned!' messages", "^(?:A (?:Golden|Diamond) Goblin has spawned!|(?:Golden|Diamond) Goblins will de-spawn after \\d+ seconds\\.)$"));
        dwarvenMines.addEntry(new FilterEntry("goblinCoins", "Goblin Coins", "Filter 'The Goblin was carrying a bag of coins! +x Coins!' messages", "^The Goblin was carrying a bag of coins! \\+.* Coins!$"));
        dwarvenMines.addEntry(new FilterEntry("commissionComplete", "Commission Complete", "Filter '[commission] Commission Complete!' messages", "^.+ Commission Complete! Visit the King to claim your rewards!$"));
        dwarvenMines.addEntry(new FilterEntry("mithrilGourmand", "Mithril Gourmand", "Filter the whole 'MITHRIL GOURMAND STARTED!' message", "^(?:MITHRIL GOURMAND STARTED!|Mining Event|Don Expresso wants some Tasty Mithril from the .*Goblin|Burrows\\. Bring [\\d,]+ Tasty Mithril to him at the .*Dwarven|Village!|Bring \\d+ personally and you'll receive extra rewards\\.|Go to .*Goblin Burrows \\(or talk to Garry\\))$"));
        root.addSubCategory(dwarvenMines);

        FilterCategory crystalHollows = new FilterCategory("Crystal Hollows", "Crystal Hollows related messages");
        crystalHollows.addEntry(new FilterEntry("treasureChest", "Treasure Chest", "Filter 'You uncovered a treasure chest!' messages", "^You uncovered a treasure chest!$"));
        crystalHollows.addEntry(new FilterEntry("chestLooted", "Chest Already Looted", "Filter 'This chest has already been looted.' messages", "^This chest has already been looted.$"));
        crystalHollows.addEntry(new FilterEntry("chestOpening", "Already Opening Loot Chest", "Filter 'You are already opening a loot chest!' messages", "^You are already opening a loot chest!$"));
        crystalHollows.addEntry(new FilterEntry("chestOpened", "Chest Already Opened", "Filter 'You have already opened this chest!' messages", "^You have already opened this chest!$"));
        crystalHollows.addEntry(new FilterEntry("balMessages", "Bal", "Filter '[BOSS] Bal' messages", "^\\[BOSS] Bal: .*$"));
        crystalHollows.addEntry(new FilterEntry("balDmg", "Bal Damage", "Filter bal damage progression messages", "^(Half way there! The boss is starting to become weaker!)|(Nearly there! The boss is shaking, it can't last much longer)|(The boss looks weak and tired and retreats into the lava...)$"));
        crystalHollows.addEntry(new FilterEntry("crystalNotEarned", "Crystal Not Earned", "Filter 'You haven't earned this Crystal! Come back when you have >:-)' messages", "^You haven't earned this Crystal! Come back when you have!? >:-\\)$"));
        crystalHollows.addEntry(new FilterEntry("crystalAlreadyObtained", "Crystal Already Obtained", "Filter 'You have already obtained this Crystal!' messages", "^You have already obtained this Crystal!$"));
        crystalHollows.addEntry(new FilterEntry("betterTogether", "Better Together", "Filter Better Together event messages", "^(?:⚑ The Better Together event starts in \\d+ seconds!(?:\\n\\s*This is a passive event! It's happening everywhere in the Crystal Hollows!)?|This is a passive event! It's happening everywhere in the Crystal Hollows!|You can hear cooperative chattering coming from town\\.{3}|The Better Together festival is active for \\d+ minutes!|BETTER TOGETHER (?:STARTED|ENDED)!|The Better Together festival is underway! While this event is|active, gain \\+.+ Mining Speed and \\+.+ Mining Fortune|for each player in the same zone as you! \\(Max \\d+ players\\))$"));
        crystalHollows.addEntry(new FilterEntry("doublePowder", "2x Powder", "Filter 2x Powder event messages", "^(?:⚑ The 2x Powder event starts in \\d+ seconds!(?:\\n\\s*This is a passive event! It's happening everywhere in the .+!)?|2X POWDER (?:STARTED|ENDED)!|Everybody gets twice as much powder of all types!|Passive Active Event|Powder amount is back to normal, but there will be another|event soon!)$"));
        crystalHollows.addEntry(new FilterEntry("crystalFound", "Crystal Found", "Filter the whole 'CRYSTAL FOUND' message", "^(?:✦ CRYSTAL FOUND \\(\\d/5\\)|(?:Amber|Amethyst|Jade|Sapphire|Topaz) Crystal|Place this Crystal in the Crystal Nucleus and|find all 5 Crystals in the Crystal Hollows to|earn rare loot!)$"));
        crystalHollows.addEntry(new FilterEntry("crystalPlaced", "Crystal Placed", "Filter 'You placed the [type] Crystal!' messages", "^(?:✦ You placed the \\w+ Crystal!|Keep exploring the Crystal Hollows to find the rest!|You have found all of the Crystals! Good stuff!)$"));
        crystalHollows.addEntry(new FilterEntry("magicalForceItems", "Jungle Temple Warnings", "Filter the message shown when entering the Jungle Temple and 'prevents you from using your [item]!' messages", "^(?:You are entering the jungle temple, your speed is reduced and your jump boost will not work!|A magical force surrounding this area prevents you from using your .+!)$"));
        crystalHollows.addEntry(new FilterEntry("goblinGuards", "Goblin Guards", "Filter '[GUARD]' dialogue from the Goblin Queen's Den", "^\\[GUARD] .+: .+$"));
        root.addSubCategory(crystalHollows);

        return root;
    }

    private static FilterCategory buildEvents() {
        FilterCategory root = new FilterCategory("Events", "Event specific messages");

        FilterCategory hoppitysHunt = new FilterCategory("Hoppity's Hunt", "Hoppity's Hunt messages");
        hoppitysHunt.addEntry(new FilterEntry("hoppityHuntBegun", "Hunt Begun", "Filter 'Hoppity's Hunt has begun!' messages", "^Hoppity's Hunt has begun! Help Hoppity find his Chocolate Rabbit Eggs across SkyBlock each day during the Spring!$"));
        hoppitysHunt.addEntry(new FilterEntry("eggAppeared", "Egg Appeared", "Filter 'HOPPITY'S HUNT A [egg type] Egg has appeared!' messages", "HOPPITY'S HUNT A .+ Egg has appeared!$"));
        hoppitysHunt.addEntry(new FilterEntry("hoppityFoundEgg", "Egg Found", "Filter 'HOPPITY'S HUNT You found a [egg type] Egg' messages", "^HOPPITY'S HUNT You found a .+ Egg.*!$"));
        hoppitysHunt.addEntry(new FilterEntry("foundRabbit", "Rabbit Found", "Filter 'HOPPITY'S HUNT You found [rabbit]' messages", "HOPPITY'S HUNT You found .+ (.+)!$"));
        hoppitysHunt.addEntry(new FilterEntry("newRabbit", "New Rabbit", "Filter 'NEW RABBIT!' messages", "^NEW RABBIT! \\+.+ Chocolate and \\+.+x Chocolate per second!$"));
        hoppitysHunt.addEntry(new FilterEntry("duplicateRabbit", "Duplicate Rabbit", "Filter 'DUPLICATE RABBIT!' messages", "DUPLICATE RABBIT! \\+.+ Chocolate$"));
        root.addSubCategory(hoppitysHunt);

        FilterCategory spookyFestival = new FilterCategory("Spooky Festival", "Spooky Festival messages");
        spookyFestival.addEntry(new FilterEntry("spookyFestivalActive", "Festival Active", "Filter 'SPOOKY FESTIVAL The event is active!' messages", "^SPOOKY FESTIVAL The event is active! .+$"));
        spookyFestival.addEntry(new FilterEntry("spookyChest", "Trick or Treat Chest", "Filter 'SPOOKY! A Trick or Treat Chest has appeared!' messages", "^SPOOKY! A Trick or Treat Chest has appeared!$"));
        spookyFestival.addEntry(new FilterEntry("spookyMegaBat", "Mega Bat", "Filter 'MEGA BAT! A Mega Bat has spawned' messages", "^MEGA BAT! A Mega Bat has spawned somewhere on the island! .+$"));
        spookyFestival.addEntry(new FilterEntry("spookyBatFirework", "Bat Firework", "Filter '[player] launched a Bat Firework in [place].' messages", "^.*\\w{3,16} launched a Bat Firework in .+\\. It's dropping candies for everyone!$"));
        root.addSubCategory(spookyFestival);

        FilterCategory travelingZoo = new FilterCategory("Traveling Zoo", "Oringo's Traveling Zoo messages");
        travelingZoo.addEntry(new FilterEntry("travelingZoo", "Traveling Zoo", "Filter every Oringo announcement", "^(?:Oringo has brought his Traveling Zoo shop in town!|Acquire exclusive pets! Visit Oringo at the hub plaza, in front of the Flower House!|The Traveling Zoo is visiting the SkyBlock Hub!|CLICK HERE to shop for exotic pets!|Oringo brought exotic pets for sale at the hub plaza, in front of the Flower House!)$"));
        root.addSubCategory(travelingZoo);

        FilterCategory miningFiesta = new FilterCategory("Mining Fiesta", "Mining Fiesta messages");
        miningFiesta.addEntry(new FilterEntry("miningFiesta", "Mining Fiesta", "Filter 'MINING FIESTA is now underway!' and 'has concluded!' messages", "^MINING FIESTA (?:is now underway!|has concluded!) .+$"));
        root.addSubCategory(miningFiesta);

        FilterCategory fishingFestival = new FilterCategory("Fishing Festival", "Fishing Festival messages");
        fishingFestival.addEntry(new FilterEntry("fishingFestival", "Fishing Festival", "Filter 'FISHING FESTIVAL The festival is now underway!' messages", "^FISHING FESTIVAL The festival is now underway! .+$"));
        root.addSubCategory(fishingFestival);

        FilterCategory harvestFeast = new FilterCategory("Harvest Feast", "Harvest Feast messages");
        harvestFeast.addEntry(new FilterEntry("harvestFeast", "Harvest Feast", "Filter 'HARVEST FEAST! The event has started!' messages", "^HARVEST FEAST! The event has started! .+$"));
        root.addSubCategory(harvestFeast);

        FilterCategory seasonOfJerry = new FilterCategory("Season of Jerry", "Season of Jerry messages");
        seasonOfJerry.addEntry(new FilterEntry("jerryGiftFound", "Gift Found", "Filter 'GIFT! You found a White Gift!' messages", "^GIFT! You found an? .+ Gift! \\(\\d+/\\d+\\)$"));
        root.addSubCategory(seasonOfJerry);

        FilterCategory fireSale = new FilterCategory("Fire Sale", "Fire Sale messages");
        fireSale.addEntry(new FilterEntry("fireSale", "Fire Sale", "Filter the 'FIRE SALE' announcement", "(?s)^A FIRE SALE A\\n.+$"));
        root.addSubCategory(fireSale);

        return root;
    }

    public static List<FilterCategory> getRootCategories() {
        return ROOT_CATEGORIES;
    }

    public static List<FilterEntry> getAllEntries() {
        List<FilterEntry> allEntries = new ArrayList<>();
        collectEntries(ROOT_CATEGORIES, allEntries, null);
        return allEntries;
    }

    private static void collectEntries(List<FilterCategory> categories, List<FilterEntry> collector, String parentLocation) {
        for (FilterCategory category : categories) {
            String effectiveLocation = category.requiredLocation != null ? category.requiredLocation : parentLocation;

            for (FilterEntry entry : category.entries) {
                if (effectiveLocation != null && entry.requiredLocation == null) {
                    collector.add(new FilterEntry(entry.configKey, entry.displayName, entry.tooltip, entry.regex, entry.defaultValue, effectiveLocation));
                } else {
                    collector.add(entry);
                }
            }

            collectEntries(category.subCategories, collector, effectiveLocation);
        }
    }
}

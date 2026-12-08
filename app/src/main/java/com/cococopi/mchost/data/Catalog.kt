package com.cococopi.mchost.data

import com.cococopi.mchost.model.Modpack
import com.cococopi.mchost.model.Plugin

data class Software(val name: String, val tagline: String, val icon: String, val supportsPlugins: Boolean)

object Catalog {

    val software = listOf(
        Software("Paper", "Fast, plugin-friendly and the best default", "📄", true),
        Software("Purpur", "Paper with extra gameplay and performance options", "🟣", true),
        Software("Vanilla", "The original Mojang server, no plugins", "🟩", false),
        Software("Fabric", "Lightweight mod loader for modern mods", "🧵", false),
        Software("Forge", "The classic mod loader for big modpacks", "🔨", false),
        Software("NeoForge", "Modern fork of Forge for new modpacks", "🛠", false),
        Software("Quilt", "Fabric-compatible loader with more features", "🧶", false)
    )

    val versions = listOf(
        "1.21.8", "1.21.7", "1.21.6", "1.21.5", "1.21.4", "1.21.1",
        "1.20.6", "1.20.4", "1.20.1", "1.19.4", "1.18.2", "1.16.5"
    )

    val languages = listOf(
        "English", "Čeština", "Deutsch", "Español", "Français", "Italiano", "Magyar",
        "Bahasa Indonesia", "Bahasa Melayu", "Nederlands", "Polski", "Português",
        "Română", "Svenska", "Türkçe", "Tiếng Việt", "Русский", "Українська",
        "हिन्दी", "ไทย", "日本語", "한국어", "简体中文"
    )

    val pluginCategories = listOf(
        "All", "Server management", "Economy", "Chat & community", "Minigames & fun",
        "Game mechanics", "Teleport & travel", "World & generation", "Libraries & tools",
        "Optimization"
    )

    val plugins = listOf(
        Plugin("essentialsx", "EssentialsX", "Homes, warps, kits, tpa and the commands every server needs.", "Server management", "Modrinth", 41_200_000, true, "2.21.0", "🧰"),
        Plugin("luckperms", "LuckPerms", "Powerful permissions, groups and prefixes with a web editor.", "Server management", "Modrinth", 28_400_000, true, "5.4.145", "🔑"),
        Plugin("vault", "Vault", "The economy and permissions API that plugins hook into.", "Libraries & tools", "Modrinth", 36_900_000, true, "1.7.3", "🏦"),
        Plugin("worldedit", "WorldEdit", "Build and edit huge areas with brushes, schematics and commands.", "World & generation", "Modrinth", 33_100_000, true, "7.3.8", "🪄"),
        Plugin("worldguard", "WorldGuard", "Protect spawn, claim regions and stop griefing.", "Server management", "Modrinth", 21_800_000, true, "7.0.11", "🛡"),
        Plugin("chunky", "Chunky", "Pre-generate your world so players never see lag spikes.", "Optimization", "Modrinth", 12_400_000, true, "1.4.40", "🗺"),
        Plugin("spark", "spark", "Profile the server and find out exactly what is lagging.", "Optimization", "Modrinth", 9_850_000, true, "1.10.109", "⚡"),
        Plugin("clearlag", "ClearLag", "Clears dropped items and entities to keep TPS high.", "Optimization", "Modrinth", 8_200_000, true, "3.2.2", "🧹"),
        Plugin("viaversion", "ViaVersion", "Let players on newer Minecraft versions join your server.", "Libraries & tools", "Modrinth", 17_300_000, true, "5.1.1", "🔀"),
        Plugin("geyser", "Geyser", "Bedrock players join your Java world. McHost configures it for you.", "Server management", "Modrinth", 24_600_000, true, "2.5.1", "📱"),
        Plugin("floodgate", "Floodgate", "Lets Bedrock players join without a Java account.", "Server management", "Modrinth", 15_700_000, true, "2.2.3", "🌉"),
        Plugin("plotsquared", "PlotSquared", "Give every player their own plot in a creative world.", "World & generation", "Modrinth", 6_400_000, true, "7.3.8", "🏗"),
        Plugin("citizens", "Citizens", "Create NPCs for shops, quests and lobbies.", "Game mechanics", "Modrinth", 7_900_000, true, "2.0.35", "🧑‍🌾"),
        Plugin("mythicmobs", "MythicMobs", "Custom bosses, skills and mobs with drops and phases.", "Game mechanics", "Modrinth", 5_100_000, false, "5.7.2", "👹"),
        Plugin("shopguiplus", "ShopGUI+", "A clean GUI shop with buy and sell prices.", "Economy", "Modrinth", 4_300_000, true, "3.12.2", "🛒"),
        Plugin("auctionhouse", "AuctionHouse", "Players list items and trade with each other.", "Economy", "Modrinth", 3_700_000, true, "3.9.1", "💸"),
        Plugin("jobs", "Jobs", "Pay players for mining, farming, fishing and building.", "Economy", "Modrinth", 5_600_000, true, "5.2.2", "⛏"),
        Plugin("quickshop", "QuickShop", "Chest shops that are simple to set up.", "Economy", "Modrinth", 4_900_000, true, "5.2.0", "📦"),
        Plugin("dynmap", "Dynmap", "A live web map of your world, right inside McHost.", "Chat & community", "Modrinth", 11_200_000, true, "3.7.2", "🧭"),
        Plugin("bluemap", "BlueMap", "Beautiful 3D web map with smooth rendering.", "Chat & community", "Modrinth", 3_900_000, true, "5.2", "🌍"),
        Plugin("squaremap", "squaremap", "Lightweight, fast live map for Paper.", "Chat & community", "Modrinth", 2_300_000, true, "1.2.2", "🔲"),
        Plugin("discordsrv", "DiscordSRV", "Bridge chat between Minecraft and Discord.", "Chat & community", "Modrinth", 8_800_000, true, "1.28.0", "💬"),
        Plugin("litebans", "LiteBans", "Punishments, mutes and bans across your network.", "Server management", "Modrinth", 3_100_000, true, "2.13.1", "🔨"),
        Plugin("orebfuscator", "Orebfuscator", "Hide ores from x-ray clients.", "Optimization", "Modrinth", 1_900_000, true, "5.4.4", "🪨"),
        Plugin("traders", "Traders", "Villager trading halls with custom trades.", "Economy", "CurseForge", 640_000, false, "1.4.0", "🧑‍💼"),
        Plugin("torchmaster", "Torchmaster", "Mega torches that stop mobs spawning in a radius.", "Game mechanics", "CurseForge", 1_200_000, false, "21.1.0", "🔥"),
        Plugin("simplevoicechat", "Simple Voice Chat", "Proximity voice chat for your server.", "Chat & community", "Modrinth", 14_500_000, true, "2.5.0", "🎙"),
        Plugin("terraform", "Terraform", "Modern world generation with biomes and structures.", "World & generation", "Modrinth", 2_700_000, false, "6.2.0", "🌲")
    )

    val modpacks = listOf(
        Modpack("better-mc", "Better MC [FABRIC]", "A big kitchen-sink pack with quests, dungeons and adventure.", "CurseForge", "1.21.1", "Fabric", true, 1_240, 8_900_000, "🌿"),
        Modpack("all-of-fabric", "All of Fabric 7", "The complete Fabric modded experience, updated often.", "CurseForge", "1.21.1", "Fabric", true, 980, 6_400_000, "🧵"),
        Modpack("cobblemon", "Cobblemon", "Catch, train and battle Pokémon in Minecraft.", "Modrinth", "1.21.1", "Fabric", true, 860, 12_100_000, "🔴"),
        Modpack("adrenas", "Adrenaline", "Performance pack that makes modded feel like vanilla.", "Modrinth", "1.21.1", "Fabric", true, 310, 2_300_000, "⚡"),
        Modpack("rlcraft", "RLCraft", "Brutal survival with dragons, thirst and realistic combat.", "CurseForge", "1.12.2", "Forge", false, 2_100, 21_400_000, "🐉"),
        Modpack("atm10", "All the Mods 10", "Hundreds of tech, magic and exploration mods.", "CurseForge", "1.21.1", "NeoForge", false, 3_400, 18_700_000, "🧪"),
        Modpack("atm9", "All the Mods 9", "The legendary kitchen-sink pack, still going strong.", "CurseForge", "1.20.1", "Forge", true, 3_100, 31_200_000, "⚗"),
        Modpack("prominence", "Prominence II RPG", "RPG combat, classes and a hand-built world.", "Modrinth", "1.20.1", "Fabric", true, 1_870, 9_800_000, "⚔"),
        Modpack("create-above", "Create: Above and Beyond", "Automation and engineering with Create.", "CurseForge", "1.16.5", "Forge", true, 1_120, 7_600_000, "⚙"),
        Modpack("vault-hunters", "Vault Hunters 3", "Loot vaults, abilities and progression.", "CurseForge", "1.18.2", "Forge", false, 2_600, 5_900_000, "🏛"),
        Modpack("dawncraft", "DawnCraft", "Dark fantasy adventure with bosses and dungeons.", "Modrinth", "1.18.2", "Forge", false, 1_980, 4_100_000, "🌑"),
        Modpack("fabulously-optimized", "Fabulously Optimized", "Vanilla-plus performance and quality-of-life.", "Modrinth", "1.21.8", "Fabric", true, 120, 14_300_000, "🚀"),
        Modpack("skyfactory", "SkyFactory 5", "Start on a tree in the sky and build a factory.", "CurseForge", "1.20.1", "Forge", true, 780, 3_200_000, "☁"),
        Modpack("stoneblock", "StoneBlock 4", "Trapped in stone, automate your way out.", "CurseForge", "1.21.1", "NeoForge", false, 1_450, 2_700_000, "🪨"),
        Modpack("medieval", "Medieval MC", "Kingdoms, dragons and immersive questing.", "CurseForge", "1.20.1", "Forge", true, 1_330, 4_600_000, "🏰"),
        Modpack("chunky", "Chunky", "Pre-generation and performance for any pack.", "Modrinth", "1.21.1", "Fabric", true, 40, 980_000, "🧩")
    )

    val playerNames = listOf(
        "Alex2012", "Mia_builds", "Kuba77", "PixelPanda", "NotchFan", "CreeperKing",
        "DiamondDia", "RedstoneRay", "Enderman_Eve", "SkyBlockSam", "TNT_Tina",
        "GoldGoblin", "EnderPearl", "LavaLlama", "NetherNinja", "ShulkerShell",
        "WardenWes", "AxolotlAmy", "BeeKeeperBen", "GlowSquid"
    )

    val chats = listOf(
        "hi everyone!", "let's build a castle by the lake", "anyone got spare diamonds?",
        "the new update is so good", "where is the stronghold?", "tp me pls",
        "i found a village at spawn", "who wants to go mining?", "this server runs great",
        "i built a farm, come see", "can i get op? jk", "the nether is scary",
        "trade at my shop!", "nice base", "gg", "brb food"
    )

    val advancements = listOf("Stone Age", "Getting an Upgrade", "Acquire Hardware", "Hot Stuff", "Isn't It Iron Pick", "Diamonds!", "We Need to Go Deeper", "Adventure")

    val ads = listOf(
        "Try Premium: unlimited internet play and up to 20 players.",
        "Invite a friend: share your code and play together tonight.",
        "Automatic backups keep your world safe. Check the Backups tab.",
        "Did you know? Bedrock players can join Paper servers with Geyser."
    )
}

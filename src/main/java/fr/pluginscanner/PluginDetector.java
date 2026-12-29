package fr.pluginscanner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Déduit les plugins d'un serveur à partir des noms de ses commandes. Ne dépend pas de Minecraft. */
public final class PluginDetector {
	public enum Confidence { CERTAIN, LIKELY }

	public record DetectedPlugin(String name, Confidence confidence, String evidence) { }

	private record Known(String name, List<String> commands) { }

	/** Espaces de noms du serveur lui-même, pas de plugins. */
	private static final Set<String> SERVER_NAMESPACES = Set.of(
			"minecraft", "bukkit", "spigot", "paper", "purpur", "folia", "pufferfish", "velocity", "bungeecord");

	/** Pour reconnaître un plugin de plus, ajoute une ligne : id en minuscules, nom affiché, commandes typiques. */
	private static final Map<String, Known> KNOWN = Map.ofEntries(
			known("advancedban", "AdvancedBan", "advancedban"),
			known("authme", "AuthMe", "authme"),
			known("betterrtp", "BetterRTP", "betterrtp"),
			known("bluemap", "BlueMap", "bluemap"),
			known("chunky", "Chunky", "chunky"),
			known("citizens", "Citizens", "citizens"),
			known("coreprotect", "CoreProtect", "coreprotect", "co"),
			known("decentholograms", "DecentHolograms", "decentholograms"),
			known("deluxemenus", "DeluxeMenus", "deluxemenus"),
			known("discordsrv", "DiscordSRV", "discordsrv"),
			known("dynmap", "dynmap", "dynmap"),
			known("essentials", "Essentials", "essentials"),
			known("fancyholograms", "FancyHolograms", "fancyholograms"),
			known("fancynpcs", "FancyNpcs", "fancynpcs"),
			known("geyser-spigot", "Geyser", "geyser"),
			known("griefprevention", "GriefPrevention", "abandonclaim", "claimslist"),
			known("itemsadder", "ItemsAdder", "iazip", "iareload"),
			known("jobs", "Jobs", "jobs"),
			known("litebans", "LiteBans", "litebans"),
			known("luckperms", "LuckPerms", "luckperms", "lp"),
			known("mcmmo", "mcMMO", "mcmmo", "mcstats"),
			known("multiverse-core", "Multiverse-Core", "mv", "mvtp"),
			known("mythicmobs", "MythicMobs", "mythicmobs"),
			known("nexo", "Nexo", "nexo"),
			known("oraxen", "Oraxen", "oraxen"),
			known("placeholderapi", "PlaceholderAPI", "placeholderapi", "papi"),
			known("plotsquared", "PlotSquared", "plotsquared"),
			known("protocollib", "ProtocolLib", "packetlog"),
			known("skinsrestorer", "SkinsRestorer", "skinsrestorer"),
			known("slimefun", "Slimefun", "slimefun"),
			known("spark", "spark", "spark"),
			known("towny", "Towny", "towny", "townyadmin"),
			known("vault", "Vault", "vault-info"),
			known("viaversion", "ViaVersion", "viaversion", "viaver"),
			known("worldedit", "WorldEdit", "worldedit", "/wand"),
			known("worldguard", "WorldGuard", "worldguard"));

	private PluginDetector() { }

	public static List<DetectedPlugin> detect(Collection<String> serverCommands) {
		// Trié pour que l'indice affiché soit toujours le même.
		Set<String> commands = new TreeSet<>(serverCommands);
		Map<String, DetectedPlugin> found = new HashMap<>();
		Set<String> ownedCommands = new HashSet<>();

		for (String command : commands) {
			int colon = command.indexOf(':');

			if (colon <= 0 || colon == command.length() - 1) continue;

			String namespace = command.substring(0, colon);
			String id = namespace.toLowerCase(Locale.ROOT);

			if (SERVER_NAMESPACES.contains(id)) continue;

			Known known = KNOWN.get(id);
			String name = known == null ? namespace : known.name();
			found.putIfAbsent(id, new DetectedPlugin(name, Confidence.CERTAIN, "/" + command));
			ownedCommands.add(command.substring(colon + 1));
		}

		KNOWN.forEach((id, known) -> {
			if (found.containsKey(id)) return;

			for (String command : known.commands()) {
				// Une commande déjà attribuée à un plugin sûr ne sert pas d'indice pour un autre.
				if (commands.contains(command) && !ownedCommands.contains(command)) {
					found.put(id, new DetectedPlugin(known.name(), Confidence.LIKELY, "/" + command));
					return;
				}
			}
		});

		List<DetectedPlugin> result = new ArrayList<>(found.values());
		result.sort(Comparator.comparing(DetectedPlugin::confidence)
				.thenComparing(DetectedPlugin::name, String.CASE_INSENSITIVE_ORDER));
		return result;
	}

	private static Map.Entry<String, Known> known(String id, String name, String... commands) {
		return Map.entry(id, new Known(name, List.of(commands)));
	}
}

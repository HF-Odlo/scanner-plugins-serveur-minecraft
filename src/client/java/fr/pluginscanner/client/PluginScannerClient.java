package fr.pluginscanner.client;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import fr.pluginscanner.PluginDetector;
import fr.pluginscanner.PluginDetector.Confidence;
import fr.pluginscanner.PluginDetector.DetectedPlugin;
import fr.pluginscanner.client.mixin.ClientPacketListenerAccessor;

public final class PluginScannerClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
				dispatcher.register(ClientCommands.literal("plugins-scan")
						.executes(context -> scan(context.getSource()))));
	}

	private static int scan(FabricClientCommandSource source) {
		ClientPacketListener connection = source.getClient().getConnection();

		if (connection == null) {
			source.sendError(Component.literal("Tu n'es connecté à aucun serveur."));
			return 0;
		}

		List<DetectedPlugin> plugins = PluginDetector.detect(serverCommands(connection));
		String brand = connection.serverBrand();

		source.sendFeedback(Component.literal("Serveur : " + (brand == null ? "inconnu" : brand)).withStyle(ChatFormatting.GOLD));

		if (plugins.isEmpty()) {
			source.sendFeedback(Component.literal("Aucun plugin visible. Le serveur les cache peut-être.").withStyle(ChatFormatting.GRAY));
			return 0;
		}

		source.sendFeedback(Component.literal("Plugins détectés (" + plugins.size() + ")").withStyle(ChatFormatting.GOLD));

		for (DetectedPlugin plugin : plugins) {
			boolean certain = plugin.confidence() == Confidence.CERTAIN;
			source.sendFeedback(Component.literal(" • " + plugin.name() + " ")
					.append(Component.literal(certain ? "sûr" : "probable").withStyle(certain ? ChatFormatting.GREEN : ChatFormatting.YELLOW))
					.append(Component.literal(" (" + plugin.evidence() + ")").withStyle(ChatFormatting.GRAY)));
		}

		String list = plugins.stream().map(DetectedPlugin::name).collect(Collectors.joining(", "));
		source.sendFeedback(Component.literal("[Copier la liste]").withStyle(style -> style
				.withColor(ChatFormatting.AQUA)
				.withClickEvent(new ClickEvent.CopyToClipboard(list))));
		return plugins.size();
	}

	/** Fabric API ajoute les commandes des mods du joueur à celles du serveur : on les retire. */
	private static Set<String> serverCommands(ClientPacketListener connection) {
		Set<String> names = names(((ClientPacketListenerAccessor) connection).pluginscanner$getCommands());
		CommandDispatcher<FabricClientCommandSource> clientCommands = ClientCommands.getActiveDispatcher();

		if (clientCommands != null) {
			names.removeAll(names(clientCommands));
		}

		return names;
	}

	private static Set<String> names(CommandDispatcher<?> dispatcher) {
		Set<String> names = new HashSet<>();

		for (CommandNode<?> node : dispatcher.getRoot().getChildren()) {
			names.add(node.getName());
		}

		return names;
	}
}

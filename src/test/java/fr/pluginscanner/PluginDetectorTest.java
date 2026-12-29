package fr.pluginscanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

import fr.pluginscanner.PluginDetector.Confidence;
import fr.pluginscanner.PluginDetector.DetectedPlugin;

public class PluginDetectorTest {
	@Test
	public void namespaceIsCertain() {
		assertEquals(List.of(new DetectedPlugin("Essentials", Confidence.CERTAIN, "/essentials:home")),
				PluginDetector.detect(List.of("home", "essentials:home", "essentials:spawn")));
	}

	@Test
	public void unknownNamespaceKeepsItsName() {
		assertEquals("monplugin", PluginDetector.detect(List.of("monplugin:test")).get(0).name());
	}

	@Test
	public void serverSoftwareIsIgnored() {
		assertTrue(PluginDetector.detect(List.of("minecraft:give", "bukkit:help", "paper:paper", "spigot:tps", "give")).isEmpty());
	}

	@Test
	public void knownCommandIsLikely() {
		assertEquals(List.of(new DetectedPlugin("LuckPerms", Confidence.LIKELY, "/lp")),
				PluginDetector.detect(List.of("lp", "home")));
	}

	@Test
	public void certainReplacesLikely() {
		assertEquals(List.of(new DetectedPlugin("WorldEdit", Confidence.CERTAIN, "/worldedit:/wand")),
				PluginDetector.detect(List.of("/wand", "worldedit:/wand")));
	}

	@Test
	public void commandOwnedByAnotherPluginIsNotGuessed() {
		assertEquals(List.of("autre"),
				PluginDetector.detect(List.of("lp", "autre:lp")).stream().map(DetectedPlugin::name).toList());
	}

	@Test
	public void certainFirstThenAlphabetical() {
		assertEquals(List.of("Alpha", "zeta", "LuckPerms"),
				PluginDetector.detect(List.of("lp", "zeta:a", "Alpha:b")).stream().map(DetectedPlugin::name).toList());
	}

	@Test
	public void malformedNamesAreIgnored() {
		assertTrue(PluginDetector.detect(List.of("", ":", ":home", "home:")).isEmpty());
	}
}

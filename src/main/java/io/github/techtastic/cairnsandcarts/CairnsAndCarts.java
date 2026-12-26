package io.github.techtastic.cairnsandcarts;

import io.github.techtastic.cairnsandcarts.cairns.graph.CairnGraph;
import io.github.techtastic.cairnsandcarts.init.CACCommands;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class CairnsAndCarts implements ModInitializer {
	public static final String ID = "cairnsandcarts";
	public static final Logger LOGGER = LoggerFactory.getLogger(ID);

	public static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(ID, name);
	}

	@Override
	public void onInitialize() {
		CACCommands.registerArgumentTypes();

		CommandRegistrationCallback.EVENT.register(CACCommands::register);

		ServerTickEvents.START_LEVEL_TICK.register(level -> {
			CairnGraph graph = CairnGraph.get(level);
			List<CairnGraph.Node> nodes = graph.getAllNodes();
			List<CairnGraph.Edge> edges = graph.getAllEdges();
			for (CairnGraph.Node node : nodes) {
				level.sendParticles(
					DustParticleOptions.REDSTONE,
					node.position().x,
					node.position().y,
					node.position().z,
					1,
					0,
					0,
					0,
					0
				);
			}
			for (CairnGraph.Edge edge : edges) {
				CairnGraph.Node nodeA = graph.getNode(edge.nodeA());
				CairnGraph.Node nodeB = graph.getNode(edge.nodeB());
				level.sendParticles(
					new TrailParticleOption(nodeB.position(), 0xFFFF00FF, 100),
					nodeA.position().x,
					nodeA.position().y,
					nodeA.position().z,
					1,
					0,
					0,
					0,
					0
				);
			}
		});
	}
}

package io.github.techtastic.cairnsandcarts.init;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.github.techtastic.cairnsandcarts.cairns.graph.CairnGraph;
import io.github.techtastic.cairnsandcarts.commands.CairnSuggestionProvider;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class CACCommands {
	private static int addNode(CommandContext<CommandSourceStack> context, Vec3 position, String name, String lore) {
		CairnGraph graph = CairnGraph.get(context.getSource().getLevel());
		CairnGraph.Node node = graph.createNode(position, name, lore);
		context.getSource().sendSuccess(() -> Component.literal("Node Added: " + node.id()), false);
		return Command.SINGLE_SUCCESS;
	}

	private static int addLink(CommandContext<CommandSourceStack> context, CairnGraph.Edge.Access access) {
		CairnGraph graph = CairnGraph.get(context.getSource().getLevel());
		CairnGraph.Node nodeA = graph.getNode(UuidArgument.getUuid(context, "nodeA"));
		if (nodeA == null) {
			context.getSource().sendFailure(Component.literal("Node A with this UUID does not exist!"));
			return 0;
		}
		CairnGraph.Node nodeB = graph.getNode(UuidArgument.getUuid(context, "nodeB"));
		if (nodeB == null) {
			context.getSource().sendFailure(Component.literal("Node B with this UUID does not exist!"));
			return 0;
		}
		if (nodeA == nodeB) {
			context.getSource().sendFailure(Component.literal("Node cannot be linked with itself!"));
			return 0;
		}

		CairnGraph.Edge edge = graph.createEdge(nodeA, nodeB, access);
		context.getSource().sendSuccess(() -> Component.literal("Nodes linked: " + edge.id()), false);
		return Command.SINGLE_SUCCESS;
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext, Commands.CommandSelection selection) {
		dispatcher.register(Commands.literal("cairns")
			.then(Commands.literal("add")
				.executes(context ->
					addNode(context, context.getSource().getPosition(), null, null))
				.then(Commands.argument("position", Vec3Argument.vec3())
					.executes(context ->
						addNode(context, Vec3Argument.getVec3(context, "position"), null, null))
					.then(Commands.argument("name", StringArgument.word())
						.executes(context ->
							addNode(context, Vec3Argument.getVec3(context, "position"), StringArgument.getString(context, "name"), null))
						.then(Commands.argument("lore", StringArgument.string())
							.executes(context ->
								addNode(context, Vec3Argument.getVec3(context, "position"), StringArgument.getString(context, "name"), StringArgument.getString(context, "lore")))
						)
					)
				)
			)
			.then(Commands.literal("remove")
				.then(Commands.argument("id", UuidArgument.uuid())
					.suggests(CairnSuggestionProvider.NODE_SUGGESTIONS)
					.executes(context -> {
						CairnGraph graph = CairnGraph.get(context.getSource().getLevel());
						UUID id = UuidArgument.getUuid(context, "id");
						graph.removeNode(id);
						context.getSource().sendSuccess(() -> Component.literal("Node Removed: " + id), false);
						return Command.SINGLE_SUCCESS;
					})
				)
			)
			.then(Commands.literal("link")
				.then(Commands.argument("nodeA", UuidArgument.uuid())
					.suggests(CairnSuggestionProvider.NODE_SUGGESTIONS)
					.then(Commands.argument("nodeB", UuidArgument.uuid())
						.suggests(CairnSuggestionProvider.NODE_SUGGESTIONS)
						.then(Commands.argument("access", StringArgument.word())
							.suggests(CairnSuggestionProvider.EDGE_ACCESS_SUGGESTIONS)
							.executes(context -> addLink(context, CairnGraph.Edge.Access.valueOf(StringArgument.getString(context, "access"))))
						)
						.executes(context -> addLink(context, CairnGraph.Edge.Access.ANY))
					)
				)
			)
			.then(Commands.literal("unlink")
				.then(Commands.argument("id", UuidArgument.uuid())
					.suggests(CairnSuggestionProvider.EDGE_SUGGESTIONS)
					.executes(context -> {
						CairnGraph graph = CairnGraph.get(context.getSource().getLevel());
						UUID id = UuidArgument.getUuid(context, "id");
						graph.removeEdge(id);
						context.getSource().sendSuccess(() -> Component.literal("Nodes unlinked: " + id), false);
						return Command.SINGLE_SUCCESS;
					})
				)
			)
			.then(Commands.literal("clear")
				.executes(context -> {
					CairnGraph.get(context.getSource().getLevel()).clear();
					context.getSource().sendSuccess(() -> Component.literal("Cairn Graph cleared!"), false);
					return Command.SINGLE_SUCCESS;
				})
			)
		);
	}
}

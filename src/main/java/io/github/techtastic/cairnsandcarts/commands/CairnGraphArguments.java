package io.github.techtastic.cairnsandcarts.commands;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import io.github.techtastic.cairnsandcarts.cairns.graph.CairnGraph;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;

import java.util.UUID;

public class CairnGraphArguments {
	private static final DynamicCommandExceptionType UNKNOWN_NODE =
		new DynamicCommandExceptionType(id -> Component.translatable("argument.cairn.node.invalid", id));
	private static final DynamicCommandExceptionType UNKNOWN_EDGE =
		new DynamicCommandExceptionType(id -> Component.translatable("argument.cairn.edge.invalid", id));

	public static CairnGraph.Node getNode(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
		UUID id = UuidArgument.getUuid(context, name);
		CairnGraph.Node node = CairnGraph.get(context.getSource().getLevel()).getNode(id);
		if (node == null) throw UNKNOWN_NODE.create(id);
		return node;
	}

	public static CairnGraph.Edge getEdge(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
		UUID id = UuidArgument.getUuid(context, name);
		CairnGraph.Edge edge = CairnGraph.get(context.getSource().getLevel()).getEdge(id);
		if (edge == null) throw UNKNOWN_EDGE.create(id);
		return edge;
	}
}

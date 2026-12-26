package io.github.techtastic.cairnsandcarts.commands;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import io.github.techtastic.cairnsandcarts.cairns.graph.CairnGraph;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.level.ServerLevel;

import java.util.Arrays;
import java.util.List;

public class CairnSuggestionProvider {
	public static SuggestionProvider<CommandSourceStack> NODE_SUGGESTIONS = SuggestionProviders.serverOnly((server, context, builder) -> {
		CairnGraph graph = CairnGraph.get((ServerLevel) context.getSource().level());
		List<CairnGraph.Node> nodes = graph.getAllNodes();
		return SuggestionContext.suggest(nodes.stream().map(node -> node.id().toString()), builder);
	});

	public static SuggestionProvider<CommandSourceStack> EDGE_SUGGESTIONS = SuggestionProviders.serverOnly((server, context, builder) -> {
		CairnGraph graph = CairnGraph.get((ServerLevel) context.getSource().level());
		List<CairnGraph.Edge> edges = graph.getAllEdges();
		return SuggestionContext.suggest(edges.stream().map(edge -> edge.id().toString()), builder);
	});

	public static SuggestionProvider<CommandSourceStack> EDGE_ACCESS_SUGGESTIONS = SuggestionProviders.serverOnly((server, context, builder) ->
		SuggestionContext.suggest(Arrays.stream(CairnGraph.Edge.Access.values()).map(Enum::name), builder));
}

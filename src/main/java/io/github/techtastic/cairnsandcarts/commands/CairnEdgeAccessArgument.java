package io.github.techtastic.cairnsandcarts.commands;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import io.github.techtastic.cairnsandcarts.cairns.graph.CairnGraph;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class CairnEdgeAccessArgument implements SerializableArgument.ContextFree<CairnGraph.Edge.Access> {
	public static final CairnEdgeAccessArgument INSTANCE = new CairnEdgeAccessArgument();
	public static final SerializableArgument.Type<CairnEdgeAccessArgument> TYPE;
	private static final Collection<String> EXAMPLES;
	private static final CairnGraph.Edge.Access[] VALUES;
	private static final DynamicCommandExceptionType ERROR_INVALID;

	private CairnEdgeAccessArgument() {}

	@Override
	public CairnGraph.Edge.Access parse(StringReader reader) throws CommandSyntaxException {
		String accessString = reader.readUnquotedString();
		try {
			return CairnGraph.Edge.Access.valueOf(accessString);
		} catch (IllegalArgumentException ignored) {
			throw ERROR_INVALID.createWithContext(reader, accessString);
		}
	}

	@Override
	public @NonNull CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) throws CommandSyntaxException {
		return SuggestionContext.suggest(EXAMPLES, builder);
	}

	@Override
	public @NonNull Type<CairnEdgeAccessArgument> type() {
		return TYPE;
	}

	@Override
	public @NonNull Collection<String> getExamples() {
		return EXAMPLES;
	}

	public static ArgumentType<CairnGraph.Edge.Access> access() {
		return INSTANCE.toBrigadier();
	}

	public static CairnGraph.Edge.Access getAccess(final CommandContext<?> context, final String name) throws CommandSyntaxException {
		return context.getArgument(name, CairnGraph.Edge.Access.class);
	}

	static {
		TYPE = SerializableArgument.singletonType(INSTANCE);
		VALUES = CairnGraph.Edge.Access.values();
		EXAMPLES = Arrays.stream(VALUES).map(Enum::name).collect(Collectors.toSet());
		ERROR_INVALID = new DynamicCommandExceptionType((value) -> Component.translatableEscape("argument.cairn.access.invalid", value, EXAMPLES.toArray()));
	}
}

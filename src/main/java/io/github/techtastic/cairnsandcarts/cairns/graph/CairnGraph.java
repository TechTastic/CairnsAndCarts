package io.github.techtastic.cairnsandcarts.cairns.graph;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.techtastic.cairnsandcarts.CairnsAndCarts;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.*;

public class CairnGraph extends SavedData {
	private static final Codec<CairnGraph> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Node.CODEC.listOf().fieldOf("nodes").forGetter(graph -> graph.NODES.values().stream().toList()),
		Edge.CODEC.listOf().fieldOf("edges").forGetter(graph -> graph.EDGES.values().stream().toList())
	).apply(instance, (nodes, edges) -> {
		CairnGraph graph = new CairnGraph();
		nodes.forEach(node -> graph.NODES.put(node.id, node));
		edges.forEach(edge -> graph.EDGES.put(edge.id, edge));
		return graph;
	}));
	private static final SavedDataType<CairnGraph> TYPE = new SavedDataType<>(
		CairnsAndCarts.id("graph"),
		CairnGraph::new,
		CODEC,
		null
	);

	private final HashMap<UUID, Node> NODES = new HashMap<>();
	private final HashMap<UUID, Edge> EDGES = new HashMap<>();

	public static CairnGraph get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(TYPE);
	}

	public Node createNode(@NotNull Vec3 position, @Nullable String name, @Nullable String lore) {
		UUID id = UUID.randomUUID();
		Node node = new Node(id, position, name, lore);
		NODES.put(id, node);
		this.setDirty();
		return node;
	}

	public void removeNode(@NotNull UUID id) {
		NODES.remove(id);
		Edge[] edges = EDGES.values().toArray(new Edge[0]);
		for (Edge edge : edges) {
			if (id.equals(edge.nodeA) || id.equals(edge.nodeB))
				EDGES.remove(edge.id);
		}
		this.setDirty();
	}

	public Node getNode(UUID id) {
		return NODES.get(id);
	}

	public List<Node> getAllNodes() {
		return NODES.values().stream().toList();
	}

	public Edge createEdge(@NotNull Node nodeA, @NotNull Node nodeB) {
		return createEdge(nodeA, nodeB, Edge.Access.ANY);
	}

	public Edge createEdge(@NotNull Node nodeA, @NotNull Node nodeB, Edge.Access access) {
		UUID id = UUID.randomUUID();
		Edge edge = new Edge(id, nodeA.id, nodeB.id, access);
		EDGES.put(id, edge);
		this.setDirty();
		return edge;
	}

	public void removeEdge(@NotNull UUID id) {
		EDGES.remove(id);
		this.setDirty();
	}

	public @Nullable Edge getEdge(UUID id) {
		return EDGES.get(id);
	}

	public List<Edge> getEdges(Node node) {
		List<Edge> edges = new ArrayList<>();
		EDGES.values().forEach(edge -> {
			if (node.id.equals(edge.nodeA) || node.id.equals(edge.nodeB))
				edges.add(edge);
		});
		return edges;
	}

	public List<Edge> getAllEdges() {
		return EDGES.values().stream().toList();
	}

	public void clear() {
		NODES.clear();
		EDGES.clear();
		this.setDirty();
	}

	public record Node(UUID id, Vec3 position, String name, String lore) {
		private static final Codec<Node> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.fieldOf("id").forGetter(node -> node.id.toString()),
			Vec3.CODEC.fieldOf("position").forGetter(Node::position),
			Codec.STRING.optionalFieldOf("name").forGetter(node -> Optional.ofNullable(node.name)),
			Codec.STRING.optionalFieldOf("lore").forGetter(node -> Optional.ofNullable(node.lore))
		).apply(instance, (id, position, name, lore) -> new Node(UUID.fromString(id), position, name.orElse(null), lore.orElse(null))));
	}

	public record Edge(UUID id, UUID nodeA, UUID nodeB, Access access) {
		private static final Codec<Edge> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.STRING.fieldOf("id").forGetter(edge -> edge.id.toString()),
			Codec.STRING.fieldOf("edgeA").forGetter(edge -> edge.nodeA.toString()),
			Codec.STRING.fieldOf("edgeB").forGetter(edge -> edge.nodeB.toString()),
			Codec.INT.fieldOf("access").forGetter(edge -> edge.access.ordinal())
		).apply(instance, (id, nodeA, nodeB, access) -> new Edge(UUID.fromString(id), UUID.fromString(nodeA), UUID.fromString(nodeB), Access.values()[access])));


		public enum Access {
			ANY,
			CART,
			PLAYER
		}
	}
}

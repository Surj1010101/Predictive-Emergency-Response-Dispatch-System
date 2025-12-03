package io.github.surj1010101.perds.graph;
import java.util.*;

//adjacency list graph suitable evolving road networks.
// supports dynamic node add/remove and realtime edge weight updates.

public class MutableWeightedGraph<N> implements Graph<N> {

    private final Map<N, List<Edge<N>>> adj = new HashMap<>();

    @Override
    public void addNode(N node) {
        adj.computeIfAbsent(node, k -> new ArrayList<>());
    }

    @Override
    public boolean removeNode(N node) {
        boolean existed = adj.remove(node) != null;
        if (existed) {
            for (List<Edge<N>> edges : adj.values()) {
                edges.removeIf(e -> Objects.equals(e.to(), node));
            }
        }
        return existed;
    }

    @Override
    public void addEdge(N from, N to, Weights weight) {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(weight, "weight");
        addNode(from);
        addNode(to);
        adj.get(from).add(new Edge<>(to, weight));
    }

    @Override
    public void updateEdgeWeight(N from, N to, Weights newWeight) {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(newWeight, "newWeight");
        addNode(from);
        addNode(to);
        List<Edge<N>> list = adj.get(from);
        for (int i = 0; i < list.size(); i++) {
            Edge<N> e = list.get(i);
            if (Objects.equals(e.to(), to)) {
                list.set(i, new Edge<>(to, newWeight));
                return;
            }
        }
        // not found -> add
        list.add(new Edge<>(to, newWeight));
    }

    @Override
    public Weights getWeight(N from, N to) {
        List<Edge<N>> list = adj.get(from);
        if (list == null) return null;
        for (Edge<N> e : list) {
            if (Objects.equals(e.to(), to)) return e.weight();
        }
        return null;
    }

    @Override
    public List<N> neighborsOf(N node) {
        List<Edge<N>> list = adj.get(node);
        if (list == null || list.isEmpty()) return List.of();
        List<N> out = new ArrayList<>(list.size());
        for (Edge<N> e : list) out.add(e.to());
        return Collections.unmodifiableList(out);
    }

    //read-only defensive copy).

    public Map<N, List<Edge<N>>> adjacencySnapshot() {
        Map<N, List<Edge<N>>> copy = new HashMap<>();
        adj.forEach((k, v) -> copy.put(k, List.copyOf(v)));
        return Collections.unmodifiableMap(copy);
    }
}



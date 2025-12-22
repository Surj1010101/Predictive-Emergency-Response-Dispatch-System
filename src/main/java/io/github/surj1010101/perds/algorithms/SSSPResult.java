package io.github.surj1010101.perds.algorithms;

import java.util.*;

public final class SSSPResult<N> {
    private final N source;
    private final Map<N, Double> dist;
    private final Map<N, N> prev;

    public SSSPResult(N source, Map<N, Double> dist, Map<N, N> prev) {
        this.source = Objects.requireNonNull(source);
        this.dist = Map.copyOf(dist);
        this.prev = Map.copyOf(prev);
    }

    public N source() { return source; }
    public double distanceTo(N node) { return dist.getOrDefault(node, Double.POSITIVE_INFINITY); }

    public List<N> pathTo(N goal) {
        if (!dist.containsKey(goal)) return List.of();
        List<N> path = new ArrayList<>();
        for (N at = goal; at != null; at = prev.get(at)) path.add(at);
        Collections.reverse(path);
        return path;
    }
}


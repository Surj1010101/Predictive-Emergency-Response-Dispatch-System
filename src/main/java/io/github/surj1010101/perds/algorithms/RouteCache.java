package io.github.surj1010101.perds.algorithms;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Caches shortest paths between (start to goal) for a given graph version.
 * When the graph updates the edge weights/nodes.
 *
 *O(1) average hash map)
 */
public final class RouteCache<N> {

    private record Key<N>(N start, N goal, long version) {}

    private final Map<Key<N>, PathResult<N>> cache = new HashMap<>();

    public Optional<PathResult<N>> get(N start, N goal, long version) {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(goal, "goal");
        return Optional.ofNullable(cache.get(new Key<>(start, goal, version)));
    }

    public void put(N start, N goal, long version, PathResult<N> result) {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(goal, "goal");
        Objects.requireNonNull(result, "result");
        cache.put(new Key<>(start, goal, version), result);
    }

    public void clear() {
        cache.clear();
    }
}


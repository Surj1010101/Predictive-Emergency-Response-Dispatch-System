package io.github.surj1010101.perds.algorithms;

import java.util.List;
import java.util.Objects;

/**
 * Holds a path between two nodes and how long it takes to travel.
 *
 * @param <N> node type
 */
public final class PathResult<N> {
    private final List<N> path;
    private final double travelMinutes;

    /**
     * @param path nodes to visit in order
     * @param travelMinutes how long the trip takes
     */
    public PathResult(List<N> path, double travelMinutes) {
        this.path = List.copyOf(Objects.requireNonNull(path, "path"));
        this.travelMinutes = travelMinutes;
    }

    public List<N> path() { return path; }
    public double travelMinutes() { return travelMinutes; }

    public boolean isEmpty() { return path.isEmpty(); }
    public int hopCount() { return path.isEmpty() ? 0 : path.size() - 1; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PathResult<?> other)) return false;
        return Double.compare(travelMinutes, other.travelMinutes) == 0
                && path.equals(other.path);
    }

    @Override
    public int hashCode() {
        return Objects.hash(path, travelMinutes);
    }

    @Override
    public String toString() {
        return "PathResult{minutes=%.2f, hops=%d}".formatted(travelMinutes, path.size());
    }
}


package io.github.surj1010101.perds.algorithms;

import io.github.surj1010101.perds.graph.Graph;

import java.util.Optional;

/**
 * finds shortest paths in a graph
 */
public interface Router<N> {
    /**
     * finds the fastest route from start to goal
     *
     * @return path and travel time or empty if unreachable
     */
    Optional<PathResult<N>> shortestPath(Graph<N> g, N start, N goal);
}


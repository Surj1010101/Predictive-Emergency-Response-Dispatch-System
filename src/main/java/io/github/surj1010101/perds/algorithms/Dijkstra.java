package io.github.surj1010101.perds.algorithms;

import io.github.surj1010101.perds.graph.Graph;

import java.util.*;

/**
 * Classic Dijkistra's algorithm for finding shortest paths.
 * Works with any graph using travel time as the cost metric.
 */
public final class Dijkstra<N> implements Router<N> {

    @Override
    public Optional<PathResult<N>> shortestPath(Graph<N> g, N start, N goal) {
        record Node<N>(N location, double cost) {}

        Map<N, Double> bestCost = new HashMap<>();
        Map<N, N> parent = new HashMap<>();
        PriorityQueue<Node<N>> queue = new PriorityQueue<>(Comparator.comparingDouble(Node::cost));

        bestCost.put(start, 0.0);
        queue.add(new Node<>(start, 0.0));

        while (!queue.isEmpty()) {
            N current = queue.poll().location();

            // Found the goal - we're done
            if (current.equals(goal)) {
                break;
            }

            // Check all neighbors
            for (N neighbor : g.neighborsOf(current)) {
                var edge = g.getWeight(current, neighbor);
                if (edge == null) continue;

                double newCost = bestCost.get(current) + edge.travelTime();
                double currentBest = bestCost.getOrDefault(neighbor, Double.POSITIVE_INFINITY);

                if (newCost < currentBest) {
                    bestCost.put(neighbor, newCost);
                    parent.put(neighbor, current);
                    queue.add(new Node<>(neighbor, newCost));
                }
            }
        }

        // No path found
        if (!bestCost.containsKey(goal)) {
            return Optional.empty();
        }

        // changes the path from goal back to start
        List<N> path = new ArrayList<>();
        for (N node = goal; node != null; node = parent.get(node)) {
            path.add(node);
        }
        Collections.reverse(path);

        return Optional.of(new PathResult<>(path, bestCost.get(goal)));
    }
}


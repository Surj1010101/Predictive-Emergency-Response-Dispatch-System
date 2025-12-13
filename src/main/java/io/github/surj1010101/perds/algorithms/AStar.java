package io.github.surj1010101.perds.algorithms;

import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.graph.Graph;
import io.github.surj1010101.perds.util.Geo;

import java.util.*;

/**
 * A* pathfinding for location nodes
 * uses straightline distance to check remaining cost
 */
public final class AStar implements Router<Location> {

    private final double speedKmPerHour;

    public AStar(double speedKmPerHour) {
        if (speedKmPerHour <= 0) {
            throw new IllegalArgumentException("speed must be positive");
        }
        this.speedKmPerHour = speedKmPerHour;
    }

    /**
     * estimates remaining travel time using straight line distance
     */
    private double estimateTimeLeft(Location from, Location to) {
        double distanceKm = Geo.distanceKm(from.latitude(), from.longitude(),
                                           to.latitude(), to.longitude());
        return Geo.etaMinutes(distanceKm, speedKmPerHour);
    }

    @Override
    public Optional<PathResult<Location>> shortestPath(Graph<Location> g, Location start, Location goal) {
        record Node(Location loc, double priority) {}

        Map<Location, Double> actualCost = new HashMap<>();
        Map<Location, Double> totalCost = new HashMap<>();
        Map<Location, Location> parent = new HashMap<>();
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingDouble(Node::priority));

        actualCost.put(start, 0.0);
        totalCost.put(start, estimateTimeLeft(start, goal));
        queue.add(new Node(start, totalCost.get(start)));

        while (!queue.isEmpty()) {
            Location current = queue.poll().loc();

            if (current.equals(goal)) {
                return Optional.of(buildPath(parent, goal, actualCost.get(goal)));
            }

            for (Location neighbor : g.neighborsOf(current)) {
                var edge = g.getWeight(current, neighbor);
                if (edge == null) continue;

                double newCost = actualCost.get(current) + edge.travelTime();
                if (newCost < actualCost.getOrDefault(neighbor, Double.POSITIVE_INFINITY)) {
                    parent.put(neighbor, current);
                    actualCost.put(neighbor, newCost);
                    double estimated = newCost + estimateTimeLeft(neighbor, goal);
                    totalCost.put(neighbor, estimated);
                    queue.add(new Node(neighbor, estimated));
                }
            }
        }

        return Optional.empty();
    }

    private PathResult<Location> buildPath(Map<Location, Location> parent, Location goal, double cost) {
        List<Location> path = new ArrayList<>();
        for (Location current = goal; current != null; current = parent.get(current)) {
            path.add(current);
        }
        Collections.reverse(path);
        return new PathResult<>(path, cost);
    }
}


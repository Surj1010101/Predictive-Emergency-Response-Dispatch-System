package io.github.surj1010101.perds.algorithms;

import io.github.surj1010101.perds.graph.Graph;

import java.util.*;

/**
 *dijkstra that cal distances to all nodes (SSSP).
 *complexity:O((V + E) log V).Big O time complexity
 */
public final class DijkstraSSSP<N> {

    public SSSPResult<N> compute(Graph<N> g, N source) {
        record QNode<N>(N n, double dist) {}

        Map<N, Double> dist = new HashMap<>();
        Map<N, N> prev = new HashMap<>();
        PriorityQueue<QNode<N>> pq = new PriorityQueue<>(Comparator.comparingDouble(QNode::dist));

        dist.put(source, 0.0);
        pq.add(new QNode<>(source, 0.0));

        while (!pq.isEmpty()) {
            var cur = pq.poll();
            N u = cur.n();
            double du = cur.dist();

            //entry skip
            if (du != dist.getOrDefault(u, Double.POSITIVE_INFINITY)) continue;

            for (N v : g.neighborsOf(u)) {
                var w = g.getWeight(u, v);
                if (w == null) continue;
                double alt = du + w.travelTime();
                if (alt < dist.getOrDefault(v, Double.POSITIVE_INFINITY)) {
                    dist.put(v, alt);
                    prev.put(v, u);
                    pq.add(new QNode<>(v, alt));
                }
            }
        }

        return new SSSPResult<>(source, dist, prev);
    }
}


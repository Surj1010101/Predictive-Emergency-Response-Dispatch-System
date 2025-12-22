package io.github.surj1010101.perds.prediction;

import io.github.surj1010101.perds.algorithms.DijkstraSSSP;
import io.github.surj1010101.perds.algorithms.SSSPResult;
import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.domain.Unit;
import io.github.surj1010101.perds.graph.Graph;

import java.util.*;
import java.util.function.Predicate;

/**
 *creates pre positioning plans based on hotspot forecasts.
 *firstly it Chooses top K regions as hotspots.
 *secondly for each hotspot,run one SSSP dijkstra to compute to all nodes (cache).
 *thirdly Greedy assign idle units to hotspots with capacity.
 */
public final class PrePositioner<N> {

    private final Graph<N> graph;
    private final DijkstraSSSP<N> sssp = new DijkstraSSSP<>();

    /** Maps domain Location->graph node N.*/
    private final Map<Location, N> nodeIndex;

    public PrePositioner(Graph<N> graph, Map<Location, N> nodeIndex) {
        this.graph = Objects.requireNonNull(graph, "graph");
        this.nodeIndex = Objects.requireNonNull(nodeIndex, "nodeIndex");
    }

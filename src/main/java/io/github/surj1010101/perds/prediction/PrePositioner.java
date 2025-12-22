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

    /**
     * @param idleUnitsFilter filter what "idle/available" means for units
     * @param hotspots top-K hotspot regions (Location)
     * @param desiredUnitsPerHotspot cap to avoid sending all units to one city
     */
    public List<RelocationPlan<N>> planRelocations(
            Collection<Unit> units,
            Predicate<Unit> idleUnitsFilter,
            List<Hotspot<Location>> hotspots,
            int desiredUnitsPerHotspot
    ) {
        Objects.requireNonNull(units, "units");
        Objects.requireNonNull(idleUnitsFilter, "idleUnitsFilter");
        Objects.requireNonNull(hotspots, "hotspots");
        if (desiredUnitsPerHotspot <= 0) return List.of();

        //converting hotspot regions to graph nodes
        List<Location> hotspotRegions = hotspots.stream()
                .map(Hotspot::region)
                .toList();

        List<N> hotspotNodes = new ArrayList<>();
        for (Location r : hotspotRegions) {
            N n = nodeIndex.get(r);
            if (n != null) hotspotNodes.add(n);
        }
        if (hotspotNodes.isEmpty()) return List.of();

        //cachtravel times:one dijkstra per hotspot
        Map<N, SSSPResult<N>> cache = new HashMap<>();
        for (N h : hotspotNodes) cache.put(h, sssp.compute(graph, h));

        //capacity tracker per hotspot
        Map<N, Integer> assigned = new HashMap<>();
        for (N h : hotspotNodes) assigned.put(h, 0);

        //greedy:for each idle unit,send it to its best (nearest) hotspot that isn't full
        List<RelocationPlan<N>> plans = new ArrayList<>();
        for (Unit u : units) {
            if (!idleUnitsFilter.test(u)) continue;

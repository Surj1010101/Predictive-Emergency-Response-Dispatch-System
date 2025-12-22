package io.github.surj1010101.perds.simulation;

import io.github.surj1010101.perds.dispatcher.Dispatcher;
import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.graph.Graph;
import io.github.surj1010101.perds.prediction.HotspotForecaster;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/**
 *Holds shared state for the simulation.
 */
public final class SimulationContext<N> {

    private final Graph<N> graph;
    private final Dispatcher<N> dispatcher;
    private final HotspotForecaster<Location> forecaster;
    private final Map<Location, N> nodeIndex;

    private final AtomicLong graphVersion = new AtomicLong(0);

    public SimulationContext(Graph<N> graph,
                             Dispatcher<N> dispatcher,
                             HotspotForecaster<Location> forecaster,
                             Map<Location, N> nodeIndex) {
        this.graph = Objects.requireNonNull(graph, "graph");
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
        this.forecaster = Objects.requireNonNull(forecaster, "forecaster");
        this.nodeIndex = Objects.requireNonNull(nodeIndex, "nodeIndex");
    }

    public Graph<N> graph() { return graph; }
    public Dispatcher<N> dispatcher() { return dispatcher; }
    public HotspotForecaster<Location> forecaster() { return forecaster; }
    public Map<Location, N> nodeIndex() { return nodeIndex; }

    /**bump or push whenever the network changes.*/
    public long bumpGraphVersion() { return graphVersion.incrementAndGet(); }
    public long graphVersion() { return graphVersion.get(); }
}


package io.github.surj1010101.perds.simulation;

import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.graph.Weights;

import java.time.Instant;
import java.util.Objects;

public final class RouteUpdated<N> extends Event<N> {
    private final Location from;
    private final Location to;
    private final Weights oldWeight;
    private final Weights newWeight;

    public RouteUpdated(Instant timestamp, Location from, Location to,
                       Weights oldWeight, Weights newWeight) {
        super(timestamp);
        this.from = Objects.requireNonNull(from, "from");
        this.to = Objects.requireNonNull(to, "to");
        this.oldWeight = oldWeight; // may be null if edge didn't exist
        this.newWeight = Objects.requireNonNull(newWeight, "newWeight");
    }

    public Location from() {
        return from;
    }

    public Location to() {
        return to;
    }

    public Weights oldWeight() {
        return oldWeight;
    }

    public Weights newWeight() {
        return newWeight;
    }

    @Override
    public void apply(SimulationContext<N> ctx, EventLoop<N> loop) {
        // Dynamic adaptation to environmental changes
        // 1. Bump graph version to invalidate cached routes
        ctx.bumpGraphVersion();

        // 2. Note: EventLoop.processEvent() calls handleRouteUpdated()
        //    which updates graph weights, recalculates affected dispatches,
        //    and reassigns pending incidents with new routes

        // This demonstrates dynamic adaptation to:
        // - Traffic congestion (increased travel time)
        // - Road closures (infinite weight or removed edge)
        // - Improved conditions (decreased travel time)
    }

    @Override
    public String toString() {
        return "RouteUpdated{from=%s, to=%s, oldTime=%.1f, newTime=%.1f, at=%s}".formatted(
                from.name(), to.name(),
                oldWeight != null ? oldWeight.travelTime() : 0.0,
                newWeight.travelTime(), time());
    }
}

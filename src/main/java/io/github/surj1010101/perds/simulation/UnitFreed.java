package io.github.surj1010101.perds.simulation;

import io.github.surj1010101.perds.domain.Incident;
import io.github.surj1010101.perds.domain.Unit;

import java.time.Instant;
import java.util.Objects;

/**
 *event fired when a unit done an incident and becomes available.
 */
public final class UnitFreed<N> extends Event<N> {
    private final Unit unit;
    private final Incident completedIncident;

    public UnitFreed(Instant timestamp, Unit unit, Incident completedIncident) {
        super(timestamp);
        this.unit = Objects.requireNonNull(unit, "unit");
        this.completedIncident = Objects.requireNonNull(completedIncident, "completedIncident");
    }

    public Unit unit() {
        return unit;
    }

    public Incident completedIncident() {
        return completedIncident;
    }

    @Override
    public void apply(SimulationContext<N> ctx, EventLoop<N> loop) {
        // Resource management: Unit lifecycle
        // Note: EventLoop.processEvent() calls handleUnitFreed()
        // which marks unit as available and triggers reassignment

        // Future enhancement: Could trigger pre-positioning here
        // if (loop.pendingIncidentCount() == 0) {
        //     PrePositioner could move idle units toward predicted hotspots
        // }
    }

    @Override
    public String toString() {
        return "UnitFreed{unit=%s, incident=%s, at=%s}".formatted(
                unit.id(), completedIncident.id(), time());
    }
}

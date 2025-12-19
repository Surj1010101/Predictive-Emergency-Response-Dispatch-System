package io.github.surj1010101.perds.simulation;

import io.github.surj1010101.perds.domain.Incident;
import io.github.surj1010101.perds.domain.Unit;

import java.time.Instant;
import java.util.Objects;

/**
 *event fired when a unit done an incident and becomes available.
 */
public final class UnitFreed extends Event {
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
    public String toString() {
        return "UnitFreed{unit=%s, incident=%s, at=%s}".formatted(
                unit.id(), completedIncident.id(), timestamp());
    }
}

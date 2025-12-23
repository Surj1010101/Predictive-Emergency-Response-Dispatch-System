package io.github.surj1010101.perds.simulation;

import io.github.surj1010101.perds.domain.Incident;

import java.time.Instant;
import java.util.Objects;

/**
 * Event fired when a new incident is reported.Triggers dispatch.
 */
public final class IncidentReported<N> extends Event<N> {
    private final Incident incident;

    public IncidentReported(Instant timestamp, Incident incident) {
        super(timestamp);
        this.incident = Objects.requireNonNull(incident, "incident");
    }

    public Incident incident() {
        return incident;
    }

    @Override
    public void apply(SimulationContext<N> ctx, EventLoop<N> loop) {
        // Update forecaster with incident region for demand prediction
        ctx.forecaster().observeIncident(incident.location());

        //eventLoop.processEvent() calls handleIncidentReported()
        // which performs the actual dispatch logic
    }

    @Override
    public String toString() {
        return "IncidentReported{id=%s, severity=%s, type=%s, at=%s}".formatted(
                incident.id(), incident.severity(), incident.type(), time());
    }
}

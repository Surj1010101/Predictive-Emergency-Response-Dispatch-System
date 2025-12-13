package io.github.surj1010101.perds.domain;

import java.time.Instant;
import java.util.Objects;


public final class Incident {
    private final String id;
    private final IncidentType type;
    private final Severity severity;
    private final Location location;
    private final Instant reportedAt;
    private Status status;

    public Incident(String id, IncidentType type, Severity severity, Location location, Instant reportedAt) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        this.severity = Objects.requireNonNull(severity);
        this.location = Objects.requireNonNull(location);
        this.reportedAt = Objects.requireNonNull(reportedAt);
        this.status = Status.NEW;
    }

    public String id() { return id; }
    public IncidentType type() { return type; }
    public Severity severity() { return severity; }
    public Location location() { return location; }
    public Instant reportedAt() { return reportedAt; }
    public Status status() { return status; }
    public void setStatus(Status s) { this.status = Objects.requireNonNull(s); }

    @Override
    public String toString() {
        return "Incident{id=%s, severity=%s, type=%s, loc=%s}".formatted(id, severity, type, location.name());
    }
}

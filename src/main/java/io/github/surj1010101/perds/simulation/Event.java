package io.github.surj1010101.perds.simulation;

import java.time.Instant;
import java.util.Objects;

/**
 *base class for all simulation events.events are ordered by timestamp.
 */
public abstract class Event implements Comparable<Event> {
    private final Instant timestamp;

    protected Event(Instant timestamp) {
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
    }

    public Instant timestamp() {
        return timestamp;
    }

    @Override
    public int compareTo(Event other) {
        return this.timestamp.compareTo(other.timestamp);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Event event)) return false;
        return timestamp.equals(event.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timestamp);
    }
}

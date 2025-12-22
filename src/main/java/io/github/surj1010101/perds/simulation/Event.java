package io.github.surj1010101.perds.simulation;

import java.time.Instant;
import java.util.Objects;

/**
 *base event processed by the EventLoop in chronological order.
 */
public abstract class Event<N> implements Comparable<Event<N>> {

    private final Instant time;

    protected Event(Instant time) {
        this.time = Objects.requireNonNull(time, "time");
    }

    public Instant time() { return time; }

    /** Apply the event to the simulation state. */
    public abstract void apply(SimulationContext<N> ctx, EventLoop<N> loop);

    @Override
    public int compareTo(Event<N> other) {
        return this.time.compareTo(other.time);
    }
}

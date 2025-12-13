package io.github.surj1010101.perds.domain;

import java.util.Objects;

/**
 * shows a response unit like ambulance,fire truck or other
 * tracks current location and availability status
 */
public final class Unit {
    private final String id;
    private final UnitType type;
    private Location currentLocation;
    private Status status;

    public Unit(String id, UnitType type, Location currentLocation) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        this.currentLocation = Objects.requireNonNull(currentLocation);
        this.status = Status.NEW; // will be set to AVAILABLE by dispatcher
    }

    public String id() { return id; }
    public UnitType type() { return type; }
    public Location currentLocation() { return currentLocation; }
    public void setCurrentLocation(Location l) {
        this.currentLocation = Objects.requireNonNull(l);
    }
    public Status status() { return status; }
    public void setStatus(Status s) {
        this.status = Objects.requireNonNull(s);
    }

    @Override
    public String toString() {
        return "Unit{id=%s, type=%s, at=%s}".formatted(id, type, currentLocation.name());
    }
}


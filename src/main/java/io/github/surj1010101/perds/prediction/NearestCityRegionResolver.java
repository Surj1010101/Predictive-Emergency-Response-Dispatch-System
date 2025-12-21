package io.github.surj1010101.perds.prediction;

import io.github.surj1010101.perds.domain.Incident;
import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.domain.NodeType;
import io.github.surj1010101.perds.util.Geo;

import java.util.List;
import java.util.Objects;

/**
 *region mapping:choose the nearest CITY by haversine distance.
 *Complexity:O(C) per incident (C = number of cities.
 */
public final class NearestCityRegionResolver implements RegionResolver {

    private final List<Location> cities;

    public NearestCityRegionResolver(List<Location> cities) {
        this.cities = List.copyOf(Objects.requireNonNull(cities, "cities"));
        if (this.cities.isEmpty()) throw new IllegalArgumentException("cities must not be empty");
        for (Location c : this.cities) {
            if (c.type() != NodeType.CITY) {
                throw new IllegalArgumentException("All regions must be CITY nodes. Found: " + c);
            }
        }
    }

    @Override
    public Location resolveRegion(Incident incident) {
        Objects.requireNonNull(incident, "incident");
        Location p = incident.location();

        Location best = null;
        double bestKm = Double.POSITIVE_INFINITY;

        for (Location city : cities) {
            double km = Geo.haversineKm(p.latitude(), p.longitude(), city.latitude(), city.longitude());
            if (km < bestKm) {
                bestKm = km;
                best = city;
            }
        }
        return best;
    }
}


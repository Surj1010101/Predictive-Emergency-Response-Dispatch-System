package io.github.surj1010101.perds.prediction;

import io.github.surj1010101.perds.domain.Incident;
import io.github.surj1010101.perds.domain.Location;

//an incident to a region for example nearest city node,
// Keeps prediction independent of routing and dispatch .

public interface RegionResolver {
    Location resolveRegion(Incident incident);
}


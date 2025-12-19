package io.github.surj1010101.perds.allocation;

import io.github.surj1010101.perds.domain.IncidentType;
import io.github.surj1010101.perds.domain.UnitType;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Provides type matching logic for unit incident penalty scoring.
 * Lower penalty=better match.
 */
public final class TypeMatching {

    private TypeMatching() {}

    /**
     * Returns default penalty function.
     * Perfect match = 0.0, acceptable = 1.0 and poor = 3.0
     */
    public static Function<UnitType, Map<IncidentType, Double>> defaultPenaltyMatrix() {
        Map<UnitType, Map<IncidentType, Double>> matrix = new EnumMap<>(UnitType.class);

        matrix.put(UnitType.AMBULANCE, Map.of(
                IncidentType.MEDICAL, 0.0,
                IncidentType.RESCUE, 1.0,
                IncidentType.FIRE, 3.0,
                IncidentType.POLICE, 3.0
        ));

        matrix.put(UnitType.FIRE_TRUCK, Map.of(
                IncidentType.FIRE, 0.0,
                IncidentType.RESCUE, 1.0,
                IncidentType.MEDICAL, 3.0,
                IncidentType.POLICE, 3.0
        ));

        matrix.put(UnitType.POLICE_CAR, Map.of(
                IncidentType.POLICE, 0.0,
                IncidentType.RESCUE, 1.0,
                IncidentType.MEDICAL, 3.0,
                IncidentType.FIRE, 3.0
        ));

        return unitType -> matrix.getOrDefault(unitType, Map.of());
    }
}


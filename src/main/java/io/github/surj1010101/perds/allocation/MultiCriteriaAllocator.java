package io.github.surj1010101.perds.allocation;

import io.github.surj1010101.perds.algorithms.PathResult;
import io.github.surj1010101.perds.domain.*;

import java.util.Comparator;
import java.util.Optional;

public final class MultiCriteriaAllocator<N> implements AllocationPolicy<N> {

    private final double wSev, wEta, wType;

    public MultiCriteriaAllocator(double wSev, double wEta, double wType) {
        this.wSev = wSev; this.wEta = wEta; this.wType = wType;
    }

    public static double severityScore(Severity s) {
        //lower is better AND CRITICAL 0.0 LOW1.0
        return switch (s) {
            case CRITICAL -> 0.0;
            case HIGH     -> 0.25;
            case MEDIUM   -> 0.5;
            case LOW      -> 1.0;
        };
    }

    public static double typePenalty(UnitType u, IncidentType i) {
        // 0.0 if perfect match; mid penalty otherwise
        return switch (i) {
            case MEDICAL -> (u == UnitType.AMBULANCE ? 0.0 : 1.0);
            case FIRE    -> (u == UnitType.FIRE_TRUCK ? 0.0 : 1.0);
            case POLICE  -> (u == UnitType.POLICE_CAR ? 0.0 : 1.0);
            case RESCUE  -> 1.0; // extend if RESCUE unit added later
        };
    }

    @Override
    public Optional<DispatchPlan<N>> chooseBest(ScoredCandidates<N> bag) {
        if (bag == null || bag.candidates() == null || bag.candidates().isEmpty()) {
            return Optional.empty();
        }
        return bag.candidates().stream()
                .min(Comparator.comparingDouble(this::score))
                .map(c -> new DispatchPlan<>(c.unit(), c.path().path(), c.path().travelMinutes()));
    }

    private double score(Candidate<N> c) {
        PathResult<N> p = c.path();
        double eta = (p == null) ? Double.POSITIVE_INFINITY : p.travelMinutes();
        return wSev * c.severityScore()
                + wEta * eta
                + wType * c.typePenalty();
    }
}

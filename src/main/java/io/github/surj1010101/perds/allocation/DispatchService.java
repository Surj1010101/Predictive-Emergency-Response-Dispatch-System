package io.github.surj1010101.perds.allocation;

import io.github.surj1010101.perds.algorithms.Router;
import io.github.surj1010101.perds.domain.Incident;
import io.github.surj1010101.perds.domain.IncidentType;
import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.domain.Status;
import io.github.surj1010101.perds.domain.Unit;
import io.github.surj1010101.perds.domain.UnitType;
import io.github.surj1010101.perds.graph.Graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

//Creates candidate dispatch plans and scores them with multiple criteria and selects the best oneUses only standard Java.
public final class DispatchService {

    private final Graph<Location> graph;
    private final Router<Location> router;
    private final MultiCriteriaAllocator<Location> allocator;
    private final Function<UnitType, Map<IncidentType, Double>> typePenaltyMatrix;

    public DispatchService(Graph<Location> graph,
                           Router<Location> router,
                           MultiCriteriaAllocator<Location> allocator,
                           Function<UnitType, Map<IncidentType, Double>> typePenaltyMatrix) {
        this.graph = Objects.requireNonNull(graph);
        this.router = Objects.requireNonNull(router);
        this.allocator = Objects.requireNonNull(allocator);
        this.typePenaltyMatrix = Objects.requireNonNull(typePenaltyMatrix);
    }

    //Creates dispatch options, scores them, and selects the best one.

    public Optional<AllocationPolicy.DispatchPlan<Location>> dispatch(Incident incident, List<Unit> units) {
        Objects.requireNonNull(incident, "incident");
        Objects.requireNonNull(units, "units");

        List<AllocationPolicy.Candidate<Location>> candidates = new ArrayList<>();
        for (Unit unit : units) {
            if (unit.status() != Status.AVAILABLE) continue;
            var pathOpt = router.shortestPath(graph, unit.currentLocation(), incident.location());
            if (pathOpt.isEmpty()) continue;

            double severityScore = severityScore(incident);
            double typePenalty = typePenalty(unit.type(), incident.type());
            candidates.add(new AllocationPolicy.Candidate<>(unit, pathOpt.get(), severityScore, typePenalty));
        }
        return allocator.chooseBest(new AllocationPolicy.ScoredCandidates<>(candidates));
    }

    private double severityScore(Incident incident) {
        return switch (incident.severity()) {
            case CRITICAL -> 4.0;
            case HIGH -> 3.0;
            case MEDIUM -> 2.0;
            case LOW -> 1.0;
        };
    }

    private double typePenalty(UnitType unitType, IncidentType incidentType) {
        Map<IncidentType, Double> penalties = typePenaltyMatrix.apply(unitType);
        if (penalties == null) return 1.0;
        return penalties.getOrDefault(incidentType, 1.0);
    }
}


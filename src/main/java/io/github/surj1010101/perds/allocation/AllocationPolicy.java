package io.github.surj1010101.perds.allocation;

import io.github.surj1010101.perds.algorithms.PathResult;
import io.github.surj1010101.perds.domain.Unit;

import java.util.List;
import java.util.Optional;

/**
 * this for picking which unit should respond to an incident
 */
public interface AllocationPolicy<N> {

    /**
     * chooses the best unit from available candidates
     */
    Optional<DispatchPlan<N>> chooseBest(ScoredCandidates<N> candidates);

    // holds the dispatch decision like which unit, what route, and other things
    record DispatchPlan<N>(Unit unit, List<N> route, double etaMinutes) {}

    // this is wrapper for all candidates being considered
    record ScoredCandidates<N>(List<Candidate<N>> candidates) {}

    // a single candidate with its path and scoring factors
    record Candidate<N>(Unit unit, PathResult<N> path, double severityScore, double typePenalty) {}
}


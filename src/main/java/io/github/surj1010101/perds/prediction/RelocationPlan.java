package io.github.surj1010101.perds.prediction;

import io.github.surj1010101.perds.domain.Unit;

import java.util.List;

/**move for unit to a hotspot region.*/
public record RelocationPlan<N>(Unit unit, N targetNode, List<N> route, double etaMinutes) {}


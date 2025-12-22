package io.github.surj1010101.perds.dispatcher;

import io.github.surj1010101.perds.allocation.AllocationPolicy;
import io.github.surj1010101.perds.domain.Incident;
import io.github.surj1010101.perds.domain.Unit;

import java.util.Collection;
import java.util.Optional;

/**
 *Interface for dispatching emergency response units to incidents.
 */
public interface Dispatcher<N> {

    /**
     * Find the best unit to dispatch for the given incident.
     * @param incident the incident requiring response
     * @param availableUnits collection of units available for dispatch
     * @return dispatch plan if a suitable unit is found
     */
    Optional<AllocationPolicy.DispatchPlan<N>> dispatch(Incident incident, Collection<Unit> availableUnits);
}


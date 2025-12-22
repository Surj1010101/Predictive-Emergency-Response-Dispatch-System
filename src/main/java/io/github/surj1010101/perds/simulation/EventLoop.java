package io.github.surj1010101.perds.simulation;

import io.github.surj1010101.perds.allocation.AllocationPolicy;
import io.github.surj1010101.perds.allocation.DispatchService;
import io.github.surj1010101.perds.domain.Incident;
import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.domain.Status;
import io.github.surj1010101.perds.domain.Unit;
import io.github.surj1010101.perds.graph.Graph;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Runs an event-based simulation with dynamic.
 * It processes events in time order and handles:
 * -Sending units when incidents are reported
 * -Reassigning units when they become available
 * -recalculating routes when the network changes
 * -units based on priority
 */

public class EventLoop<N> {
    private final PriorityQueue<Event<N>> eventQueue;
    private final DispatchService dispatcher;
    private final Graph<Location> graph;
    private final List<Unit> allUnits;
    private final List<Incident> pendingIncidents;
    private final Map<String, AllocationPolicy.DispatchPlan<Location>> activeDispatches;
    private Instant currentTime;

    public EventLoop(DispatchService dispatcher, Graph<Location> graph, List<Unit> units) {
        this.eventQueue = new PriorityQueue<>();
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
        this.graph = Objects.requireNonNull(graph, "graph");
        this.allUnits = new ArrayList<>(Objects.requireNonNull(units, "units"));
        this.pendingIncidents = new ArrayList<>();
        this.activeDispatches = new HashMap<>();
        this.currentTime = Instant.now();
    }

    /**
     * Add an event to the queue.
     */
    public void scheduleEvent(Event<N> event) {
        eventQueue.add(Objects.requireNonNull(event, "event"));
    }

    /**
     *process all events until queue is empty.
     */
    public void run() {
        while (!eventQueue.isEmpty()) {
            Event<N> event = eventQueue.poll();
            currentTime = event.time();
            processEvent(event);
        }
    }

    /**
     *process next N events for simulation).
     */
    public void step(int count) {
        for (int i = 0; i < count && !eventQueue.isEmpty(); i++) {
            Event<N> event = eventQueue.poll();
            currentTime = event.time();
            processEvent(event);
        }
    }

    private void processEvent(Event<N> event) {
        if (event instanceof IncidentReported reported) {
            handleIncidentReported(reported);
        } else if (event instanceof UnitFreed freed) {
            handleUnitFreed(freed);
        } else if (event instanceof RouteUpdated updated) {
            handleRouteUpdated(updated);
        }
    }

    private void handleIncidentReported(IncidentReported event) {
        Incident incident = event.incident();
        incident.setStatus(Status.NEW);

        //try to dispatch immediately
        Optional<AllocationPolicy.DispatchPlan<Location>> planOpt =
                dispatcher.dispatch(incident, getAvailableUnits());

        if (planOpt.isPresent()) {
            AllocationPolicy.DispatchPlan<Location> plan = planOpt.get();
            assignUnit(incident, plan);
        } else {
            //no units available than queue for later
            pendingIncidents.add(incident);
            System.out.printf("[%s] Incident %s queued (no units available)%n",
                            currentTime, incident.id());
        }
    }

    private void handleUnitFreed(UnitFreed event) {
        Unit unit = event.unit();
        Incident completed = event.completedIncident();


        unit.setStatus(Status.AVAILABLE);
        completed.setStatus(Status.RESOLVED);
        activeDispatches.remove(completed.id());

        System.out.printf("[%s] Unit %s freed from incident %s%n",
                        currentTime, unit.id(), completed.id());

        reassignPendingIncidents();
    }

    private void handleRouteUpdated(RouteUpdated event) {
        //update graph weights
        graph.updateEdgeWeight(event.from(), event.to(), event.newWeight());

        System.out.printf("[%s] Route updated: %s → %s (travelTime: %.1f → %.1f)%n",
                        currentTime, event.from().name(), event.to().name(),
                        event.oldWeight() != null ? event.oldWeight().travelTime() : 0.0,
                        event.newWeight().travelTime());

        //recalculate affected active dispatches
        recalculateAffectedDispatches(event.from(), event.to());

        //Rechecking pending incidents because new routes maybe faster.
        reassignPendingIncidents();
    }

    private void reassignPendingIncidents() {
        if (pendingIncidents.isEmpty()) return;

        List<Unit> available = getAvailableUnits();
        if (available.isEmpty()) return;


        List<Incident> assigned = new ArrayList<>();
        pendingIncidents.sort(Comparator.comparing(Incident::severity));

        for (Incident incident : pendingIncidents) {
            if (available.isEmpty()) break;

            Optional<AllocationPolicy.DispatchPlan<Location>> planOpt =
                    dispatcher.dispatch(incident, available);

            if (planOpt.isPresent()) {
                AllocationPolicy.DispatchPlan<Location> plan = planOpt.get();
                assignUnit(incident, plan);
                available.remove(plan.unit());
                assigned.add(incident);
            }
        }

        pendingIncidents.removeAll(assigned);
    }

    private void recalculateAffectedDispatches(Location from, Location to) {
        //for each active dispatch .checks if route passes through edge
        for (Map.Entry<String, AllocationPolicy.DispatchPlan<Location>> entry :
                activeDispatches.entrySet()) {

            AllocationPolicy.DispatchPlan<Location> plan = entry.getValue();
            List<Location> route = plan.route();

            // Check if route has the updated edge
            for (int i = 0; i < route.size() - 1; i++) {
                if (route.get(i).equals(from) && route.get(i + 1).equals(to)) {
                    System.out.printf("[%s] Active dispatch %s affected by route change%n",
                                    currentTime, entry.getKey());
                    break;
                }
            }
        }
    }

    private void assignUnit(Incident incident, AllocationPolicy.DispatchPlan<Location> plan) {
        plan.unit().setStatus(Status.BUSY);
        incident.setStatus(Status.ACTIVE);
        activeDispatches.put(incident.id(), plan);

        System.out.printf("[%s] Dispatched %s to %s (ETA: %.1f min, route: %d hops)%n",
                        currentTime, plan.unit().id(), incident.id(),
                        plan.etaMinutes(), plan.route().size() - 1);
    }

    private List<Unit> getAvailableUnits() {
        return allUnits.stream()
                .filter(u -> u.status() == Status.AVAILABLE)
                .collect(Collectors.toList());
    }

    public Instant currentTime() {
        return currentTime;
    }

    public int pendingIncidentCount() {
        return pendingIncidents.size();
    }

    public int activeDispatchCount() {
        return activeDispatches.size();
    }

    public boolean hasMoreEvents() {
        return !eventQueue.isEmpty();
    }
}

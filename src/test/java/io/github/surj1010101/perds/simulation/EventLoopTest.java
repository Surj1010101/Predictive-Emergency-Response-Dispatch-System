package io.github.surj1010101.perds.simulation;

import io.github.surj1010101.perds.algorithms.AStar;
import io.github.surj1010101.perds.allocation.DispatchService;
import io.github.surj1010101.perds.allocation.MultiCriteriaAllocator;
import io.github.surj1010101.perds.allocation.TypeMatching;
import io.github.surj1010101.perds.domain.*;
import io.github.surj1010101.perds.graph.MutableWeightedGraph;
import io.github.surj1010101.perds.graph.Weights;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 *tests dynamic,scenarios in the event loop.
 */
class EventLoopTest {

    private MutableWeightedGraph<Location> graph;
    private Location dispatchCenter;
    private Location incidentSite1;
    private Location incidentSite2;
    private Unit ambulance;
    private Unit fireTruck;
    private EventLoop eventLoop;

    @BeforeEach
    void setup() {
        //graph
        graph = new MutableWeightedGraph<>();
        dispatchCenter = new Location("DC-1", "Dispatch Center", NodeType.DISPATCH_CENTER, 51.5, -0.1);
        incidentSite1 = new Location("INC-1", "Incident Site 1", NodeType.INCIDENT_SITE, 51.52, -0.12);
        incidentSite2 = new Location("INC-2", "Incident Site 2", NodeType.INCIDENT_SITE, 51.48, -0.08);

        graph.addEdge(dispatchCenter, incidentSite1, Weights.of(3.0, 10.0, 1.0));
        graph.addEdge(dispatchCenter, incidentSite2, Weights.of(4.0, 12.0, 1.0));

        //units
        ambulance = new Unit("AMB-1", UnitType.AMBULANCE, dispatchCenter);
        ambulance.setStatus(Status.AVAILABLE);

        fireTruck = new Unit("FIRE-1", UnitType.FIRE_TRUCK, dispatchCenter);
        fireTruck.setStatus(Status.AVAILABLE);

        //Created dispatcher
        var allocator = new MultiCriteriaAllocator<Location>(1.0, 1.0, 0.5);
        var router = new AStar(60.0); // 60 km/h avg speed
        var dispatcher = new DispatchService(graph, router, allocator, TypeMatching.defaultPenaltyMatrix());

        //event loop
        eventLoop = new EventLoop(dispatcher, graph, List.of(ambulance, fireTruck));
    }

    @Test
    void incidentReported_dispatchesAvailableUnit() {
        Instant t0 = Instant.parse("2025-12-19T10:00:00Z");
        Incident incident = new Incident("INC-001", IncidentType.MEDICAL, Severity.HIGH,
                                        incidentSite1, t0);

        eventLoop.scheduleEvent(new IncidentReported(t0, incident));
        eventLoop.run();

        //ambulance should be dispatched
        assertEquals(Status.BUSY, ambulance.status());
        assertEquals(Status.ACTIVE, incident.status());
        assertEquals(1, eventLoop.activeDispatchCount());
    }

    @Test
    void unitFreed_reassignsPendingIncident() {
        Instant t0 = Instant.parse("2025-12-19T10:00:00Z");
        Instant t1 = t0.plusSeconds(60);
        Instant t2 = t1.plusSeconds(60);

        // Created two incidents
        Incident incident1 = new Incident("INC-001", IncidentType.MEDICAL, Severity.CRITICAL,
                                         incidentSite1, t0);
        Incident incident2 = new Incident("INC-002", IncidentType.MEDICAL, Severity.HIGH,
                                         incidentSite2, t1);

        //only ambulance available
        fireTruck.setStatus(Status.UNAVAILABLE);

        //schedule events
        eventLoop.scheduleEvent(new IncidentReported(t0, incident1));
        eventLoop.scheduleEvent(new IncidentReported(t1, incident2));
        eventLoop.scheduleEvent(new UnitFreed(t2, ambulance, incident1));

        eventLoop.run();

        //after unit freed, should reassign to pending incident
        assertEquals(Status.BUSY, ambulance.status());
        assertEquals(Status.RESOLVED, incident1.status());
        assertEquals(Status.ACTIVE, incident2.status());
        assertEquals(0, eventLoop.pendingIncidentCount());
    }

    @Test
    void routeUpdated_recalculatesAffectedPaths() {
        Instant t0 = Instant.parse("2025-12-19T10:00:00Z");
        Instant t1 = t0.plusSeconds(30);

        Incident incident = new Incident("INC-001", IncidentType.FIRE, Severity.HIGH,
                                        incidentSite1, t0);

        //incident and then route update changing traffic)
        eventLoop.scheduleEvent(new IncidentReported(t0, incident));

        Weights oldWeight = graph.getWeight(dispatchCenter, incidentSite1);
        Weights newWeight = Weights.of(3.0, 30.0, 2.0); // traffic congestion
        eventLoop.scheduleEvent(new RouteUpdated(t1, dispatchCenter, incidentSite1,
                                                oldWeight, newWeight));

        eventLoop.run();

        // verify graph updated
        assertEquals(30.0, graph.getWeight(dispatchCenter, incidentSite1).travelTime());
    }

    @Test
    void noPendingIncidents_whenNoUnitsAvailable() {
        Instant t0 = Instant.parse("2025-12-19T10:00:00Z");

        // mark all units busy
        ambulance.setStatus(Status.BUSY);
        fireTruck.setStatus(Status.BUSY);

        Incident incident = new Incident("INC-001", IncidentType.MEDICAL, Severity.CRITICAL,
                                        incidentSite1, t0);

        eventLoop.scheduleEvent(new IncidentReported(t0, incident));
        eventLoop.run();

        //incident should be pending
        assertEquals(1, eventLoop.pendingIncidentCount());
        assertEquals(Status.NEW, incident.status());
    }

    @Test
    void eventProcessingOrder_respectsTimestamp() {
        Instant t0 = Instant.parse("2025-12-19T10:00:00Z");
        Instant t1 = t0.plusSeconds(10);
        Instant t2 = t0.plusSeconds(5); // Earlier than t1

        Incident inc1 = new Incident("INC-001", IncidentType.MEDICAL, Severity.LOW,
                                    incidentSite1, t0);
        Incident inc2 = new Incident("INC-002", IncidentType.FIRE, Severity.CRITICAL,
                                    incidentSite2, t2);

        //out of order
        eventLoop.scheduleEvent(new IncidentReported(t1, inc1));
        eventLoop.scheduleEvent(new IncidentReported(t2, inc2));

        //process one event
        eventLoop.step(1);

        // Should process test2 first
        assertEquals(Status.ACTIVE, inc2.status());
        assertEquals(Status.NEW, inc1.status());
    }
}


package io.github.surj1010101.perds.graph;

import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.domain.NodeType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class MutableWeightedGraphTest {

    private static Location cityA() { return new Location("CITY-A", "City A", NodeType.CITY, 51.50, -0.12); }
    private static Location cityB() { return new Location("CITY-B", "City B", NodeType.CITY, 53.48, -2.24); }
    private static Location dispatch() { return new Location("DSP-1", "Dispatch-1", NodeType.DISPATCH_CENTER, 51.51, -0.13); }
    private static Location incident() { return new Location("INC-1001", "Incident-1001", NodeType.INCIDENT_SITE, 51.52, -0.10); }

    @Test
    void addEdge_thenGetWeight() {
        var g = new MutableWeightedGraph<Location>();
        var a = cityA();
        var b = cityB();

        g.addEdge(a, b, Weights.of(320.0, 240.0, 3.0));
        var w = g.getWeight(a, b);

        assertNotNull(w, "edge weight should exist");
        assertEquals(320.0, w.distance(), 1e-9);
        assertEquals(240.0, w.travelTime(), 1e-9);
        assertEquals(3.0,   w.resourceCost(), 1e-9);
    }

    @Test
    void updateEdgeWeight_overwritesExisting() {
        var g = new MutableWeightedGraph<Location>();
        var a = cityA();
        var inc = incident();

        g.addEdge(a, inc, Weights.of(2.0, 5.0, 0.5));
        assertEquals(5.0, g.getWeight(a, inc).travelTime(), 1e-9);

        // simulate congestion
        g.updateEdgeWeight(a, inc, Weights.of(2.0, 18.0, 0.5));
        assertEquals(18.0, g.getWeight(a, inc).travelTime(), 1e-9);
    }

    @Test
    void removeNode_purgesInboundEdges() {
        var g = new MutableWeightedGraph<Location>();
        var a = cityA();
        var inc = incident();

        g.addEdge(a, inc, Weights.of(2.0, 5.0, 0.5));
        assertNotNull(g.getWeight(a, inc));

        // incident resolves; remove node
        assertTrue(g.removeNode(inc), "node should be removed");
        assertNull(g.getWeight(a, inc), "inbound edges to removed node must be removed");
        assertTrue(g.neighborsOf(a).isEmpty(), "no neighbors after removal");
    }

    @Test
    void neighborsReflectGraph() {
        var g = new MutableWeightedGraph<Location>();
        var d = dispatch();
        var a = cityA();
        var b = cityB();

        g.addEdge(d, a, Weights.of(5.0, 12.0, 1.0));
        g.addEdge(a, b, Weights.of(320.0, 240.0, 3.0));

        assertEquals(1, g.neighborsOf(d).size());
        assertTrue(g.neighborsOf(d).contains(a));
        assertEquals(1, g.neighborsOf(a).size());
        assertTrue(g.neighborsOf(a).contains(b));
        assertTrue(g.neighborsOf(b).isEmpty());
    }
}

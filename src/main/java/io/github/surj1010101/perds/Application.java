package io.github.surj1010101.perds;

import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.domain.NodeType;
import io.github.surj1010101.perds.graph.MutableWeightedGraph;
import io.github.surj1010101.perds.graph.Weights;

public final class Application {
    public static void main(String[] args) {
        var g = new MutableWeightedGraph<Location>();
        var a = new Location("CITY-A","City A", NodeType.CITY,51.50,-0.12);
        var inc = new Location("INC-1001","Incident", NodeType.INCIDENT_SITE,51.52,-0.10);

        g.addEdge(a, inc, Weights.of(2.0,5.0,0.5));
        g.updateEdgeWeight(a, inc, Weights.of(2.0,18.0,0.5));
        System.out.println("Updated weight: " + g.getWeight(a, inc));
    }
}


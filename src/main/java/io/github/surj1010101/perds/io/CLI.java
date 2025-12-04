package io.github.surj1010101.perds.io;

import io.github.surj1010101.perds.domain.Location;
import io.github.surj1010101.perds.domain.NodeType;
import io.github.surj1010101.perds.graph.MutableWeightedGraph;
import io.github.surj1010101.perds.graph.Weights;

import java.util.Scanner;
 public final class CLI {

     private CLI() {

         public static void demo() {
             var graph = new MutableWeightedGraph<Location>();

             //nodes(city to distpatch to incident)
             var cityA = new Location("CITY-A", "City A", NodeType.CITY, 51.50, -0.12);
             var cityB = new Location("CITY-B", "City B", NodeType.CITY, 53.48, -2.24);
             var dispatch = new Location("DSP-1", "Dispatch-1", NodeType.DISPATCH_CENTRE, 51.51, -0.13);
             var incident = new Location("INC-1001", "Incident-1001", NodeType.INCIDENT_SITE, 51.52, -0.10);

             //NETWORK EDGES
             graph.addEdge(dispatch, cityA, Weights.of(5.0, 12.0, 1.0));
             graph.addEdge(cityA, cityB, Weights.of(320.0, 240.0, 3.0));
             graph.addEdge(cityA, incident, Weights.of(2.0, 5.0, 0.5));

             //Dynamic updates
             System.out.println("Before crowded: cityA -> incident = " + graph.getWeight(cityA, incident));
             System.out.println("Crowded occurs... updating travel time only.");
             graph.updateEdgeWeight(cityA, incident, Weights.of(2.0, 18.0, 0.5));
             System.out.println("After crowded:  cityA -> incident = " + graph.getWeight(cityA, incident));

             //removing incdent after resolved
             System.out.println("Removing resolved incident node...");
             graph.removeNode(incident);
             System.out.println("Neighbors of cityA after removal: " + graph.neighborsOf(cityA));

         }
     }
 }



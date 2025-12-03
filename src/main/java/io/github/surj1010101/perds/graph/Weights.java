package io.github.surj1010101.perds.graph;
//distance=km
//travelTime=minutes
//resourceCost(abstract score:higher = worse
//i will need to keep it immutable so that noticing bugs in dynamic updates.

public record Weights(double distance, double travelTime, double resourceCost) {

    public static Weights of(double distance, double travelMinutes, double resourceCost) {
        if (distance < 0 || travelMinutes < 0 || resourceCost < 0) {
            throw new IllegalArgumentException("Weights must be non-negative.");
        }
        return new Weights(distance, travelMinutes, resourceCost);
    }

}




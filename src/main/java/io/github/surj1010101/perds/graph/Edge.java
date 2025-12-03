package io.github.surj1010101.perds.graph;

import java.util.Objects;

//directed edge with weights

public record Edge<N>(N to, Weights weights) {

    public Edge {
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(weights, "weights");
    }

    public Weights weight() {
        return weights;
    }
}

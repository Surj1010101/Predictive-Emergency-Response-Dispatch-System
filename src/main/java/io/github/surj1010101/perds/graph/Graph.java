package io.github.surj1010101.perds.graph;

public interface Graph<N> {

    void addNode(N node);

    boolean removeNode(N node);

    void addEdge(N from, N to, Weights weight);

    void updateEdgeWeight(N from, N to, Weights newWeight);

    Weights getWeight(N from, N to);

    java.util.List<N> neighborsOf(N node);
}

package io.github.surj1010101.perds.prediction;

/**
 * A ranked hotspot result. Higher score means more predicted demand.
 */
public record Hotspot<R>(R region, double score) {}


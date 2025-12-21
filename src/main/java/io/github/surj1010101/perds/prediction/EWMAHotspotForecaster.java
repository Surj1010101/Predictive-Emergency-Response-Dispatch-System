package io.github.surj1010101.perds.prediction;

import java.util.*;
//EWMA=exponentially Weighted Moving Average
/**
 * Forecasts demand per region using EWMA:
 * next = alpha  currentCount + (1 - alpha) previous
 * alpha near 1 =reacts faster
 * alpha near 0 =smoother
 * performance:update O(1), pertick work O(R) for R regions.
 */

public final class EWMAHotspotForecaster<R> implements HotspotForecaster<R> {

    private final double alpha;

    private final Map<R, Integer> windowCounts = new HashMap<>();
    private final Map<R, Double> forecast = new HashMap<>();

    public EWMAHotspotForecaster(double alpha) {
        if (alpha <= 0.0 || alpha >= 1.0) {
            throw new IllegalArgumentException("alpha must be in (0,1).");
        }
        this.alpha = alpha;
    }

    @Override
    public void observeIncident(R region) {
        Objects.requireNonNull(region, "region");
        windowCounts.merge(region, 1, Integer::sum);
        // ensure forecast exists
        forecast.putIfAbsent(region, 0.0);
    }

    @Override
    public void tickWindow() {
        // Update all regions we know about (forecast keys + anything counted this window)
        Set<R> regions = new HashSet<>(forecast.keySet());
        regions.addAll(windowCounts.keySet());

        for (R r : regions) {
            int c = windowCounts.getOrDefault(r, 0);
            double prev = forecast.getOrDefault(r, 0.0);
            double next = alpha * c + (1.0 - alpha) * prev;
            forecast.put(r, next);
        }

        windowCounts.clear();
    }

    @Override
    public List<Hotspot<R>> topK(int k) {
        if (k <= 0) return List.of();
        return forecast.entrySet().stream()
                .map(e -> new Hotspot<>(e.getKey(), e.getValue()))
                .sorted((a, b) -> Double.compare(b.score(), a.score()))
                .limit(k)
                .toList();
    }

    @Override
    public Map<R, Double> forecastSnapshot() {
        return Collections.unmodifiableMap(new HashMap<>(forecast));
    }
}


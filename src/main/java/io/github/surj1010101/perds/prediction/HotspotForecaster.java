package io.github.surj1010101.perds.prediction;

import java.util.List;
import java.util.Map;

/**
 * Forecasts demand per region over time windows.
 */
public interface HotspotForecaster<R> {

    /** Called in when an incident occurs in region R during the current. */
    void observeIncident(R region);

    /** Called at the end of each time */
    void tickWindow();

    /**ranked top k hotspots (highest forecast first.*/
    List<Hotspot<R>> topK(int k);

    /** current forecasts region->forecast score). */
    Map<R, Double> forecastSnapshot();
}


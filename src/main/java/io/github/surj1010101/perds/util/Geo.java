package io.github.surj1010101.perds.util;

/**
 * helper methods for distance and travel time calculations
 */
public final class Geo {
    // lat/lon to km
    private static final double KM_PER_DEGREE = 111.0;

    private Geo() {}

    /**
     * calculates approx distance between two points
     * using coordinate difference (good for nearby locations)
     *
     * @return distance in kilometers
     */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double latDiff = lat2 - lat1;
        double lonDiff = lon2 - lon1;

        // adjust longitude for latitude (gets smaller near poles)
        lonDiff = lonDiff * Math.cos(Math.toRadians(lat1));

        // Pythagorean theorem
        double degrees = Math.sqrt(latDiff * latDiff + lonDiff * lonDiff);
        return degrees * KM_PER_DEGREE;
    }

    /**
     * estimates travel time based on distance and speed
     *
     * @return time in minutes
     */
    public static double etaMinutes(double distanceKm, double kmPerHour) {
        return (distanceKm / kmPerHour) * 60.0;
    }

    /**
     *calculates the great circle distance between two points using the Haversine formula.
     *more accurate than simple coordinate difference,especially for longer distances.
     *
     * @param lat1 latitude of first point in degrees
     * @param lon1 longitude of first point in degrees
     * @param lat2 latitude of second point in degrees
     * @param lon2 longitude of second point in degrees
     * @return distance in kilometers
     */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0; // Earth's radius in kilometers

        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }
}


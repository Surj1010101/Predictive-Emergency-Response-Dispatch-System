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
}


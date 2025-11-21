package io.github.surj1010101.perds.domain;

/**
 * network vertex, with geo coordinates.

 * @param id        globally unique identifier (e.g., "LON-DC-01")
 * @param type      semantic type (CITY, DISPATCH_CENTRE, INCIDENT_SITE)
 * @param latitude  WGS84 latitude (deg)
 * @param longitude WGS84 longitude (deg)
 */
public record Node(String id, NodeType type, double latitude, double longitude) {
    public Node {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        if (type == null) throw new IllegalArgumentException("type must not be null");
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)) {
            throw new IllegalArgumentException("coordinates must be finite");
        }
    }
}


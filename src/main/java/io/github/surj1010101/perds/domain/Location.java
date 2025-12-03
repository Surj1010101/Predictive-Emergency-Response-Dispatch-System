package io.github.surj1010101.perds.domain;

import java.util.Objects;

    public final class Location {
        private final String id;
        private final String name;
        private final NodeType type;
        private final double latitude;
        private final double longitude;

        public Location(String id, String name, NodeType type, double latitude, double longitude) {
            this.id = Objects.requireNonNull(id, "id");
            this.name = Objects.requireNonNull(name, "name");
            this.type = Objects.requireNonNull(type, "type");
            this.latitude = latitude;
            this.longitude = longitude;
        }

        public String id() {
            return id;
        }
        public String name() {
            return name;
        }
        public NodeType type() {
            return type;
        }
        public double latitude() {
            return latitude;
        }
        public double longitude() {
            return longitude;
        }

                @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Location that)) return false;
            return id.equals(that.id);
        }

        @Override public int hashCode() { return id.hashCode(); }
        @Override public String toString() { return "%s[%s]".formatted(name, type); }
    }


}


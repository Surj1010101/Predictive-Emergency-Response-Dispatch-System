# PERDS: Predictive Emergency Response Dispatch System

A Java 21 engine for dispatching emergency units. The road network is a weighted graph whose travel times can change during a run. Units are routed with Dijkstra and A*, incident hotspots are forecast with an exponentially weighted moving average so units can be moved into position early, and a multi-criteria allocator assigns units inside an event-driven simulation loop.

## What's inside

| Package | What it does |
| --- | --- |
| `graph` | Weighted graph with live edge updates (`MutableWeightedGraph`) |
| `algorithms` | Dijkstra, A*, single-source shortest paths and a route cache |
| `prediction` | EWMA hotspot forecaster and the pre-positioner that plans unit moves |
| `allocation` | Multi-criteria allocator and type matching between units and incidents |
| `simulation` | Event loop with incident, route-update and unit-freed events |
| `domain`, `io`, `store` | Core types, the CLI and scenario loading, and an in-memory registry |

## Build and run

You need JDK 21 or newer. The Maven Wrapper is included, so you don't need Maven installed.

Windows:

```
mvnw.cmd clean package
java -jar target\perds-0.1.0.jar
```

macOS or Linux:

```
./mvnw clean package
java -jar target/perds-0.1.0.jar
```

To run only the tests (JUnit 5), use `mvnw.cmd clean test` or `./mvnw clean test`. To build against a newer Java release without editing the POM, add a profile: `-P java22` or `-P java23`.

Coordinates: `io.github.surj1010101:perds:0.1.0`. Entry point: `io.github.surj1010101.perds.Application`.

## Status

Routing, forecasting, allocation and the event loop are in place. The metrics report (`metrics/RunReport`) is still to do.

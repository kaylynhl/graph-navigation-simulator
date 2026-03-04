# Graph Navigation Simulator

A Java graph-navigation simulator where an autonomous diver searches for a ring in a partially observable graph, then exits through a weighted maze while collecting coins.

Originally written for coursework; later revisited and refactored.

## What is interesting here

- Generic Dijkstra implementation with pluggable priority-queue frontier (`ShortestPaths`)
- Priority-queue correctness tests that catch frontier ordering/decrease-key mistakes
- Deterministic seek strategy with ordered heuristic traversal and explicit backtracking
- Scram strategy that guarantees exit safety before optional coin detours
- GUI synchronization hardening around animation waiting

## Build and run

Requirements:

- Java 17+
- Gradle 8+

Commands:

```bash
gradle test
gradle run --args="--nographics -s 12345"
```

The default application entrypoint is `app.SimulatorMain`.

## Tests

Unit tests are in `tests/graph` and run with JUnit 5 via Gradle.

package graph;

import datastructures.PQueue;
import datastructures.SlowPQueue;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Computes and stores shortest paths in a weighted directed graph with nonnegative edge weights.
 * After calling {@link #singleSourceDistances(Object)}, callers can query distances and shortest
 * paths from that source.
 *
 * <p>Complexity with a priority queue having add/extract/change operations in O(PQ):
 * single-source run is O((V + E) * PQ), where V is the number of reached vertices.
 */
public class ShortestPaths<Vertex, Edge> {

    /** Graph model operations. */
    private final WeightedDigraph<Vertex, Edge> graph;

    /** Factory for the frontier implementation, allowing interchangeable queues. */
    private final Supplier<PQueue<Vertex>> frontierFactory;

    /** Best known source-to-vertex distance. */
    private Map<Vertex, Double> distances = Map.of();

    /** Predecessor edge on a best-known shortest path tree. */
    private Map<Vertex, Edge> bestEdges = Map.of();

    /**
     * Creates a shortest-path solver that uses {@link SlowPQueue} for frontier management.
     */
    public ShortestPaths(WeightedDigraph<Vertex, Edge> graph) {
        this(graph, SlowPQueue::new);
    }

    /**
     * Creates a shortest-path solver with an injected frontier implementation.
     */
    public ShortestPaths(
            WeightedDigraph<Vertex, Edge> graph,
            Supplier<PQueue<Vertex>> frontierFactory
    ) {
        this.graph = Objects.requireNonNull(graph, "graph");
        this.frontierFactory = Objects.requireNonNull(frontierFactory, "frontierFactory");
    }

    /**
     * Computes shortest distances from {@code source} to every reachable vertex.
     */
    public void singleSourceDistances(Vertex source) {
        PQueue<Vertex> frontier = frontierFactory.get();
        distances = new HashMap<>();
        bestEdges = new HashMap<>();

        Map<Vertex, Double> frontierPriorities = new HashMap<>();
        Set<Vertex> settled = new HashSet<>();

        frontier.add(source, 0.0);
        frontierPriorities.put(source, 0.0);
        distances.put(source, 0.0);

        while (!frontier.isEmpty()) {
            Vertex current = frontier.extractMin();
            frontierPriorities.remove(current);

            if (!settled.add(current)) {
                continue;
            }

            double currentDistance = distances.get(current);
            for (Edge edge : graph.outgoingEdges(current)) {
                Vertex neighbor = graph.dest(edge);
                if (settled.contains(neighbor)) {
                    continue;
                }

                double candidateDistance = currentDistance + graph.weight(edge);
                Double knownDistance = distances.get(neighbor);
                if (knownDistance != null && candidateDistance >= knownDistance) {
                    continue;
                }

                distances.put(neighbor, candidateDistance);
                bestEdges.put(neighbor, edge);

                Double oldPriority = frontierPriorities.get(neighbor);
                if (oldPriority == null) {
                    frontier.add(neighbor, candidateDistance);
                } else {
                    frontier.changePriority(neighbor, candidateDistance);
                }
                frontierPriorities.put(neighbor, candidateDistance);
            }
        }
    }

    /**
     * Returns the distance from the most recent source to {@code v}.
     */
    public double getDistance(Vertex v) {
        assert !distances.isEmpty() : "Must run singleSourceDistances() first";
        Double d = distances.get(v);
        assert d != null : "v not reachable from source";
        return d;
    }

    /**
     * Returns whether {@code v} is reachable from the most recent source.
     */
    public boolean hasPath(Vertex v) {
        assert !distances.isEmpty() : "Must run singleSourceDistances() first";
        return distances.containsKey(v);
    }

    /**
     * Returns the shortest path from the most recent source to {@code target}.
     */
    public List<Edge> bestPath(Vertex target) {
        assert !distances.isEmpty() : "Must run singleSourceDistances() first";
        assert distances.containsKey(target) : "target not reachable from source";

        LinkedList<Edge> path = new LinkedList<>();
        Vertex v = target;
        while (true) {
            Edge edge = bestEdges.get(v);
            if (edge == null) {
                break;
            }
            path.addFirst(edge);
            v = graph.source(edge);
        }
        return path;
    }
}

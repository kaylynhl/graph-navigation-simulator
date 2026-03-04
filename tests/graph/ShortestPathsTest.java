package graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

public class ShortestPathsTest {

    /**
     * The graph example from lecture notes.
     */
    static final String[] vertices1 = {"a", "b", "c", "d", "e", "f", "g"};
    static final int[][] edges1 = {
            {0, 1, 9}, {0, 2, 14}, {0, 3, 15},
            {1, 4, 23},
            {2, 4, 17}, {2, 3, 5}, {2, 5, 30},
            {3, 5, 20}, {3, 6, 37},
            {4, 5, 3}, {4, 6, 20},
            {5, 6, 16}
    };

    static class TestGraph implements WeightedDigraph<String, int[]> {

        private final String[] vertices;
        private final Map<String, Set<int[]>> outgoing;

        TestGraph(String[] vertices, int[][] edges) {
            this.vertices = vertices;
            this.outgoing = new LinkedHashMap<>();
            for (String v : vertices) {
                outgoing.put(v, new LinkedHashSet<>());
            }
            for (int[] edge : edges) {
                outgoing.get(vertices[edge[0]]).add(edge);
            }
        }

        @Override
        public Iterable<int[]> outgoingEdges(String vertex) {
            return outgoing.get(vertex);
        }

        @Override
        public String source(int[] edge) {
            return vertices[edge[0]];
        }

        @Override
        public String dest(int[] edge) {
            return vertices[edge[1]];
        }

        @Override
        public double weight(int[] edge) {
            return edge[2];
        }
    }

    static TestGraph testGraph1() {
        return new TestGraph(vertices1, edges1);
    }

    @Test
    void lectureNotesTest() {
        TestGraph graph = testGraph1();
        ShortestPaths<String, int[]> ssp = new ShortestPaths<>(graph);
        ssp.singleSourceDistances("a");
        assertEquals(50, ssp.getDistance("g"));

        StringBuilder sb = new StringBuilder();
        sb.append("best path:");
        for (int[] edge : ssp.bestPath("g")) {
            sb.append(" ").append(vertices1[edge[0]]);
        }
        sb.append(" g");
        assertEquals("best path: a c e f g", sb.toString());
    }

    @Test
    void tiesChooseFirstEncounteredPath() {
        String[] vertices = {"a", "b", "c", "d", "e"};
        int[][] edges = {
                {0, 1, 3}, {0, 2, 3}, {0, 3, 5},
                {1, 4, 1},
                {2, 4, 1},
                {3, 4, 2}
        };

        ShortestPaths<String, int[]> ssp = new ShortestPaths<>(new TestGraph(vertices, edges));
        ssp.singleSourceDistances("a");

        assertEquals(4, ssp.getDistance("e"));

        StringBuilder sb = new StringBuilder();
        sb.append("best path:");
        for (int[] edge : ssp.bestPath("e")) {
            sb.append(" ").append(vertices[edge[0]]);
        }
        sb.append(" e");
        assertEquals("best path: a b e", sb.toString());
    }

    @Test
    void handlesCycles() {
        String[] vertices = {"a", "b", "c", "d"};
        int[][] edges = {
                {0, 1, 3},
                {1, 2, 6},
                {2, 3, 10},
                {3, 0, 2}, {3, 1, 5}
        };

        ShortestPaths<String, int[]> ssp = new ShortestPaths<>(new TestGraph(vertices, edges));
        ssp.singleSourceDistances("a");

        assertEquals(19, ssp.getDistance("d"));
    }

    @Test
    void requiresFrontierReprioritizationToBeCorrect() {
        String[] vertices = {"a", "b", "c", "d"};
        int[][] edges = {
                {0, 1, 10},
                {0, 2, 1},
                {2, 1, 1},
                {1, 3, 1},
                {2, 3, 100}
        };

        ShortestPaths<String, int[]> ssp = new ShortestPaths<>(new TestGraph(vertices, edges));
        ssp.singleSourceDistances("a");

        assertEquals(2, ssp.getDistance("b"));
        assertEquals(3, ssp.getDistance("d"));
    }

    @Test
    void sourceToSourcePathIsEmpty() {
        String[] vertices = {"a", "b"};
        int[][] edges = {{0, 1, 4}};

        ShortestPaths<String, int[]> ssp = new ShortestPaths<>(new TestGraph(vertices, edges));
        ssp.singleSourceDistances("a");

        assertEquals(0, ssp.getDistance("a"));
        assertTrue(ssp.bestPath("a").isEmpty());
    }
}

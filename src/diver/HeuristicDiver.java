package diver;

import game.Edge;
import game.Maze;
import game.Node;
import game.NodeStatus;
import game.ScramState;
import game.SeekState;
import graph.ShortestPaths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A heuristic {@link SewerDiver} implementation.
 */
public class HeuristicDiver implements SewerDiver {

    @Override
    public void seek(SeekState state) {
        seekDepthFirst(state, new HashSet<>());
    }

    private boolean seekDepthFirst(SeekState state, Set<Long> visited) {
        long current = state.currentLocation();
        if (state.distanceToRing() == 0) {
            return true;
        }

        visited.add(current);
        List<NodeStatus> neighbors = new ArrayList<>(state.neighbors());
        neighbors.sort(
                Comparator.comparingInt(NodeStatus::getDistanceToRing)
                        .thenComparingLong(NodeStatus::getId));

        for (NodeStatus neighbor : neighbors) {
            long next = neighbor.getId();
            if (visited.contains(next)) {
                continue;
            }

            state.moveTo(next);
            if (seekDepthFirst(state, visited)) {
                return true;
            }
            state.moveTo(current);
        }

        return false;
    }

    @Override
    public void scram(ScramState state) {
        Maze maze = new Maze(new HashSet<>(state.allNodes()));

        while (!state.currentNode().equals(state.exit())) {
            ShortestPaths<Node, Edge> fromCurrent = new ShortestPaths<>(maze);
            fromCurrent.singleSourceDistances(state.currentNode());

            List<Edge> exitPath = fromCurrent.bestPath(state.exit());
            int distanceToExit = (int) fromCurrent.getDistance(state.exit());
            Node detourTarget = chooseSafeCoinTarget(state, maze, fromCurrent, distanceToExit);

            if (detourTarget == null) {
                followPath(state, exitPath);
                return;
            }

            List<Edge> detourPath = fromCurrent.bestPath(detourTarget);
            followPath(state, detourPath);
        }
    }

    private static Node chooseSafeCoinTarget(
            ScramState state,
            Maze maze,
            ShortestPaths<Node, Edge> fromCurrent,
            int distanceToExit
    ) {
        Node bestNode = null;
        double bestScore = 0.0;

        for (Node candidate : state.allNodes()) {
            int coins = candidate.getTile().coins();
            if (coins <= 0 || candidate.equals(state.currentNode())) {
                continue;
            }

            ShortestPaths<Node, Edge> fromCandidate = new ShortestPaths<>(maze);
            if (!fromCurrent.hasPath(candidate)) {
                continue;
            }

            double toCandidate = fromCurrent.getDistance(candidate);
            fromCandidate.singleSourceDistances(candidate);
            if (!fromCandidate.hasPath(state.exit())) {
                continue;
            }

            double candidateToExit = fromCandidate.getDistance(state.exit());
            double totalCost = toCandidate + candidateToExit;
            if (totalCost > state.stepsToGo()) {
                continue;
            }

            double extraCost = Math.max(1.0, totalCost - distanceToExit);
            double score = coins / extraCost;

            if (score > bestScore) {
                bestScore = score;
                bestNode = candidate;
            }
        }

        return bestNode;
    }

    private static void followPath(ScramState state, List<Edge> path) {
        for (Edge edge : path) {
            state.moveTo(edge.destination());
        }
    }
}

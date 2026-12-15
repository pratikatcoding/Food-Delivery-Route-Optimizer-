package com.foodroute;

import java.util.*;

/**
 * Dijkstra shortest-path implementation.
 * HashMaps store distances and parents; PriorityQueue supplies the min-heap.
 */
public final class RouteOptimizer {
    private final Graph graph;

    public RouteOptimizer(Graph graph) {
        this.graph = Objects.requireNonNull(graph, "Graph cannot be null.");
    }

    public RouteResult findShortestPath(String source, String destination) {
        if (!graph.contains(source)) throw new IllegalArgumentException("Source location does not exist.");
        if (!graph.contains(destination)) throw new IllegalArgumentException("Destination location does not exist.");

        Map<String, Integer> distance = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        PriorityQueue<HeapNode> minHeap = new PriorityQueue<>();

        for (String location : graph.getLocations()) {
            distance.put(location, Integer.MAX_VALUE);
        }
        distance.put(source, 0);
        minHeap.offer(new HeapNode(source, 0));

        int visited = 0;
        while (!minHeap.isEmpty()) {
            HeapNode current = minHeap.poll();
            String u = current.getName();

            // Ignore stale heap entries created before a shorter route was found.
            if (current.getDistance() != distance.get(u)) continue;
            visited++;

            if (u.equals(destination)) break;

            for (Edge edge : graph.getNeighbours(u)) {
                String v = edge.getTo();
                long candidateLong = (long) distance.get(u) + edge.getWeight();
                if (candidateLong < distance.get(v)) {
                    int candidate = (int) candidateLong;
                    distance.put(v, candidate);
                    parent.put(v, u);
                    minHeap.offer(new HeapNode(v, candidate));
                }
            }
        }

        if (distance.get(destination) == Integer.MAX_VALUE) {
            return new RouteResult(Collections.emptyList(), -1, visited);
        }

        LinkedList<String> path = new LinkedList<>();
        String step = destination;
        while (step != null) {
            path.addFirst(step);
            if (step.equals(source)) break;
            step = parent.get(step);
        }
        if (path.isEmpty() || !path.getFirst().equals(source)) {
            return new RouteResult(Collections.emptyList(), -1, visited);
        }
        return new RouteResult(path, distance.get(destination), visited);
    }
}

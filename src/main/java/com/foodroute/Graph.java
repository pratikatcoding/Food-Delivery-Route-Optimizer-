package com.foodroute;

import java.util.*;

/**
 * City road network represented as an adjacency list.
 * Roads are bidirectional and weights represent kilometres.
 */
public final class Graph {
    private final Map<String, List<Edge>> adjacency = new LinkedHashMap<>();

    public void addLocation(String name) {
        String clean = validateName(name);
        adjacency.putIfAbsent(clean, new ArrayList<>());
    }

    public void addRoad(String from, String to, int weight) {
        String a = validateName(from);
        String b = validateName(to);
        if (weight <= 0) throw new IllegalArgumentException("Road distance must be greater than zero.");
        if (a.equalsIgnoreCase(b)) throw new IllegalArgumentException("A road must connect two different locations.");
        addLocation(a);
        addLocation(b);
        removeRoad(a, b);
        adjacency.get(a).add(new Edge(b, weight));
        adjacency.get(b).add(new Edge(a, weight));
    }

    private void removeRoad(String a, String b) {
        adjacency.get(a).removeIf(e -> e.getTo().equals(b));
        adjacency.get(b).removeIf(e -> e.getTo().equals(a));
    }

    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Location name cannot be empty.");
        return name.trim();
    }

    public boolean contains(String name) { return name != null && adjacency.containsKey(name); }
    public Set<String> getLocations() { return Collections.unmodifiableSet(adjacency.keySet()); }

    public List<Edge> getNeighbours(String name) {
        List<Edge> edges = adjacency.get(name);
        return edges == null ? Collections.emptyList() : Collections.unmodifiableList(edges);
    }

    public int getRoadCount() {
        int total = 0;
        for (List<Edge> edges : adjacency.values()) total += edges.size();
        return total / 2;
    }

    public Map<String, List<Edge>> getAdjacencyView() {
        Map<String, List<Edge>> copy = new LinkedHashMap<>();
        for (Map.Entry<String, List<Edge>> entry : adjacency.entrySet()) {
            copy.put(entry.getKey(), Collections.unmodifiableList(entry.getValue()));
        }
        return Collections.unmodifiableMap(copy);
    }
}

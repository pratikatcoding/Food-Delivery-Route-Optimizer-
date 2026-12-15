package com.foodroute;

import java.util.*;

/** Result of a shortest-path query. */
public final class RouteResult {
    private final List<String> path;
    private final int totalDistance;
    private final int visitedNodes;

    public RouteResult(List<String> path, int totalDistance, int visitedNodes) {
        this.path = Collections.unmodifiableList(new ArrayList<>(path));
        this.totalDistance = totalDistance;
        this.visitedNodes = visitedNodes;
    }

    public List<String> getPath() { return path; }
    public int getTotalDistance() { return totalDistance; }
    public int getVisitedNodes() { return visitedNodes; }
    public boolean isReachable() { return !path.isEmpty(); }
}

package com.foodroute;

/** Immutable entry stored in Java's PriorityQueue (a min-heap). */
public final class HeapNode implements Comparable<HeapNode> {
    private final String name;
    private final int distance;

    public HeapNode(String name, int distance) {
        this.name = name;
        this.distance = distance;
    }

    public String getName() { return name; }
    public int getDistance() { return distance; }

    @Override
    public int compareTo(HeapNode other) {
        return Integer.compare(this.distance, other.distance);
    }
}

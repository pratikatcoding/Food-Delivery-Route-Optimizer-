# RoutePilot — Food Delivery Route Optimizer

A Java 11+ desktop application demonstrating Graphs, Dijkstra's shortest-path algorithm,
a Min-Heap (`PriorityQueue`) and `HashMap` for a food-delivery routing problem.

## Features

- Modern Java Swing dashboard with a custom-drawn schematic road network.
- Dijkstra shortest-path calculation between any two locations.
- Graph stored as a `HashMap`-style adjacency list (`LinkedHashMap<String, List<Edge>>`).
- Java `PriorityQueue` used as the min-heap.
- `HashMap` distance and parent tables inside Dijkstra.
- Add locations and add/update bidirectional roads at runtime.
- Route distance, estimated ETA, route stops, visited-node count and activity log.
- Disconnected destination handling and input validation.

## Requirements

- JDK 11 or newer
- Windows, macOS or Linux with a graphical desktop

## Run on Windows

Open Command Prompt in the project root:

```bat
mkdir out
javac -encoding UTF-8 -d out src\main\java\com\foodroute\*.java
java -cp out com.foodroute.Main
```

## Run on macOS / Linux

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/main/java/com/foodroute/*.java
java -cp out com.foodroute.Main
```

## Demo walkthrough

1. Launch the application. A sample city network is loaded automatically.
2. Keep `Restaurant` as pickup and `Customer` as drop-off.
3. Click **OPTIMIZE DELIVERY ROUTE**. The green edges show the selected shortest path.
4. Point out the distance labels on the roads and the route breakdown below the map.
5. Change the destination to `University` and optimize again.
6. Use **Add location** and **Add / update road** to demonstrate graph modification.
7. Explain the data structures:
   - Graph adjacency list: stores each location and its neighbouring roads.
   - `PriorityQueue<HeapNode>`: min-heap ordered by tentative distance.
   - `HashMap<String, Integer>`: best-known distances.
   - `HashMap<String, String>`: parent pointers used to reconstruct the route.

## Algorithm and complexity

For a graph with V vertices and E edges, Dijkstra with a binary min-heap runs in
`O((V + E) log V)` time (commonly expressed as `O(E log V)` for connected sparse graphs)
and the adjacency-list representation requires `O(V + E)` space.

All road weights must be positive. Dijkstra is not suitable for negative edge weights.

The ETA is illustrative, calculated using a fixed average speed of 25 km/h. The map is a
schematic visualization, not a live geographic map or real traffic feed.

## Project structure

```text
Food-Delivery-Route-Optimizer/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── foodroute/
│                   ├── Main.java
│                   ├── Graph.java
│                   ├── Edge.java
│                   ├── HeapNode.java
│                   ├── RouteOptimizer.java
│                   ├── RouteResult.java
│                   └── CityMapPanel.java
├── .gitignore
└── README.md
```

## Suggested GitHub repository description

A Java Swing food delivery route optimization dashboard using Graphs, Dijkstra's algorithm,
PriorityQueue (Min-Heap), and HashMaps to find shortest paths in a weighted city road network.

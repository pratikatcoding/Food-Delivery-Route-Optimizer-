# 3-minute project demonstration

1. Introduce the problem: a delivery partner needs a low-distance route through connected roads.
2. Explain the model: each place is a vertex; each road is a weighted, bidirectional edge.
3. Run Restaurant -> Customer. The green highlighted roads are the shortest route.
4. Read the total kilometres and estimated ETA. Explain that ETA uses a fixed 25 km/h assumption.
5. Change the destination to University and run again.
6. Add a location or road to demonstrate that the graph is editable.
7. Explain Dijkstra:
   - Initialize all distances to infinity; source is zero.
   - Pop the smallest tentative distance from the PriorityQueue min-heap.
   - Relax neighbouring edges and update distance and parent HashMaps.
   - Reconstruct the path by following parent pointers backwards.
8. State complexity: O((V + E) log V) time and O(V + E) graph storage.

Be clear that this is a simulated city network, not live GPS or real-time traffic.

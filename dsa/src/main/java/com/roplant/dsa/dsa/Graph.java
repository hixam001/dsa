package com.roplant.dsa.dsa;

import java.util.*;

public class Graph<T> {

    // Adjacency List: Map Node -> List of Neighbors
    private Map<T, List<T>> map = new HashMap<>();

    public void addVertex(T s) {
        map.putIfAbsent(s, new ArrayList<>());
    }

    public void addEdge(T source, T destination, boolean bidirectional) {
        if (!map.containsKey(source))
            addVertex(source);
        if (!map.containsKey(destination))
            addVertex(destination);

        map.get(source).add(destination);
        if (bidirectional) {
            map.get(destination).add(source);
        }
    }

    // Depth First Search
    public List<T> dfs(T startNode) {
        List<T> visitedOrder = new ArrayList<>();
        Set<T> visited = new HashSet<>();

        dfsUtil(startNode, visited, visitedOrder);

        return visitedOrder;
    }

    private void dfsUtil(T node, Set<T> visited, List<T> result) {
        visited.add(node);
        result.add(node);

        List<T> neighbors = map.get(node);
        if (neighbors != null) {
            for (T neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    dfsUtil(neighbor, visited, result);
                }
            }
        }
    }
}

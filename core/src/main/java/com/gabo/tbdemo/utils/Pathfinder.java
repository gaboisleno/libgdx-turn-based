package com.gabo.tbdemo.utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import com.badlogic.gdx.math.Vector2;
import com.gabo.tbdemo.stages.core.GameManager;

/*
 * algoritmo de Dijkstra 
*/
public class Pathfinder {
    GameManager gameManager;
    int maxDistance = 0;

    public Pathfinder() {
        gameManager = GameManager.getInstance();
    }

    public Pathfinder setGM(GameManager gm) {
        this.gameManager = gm;
        return this;
    }

    public Pathfinder setMaxDistance(int distance) {
        this.maxDistance = distance;
        return this;
    }

    public List<Vector2> getPath(float x, float y, int endX, int endY) {
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingInt(n -> n.cost));
        Map<Vector2, Vector2> cameFrom = new HashMap<>();
        Map<Vector2, Integer> costSoFar = new HashMap<>();

        Vector2 start = new Vector2(x, y);
        Vector2 end = new Vector2(endX, endY);

        queue.add(new Node(start, 0));
        cameFrom.put(start, null);
        costSoFar.put(start, 0);

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            if (current.position.epsilonEquals(end, 0.f)) {
                break; // Reached the end
            }
            for (Vector2 neighbor : getNeighbors(current.position)) {
                int newCost = costSoFar.get(current.position) + 1;
                if (!costSoFar.containsKey(neighbor) || newCost < costSoFar.get(neighbor)) {
                    costSoFar.put(neighbor, newCost);
                    queue.add(new Node(neighbor, newCost));
                    cameFrom.put(neighbor, current.position);
                }
            }
        }
        List<Vector2> path = new ArrayList<>();
        Vector2 step = end;
        while (cameFrom.containsKey(step) && cameFrom.get(step) != null) {
            path.add(0, step); // Se inserta al inicio para formar el camino correcto
            step = cameFrom.get(step);
        }

        return path;
    }

    private List<Vector2> getNeighbors(Vector2 position) {
        List<Vector2> neighbors = new ArrayList<>();
        int[][] directions = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        for (int[] dir : directions) {
            Vector2 neighbor = new Vector2(position.x + dir[0], position.y + dir[1]);
            if (isValidPosition(neighbor) && !gameManager.isCellOccupied(neighbor)) {
                neighbors.add(neighbor);
            }
        }
        return neighbors;
    }

    private boolean isValidPosition(Vector2 pos) {
        return pos.x >= 0 && pos.y >= 0 && pos.x < maxDistance && pos.y < maxDistance;
    }

    public Set<Vector2> getReacheableCells(int startX, int startY, int maxRange) {
        Queue<Node> queue = new LinkedList<>();
        Set<Vector2> visited = new HashSet<>();

        Vector2 start = new Vector2(startX, startY);
        queue.add(new Node(start, 0));
        visited.add(start);

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            if (current.cost >= maxRange)
                continue;

            for (Vector2 neighbor : getNeighbors(current.position)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(new Node(neighbor, current.cost + 1));
                }
            }
        }
        return visited;
    }
}

package com.gabo.tbdemo.utils;

import com.badlogic.gdx.math.Vector2;

public class Node {
    public Vector2 position;
    public int cost;

    public Node(Vector2 position, int cost) {
        this.position = position;
        this.cost = cost;
    }
}

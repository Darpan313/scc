package com.stripe.scc.model;

import java.util.HashMap;
import java.util.Map;

public class Tier {
    int start;
    int end;
    int cost;

    public Tier(int start, int end, int cost) {
        this.start = start;
        this.end = end;
        this.cost = cost;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public int getCost() {
        return cost;
    }
}

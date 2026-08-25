package com.graphhopper.storage;

import com.graphhopper.routing.ev.RoadJunction;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class JunctionNodeDetails {
    public static final JunctionNodeDetails INSTANCE = new JunctionNodeDetails();

    private final Map<Integer, RoadJunction> nodeDetails = new ConcurrentHashMap<>();

    public Map<Integer, RoadJunction> getNodeDetails() {
        return nodeDetails;
    }

    public void put(int nodeId, RoadJunction junction) {
        if (junction != null)
            nodeDetails.put(nodeId, junction);
    }

    public RoadJunction get(int nodeId) {
        return nodeDetails.get(nodeId);
    }

    public void clear() {
        nodeDetails.clear();
    }

    public Map<Integer, RoadJunction> asUnmodifiableMap() {
        return Collections.unmodifiableMap(nodeDetails);
    }
}

package com.graphhopper.routing.ev;

public enum RoadJunction {
    TRAFFIC_SIGNALS,
    STOP,
    UNCONTROLLED_CROSSING,
    ZEBRA_CROSSING;

    public static RoadJunction fromNodeTags(java.util.Map<String, Object> tags) {
        if (tags == null || tags.isEmpty())
            return null;
        Object highway = tags.get("highway");
        if ("traffic_signals".equals(highway))
            return TRAFFIC_SIGNALS;
        if ("stop".equals(highway))
            return STOP;
        Object crossing = tags.get("crossing");
        if ("zebra".equals(crossing) || "marked".equals(crossing))
            return ZEBRA_CROSSING;
        if ("uncontrolled".equals(crossing) || "unmarked".equals(crossing))
            return UNCONTROLLED_CROSSING;
        if ("traffic_signals".equals(crossing))
            return TRAFFIC_SIGNALS;
        return null;
    }
}

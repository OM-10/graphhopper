package com.graphhopper.resources;

public class AccessibilityMeasure {

    private int time;
    private long accessibilityCounter;

    AccessibilityMeasure() {
        this.time = 0;
        this.accessibilityCounter = 0;
    }

    AccessibilityMeasure(int time, long accessibilityCounter) {
        this.time = time;
        this.accessibilityCounter = accessibilityCounter;
    }

    public int getTime() {
        return time;
    }

    public long getAccessibilityCounter() {
        return accessibilityCounter;
    }
}

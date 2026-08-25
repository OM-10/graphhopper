package com.graphhopper.resources;

import java.util.HashMap;
import java.util.Map;

public class AccessibilityDocument {

    private String fromGeoId;

    private Map<Integer, AccessibilityMeasure> measureMap = new HashMap();

    AccessibilityDocument() {
        for(int i = 5; i <= 60; i += 5) {
            measureMap.put(i, new AccessibilityMeasure());
        }
    }

    public String getFromGeoId() {
        return fromGeoId;
    }

    public void setFromGeoId(String fromGeoId) {
        this.fromGeoId = fromGeoId;
    }

    public Map<Integer, AccessibilityMeasure> getMeasureMap() {
        return measureMap;
    }
}

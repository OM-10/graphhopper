package com.graphhopper.resources;

import java.util.HashMap;
import java.util.Map;

public class LTSDocument {

    String fromGeoId;
    private Map<Integer, LTSMeasure> accessibilityLTSmeasureMap = new HashMap();


    LTSDocument() {
        for(int i = 5; i <= 60; i += 5) {
            accessibilityLTSmeasureMap.put(i, new LTSMeasure());
        }
    }

    public String getFromGeoId() {
        return fromGeoId;
    }

    public void setFromGeoId(String fromGeoId) {
        this.fromGeoId = fromGeoId;
    }

    public Map<Integer, LTSMeasure> getAccessibilityLTSmeasureMap() {
        return accessibilityLTSmeasureMap;
    }
}

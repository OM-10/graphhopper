package com.graphhopper.resources;

import java.util.HashMap;
import java.util.Map;

public class CrashDocument {

    private String fromGeoId;

    private Map<Integer, CrashMeasure> measureMap = new HashMap();

    CrashDocument() {
        measureMap.put(15, new CrashMeasure());
        measureMap.put(30, new CrashMeasure());
    }

    public String getFromGeoId() {
        return fromGeoId;
    }

    public void setFromGeoId(String fromGeoId) {
        this.fromGeoId = fromGeoId;
    }

    public Map<Integer, CrashMeasure> getMeasureMap() {
        return measureMap;
    }
}

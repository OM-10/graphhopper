package com.graphhopper.routing.ev;

public class AadtVolume {
    public static final String KEY = "aadt_volume";

    public static DecimalEncodedValue create() {
        return new DecimalEncodedValueImpl(KEY, 24, 0, 1, false, true, false);
    }
}
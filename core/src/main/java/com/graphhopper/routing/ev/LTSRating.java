package com.graphhopper.routing.ev;

public class LTSRating {
    public static final String KEY = "lts";

    public static IntEncodedValue create() {
        return new IntEncodedValueImpl(KEY, 3, false);
    }
}

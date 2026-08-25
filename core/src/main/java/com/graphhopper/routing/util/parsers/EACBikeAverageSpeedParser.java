package com.graphhopper.routing.util.parsers;

import com.graphhopper.routing.ev.*;

public class EACBikeAverageSpeedParser extends BikeCommonAverageSpeedParser {

    public EACBikeAverageSpeedParser(EncodedValueLookup lookup) {
        this(lookup.getDecimalEncodedValue(VehicleSpeed.key("eac")),
                lookup.getEnumEncodedValue(Smoothness.KEY, Smoothness.class),
                lookup.getEnumEncodedValue(BikeNetwork.KEY, RouteNetwork.class));
    }

    protected EACBikeAverageSpeedParser(DecimalEncodedValue speedEnc,
                                        EnumEncodedValue<Smoothness> smoothnessEnc,
                                        EnumEncodedValue<RouteNetwork> bikeRouteEnc) {
        super(speedEnc, smoothnessEnc, bikeRouteEnc);

        setHighwaySpeed("pedestrian", 6);
        setHighwaySpeed("service", 12);
        setHighwaySpeed("residential", 16);
        setHighwaySpeed("trunk", 20);
        setHighwaySpeed("trunk_link", 20);
        setHighwaySpeed("primary", 20);
        setHighwaySpeed("primary_link", 20);
        setHighwaySpeed("secondary", 20);
        setHighwaySpeed("secondary_link", 20);
        setHighwaySpeed("tertiary", 20);
        setHighwaySpeed("tertiary_link", 20);

        setNactoSpeeds("Bicycle Boulevard", 16);
        setNactoSpeeds("Conventional Bike Lane", 20);
        setNactoSpeeds("Buffered Bike Lane", 18);
        setNactoSpeeds("Contra-Flow Bike Lane", 18);
        setNactoSpeeds("Left-Side Bike Lane", 20);
        setNactoSpeeds("One-Way Protected Cycle Track", 18);
        setNactoSpeeds("Raised Cycle Track", 18);
        setNactoSpeeds("Two-Way Cycle Track", 18);
    }
}

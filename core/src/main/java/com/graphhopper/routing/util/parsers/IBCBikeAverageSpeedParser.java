package com.graphhopper.routing.util.parsers;

import com.graphhopper.routing.ev.*;

public class IBCBikeAverageSpeedParser extends BikeCommonAverageSpeedParser {

    public IBCBikeAverageSpeedParser(EncodedValueLookup lookup) {
        this(lookup.getDecimalEncodedValue(VehicleSpeed.key("ibc")),
                lookup.getEnumEncodedValue(Smoothness.KEY, Smoothness.class),
                lookup.getEnumEncodedValue(BikeNetwork.KEY, RouteNetwork.class));
    }

    protected IBCBikeAverageSpeedParser(DecimalEncodedValue speedEnc,
                                        EnumEncodedValue<Smoothness> smoothnessEnc,
                                        EnumEncodedValue<RouteNetwork> bikeRouteEnc) {
        super(speedEnc, smoothnessEnc, bikeRouteEnc);

        setHighwaySpeed("motorway", 15);
        setHighwaySpeed("motorway_link", 15);
        setHighwaySpeed("trunk", 15);
        setHighwaySpeed("trunk_link", 15);
        setHighwaySpeed("footway", 10);
        setHighwaySpeed("pedestrian", 10);
        setHighwaySpeed("service", 12);
        setHighwaySpeed("residential", 15);
        setHighwaySpeed("primary", 14);
        setHighwaySpeed("primary_link", 14);
        setHighwaySpeed("secondary", 14);
        setHighwaySpeed("secondary_link", 14);
        setHighwaySpeed("tertiary", 14);
        setHighwaySpeed("tertiary_link", 14);

        setNactoSpeeds("Bicycle Boulevard", 12);
        setNactoSpeeds("Conventional Bike Lane", 14);
        setNactoSpeeds("Buffered Bike Lane", 18);
        setNactoSpeeds("Contra-Flow Bike Lane", 18);
        setNactoSpeeds("Left-Side Bike Lane", 14);
        setNactoSpeeds("One-Way Protected Cycle Track", 18);
        setNactoSpeeds("Raised Cycle Track", 18);
        setNactoSpeeds("Two-Way Cycle Track", 18);
    }
}

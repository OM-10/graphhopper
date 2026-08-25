package com.graphhopper.routing.util.parsers;

import com.graphhopper.routing.ev.*;

public class SAFBikeAverageSpeedParser extends BikeCommonAverageSpeedParser {

    public SAFBikeAverageSpeedParser(EncodedValueLookup lookup) {
        this(lookup.getDecimalEncodedValue(VehicleSpeed.key("saf")),
                lookup.getEnumEncodedValue(Smoothness.KEY, Smoothness.class),
                lookup.getEnumEncodedValue(BikeNetwork.KEY, RouteNetwork.class));
    }

    protected SAFBikeAverageSpeedParser(DecimalEncodedValue speedEnc,
                                        EnumEncodedValue<Smoothness> smoothnessEnc,
                                        EnumEncodedValue<RouteNetwork> bikeRouteEnc) {
        super(speedEnc, smoothnessEnc, bikeRouteEnc);

        setHighwaySpeed("pedestrian", 6);
        setHighwaySpeed("service", 12);
        setHighwaySpeed("residential", 16);
        setHighwaySpeed("trunk", 23);
        setHighwaySpeed("trunk_link", 23);
        setHighwaySpeed("primary", 23);
        setHighwaySpeed("primary_link", 23);
        setHighwaySpeed("secondary", 23);
        setHighwaySpeed("secondary_link", 23);
        setHighwaySpeed("tertiary", 23);
        setHighwaySpeed("tertiary_link", 23);

        setNactoSpeeds("Bicycle Boulevard", 18);
        setNactoSpeeds("Conventional Bike Lane", 23);
        setNactoSpeeds("Buffered Bike Lane", 18);
        setNactoSpeeds("Contra-Flow Bike Lane", 18);
        setNactoSpeeds("Left-Side Bike Lane", 23);
        setNactoSpeeds("One-Way Protected Cycle Track", 18);
        setNactoSpeeds("Raised Cycle Track", 18);
        setNactoSpeeds("Two-Way Cycle Track", 18);
    }
}

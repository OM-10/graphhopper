package com.graphhopper.routing.util.parsers;

import com.graphhopper.reader.ReaderWay;
import com.graphhopper.routing.ev.DecimalEncodedValue;
import com.graphhopper.routing.ev.EncodedValueLookup;
import com.graphhopper.routing.util.PriorityCode;

import java.util.TreeMap;

import static com.graphhopper.routing.util.PriorityCode.UNCHANGED;

public class SAFBikePriorityParser extends BikeCommonPriorityParser {

    public SAFBikePriorityParser(EncodedValueLookup lookup) {
        this(lookup.getDecimalEncodedValue(com.graphhopper.routing.ev.VehiclePriority.key("saf")));
    }

    protected SAFBikePriorityParser(DecimalEncodedValue priorityEnc) {
        super(priorityEnc);
        preferHighwayTags.add("service");
        preferHighwayTags.add("tertiary");
        preferHighwayTags.add("tertiary_link");
        preferHighwayTags.add("residential");
        preferHighwayTags.add("unclassified");
        setSpecificClassBicycle("touring");
    }

    @Override
    void collect(ReaderWay way, boolean bikeDesignated, TreeMap<Double, PriorityCode> weightToPrioMap) {
        weightToPrioMap.put(110d, UNCHANGED);
    }
}
